// Ported from linuxdoom-1.10/r_things.c (R_AddSprites, R_ProjectSprite, R_SortVisSprites, R_DrawSprite, R_DrawMasked)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.math.Angle;
import doom.math.Fixed;
import doom.math.Tables;
import doom.play.Info;
import doom.play.MapObject;
import doom.play.ObjectFlag;
import doom.play.Sector;
import doom.video.Screen;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** The things of a picture: flat pictures that always face the camera. */
final class Sprites {
    /** MINZ: nearer than this towards the front, or behind the camera, a thing is not drawn. */
    private static final int MIN_Z = 4 * Fixed.FRAC_UNIT;

    /** The 3 bits of an angle that say which of the 8 sides is seen. */
    private static final int ANGLE_TO_SIDE_SHIFT = 29;

    private final View view;
    private final Graphics graphics;
    private final Screen screen;

    /**
     * The original has room for 128 (MAXVISSPRITES), and those that do not fit are not drawn. Here there is no limit.
     */
    private final List<VisSprite> sprites = new ArrayList<>();

    /** -2 is "no wall hides this column yet". A wall can leave a clip there too; see drawSprite. */
    private static final int NOT_CLIPPED = -2;

    /** clipbot and cliptop of R_DrawSprite: the rows the walls in front of a thing leave free. */
    private final int[] ceilingClip = new int[View.WIDTH];

    private final int[] floorClip = new int[View.WIDTH];

    Sprites(View view, Graphics graphics, Screen screen) {
        this.view = view;
        this.graphics = graphics;
        this.screen = screen;
    }

    /** R_ClearSprites. */
    void clear() {
        sprites.clear();
    }

    /**
     * R_AddSprites: the things of a sector, which has to be added only once in a picture. The last thing that came into
     * the sector goes first, as in its thinglist.
     */
    @SuppressWarnings("ReferenceEquality") // the same sector, not an equal one, as the original compares pointers
    void addSector(Sector sector, List<MapObject> objects) {
        int light = sector.lightLevel() >> Lights.LIGHT_SEG_SHIFT;

        for (MapObject object : objects.reversed()) {
            // The same sector, not an equal one: records compare their values
            if (object.sector() == sector && !isUnseen(object)) {
                project(object, light);
            }
        }
    }

    /**
     * The original does not put these things in the list of their sector: the places where teleports lead, for example.
     */
    private static boolean isUnseen(MapObject object) {
        return Info.of(object.kind()).flags().contains(ObjectFlag.NOSECTOR);
    }

    /**
     * R_DrawMasked: the things from far to near, without what the walls in front of them hide, and then the gratings
     * that are left. {@code walls} go from near to far.
     */
    void draw(List<WallPiece> walls) {
        List<VisSprite> sorted = new ArrayList<>(sprites);
        // R_SortVisSprites. A stable sort: those at the same distance keep their order, as in the original
        sorted.sort(Comparator.comparingInt(VisSprite::scale));

        for (VisSprite sprite : sorted) {
            drawSprite(sprite, walls);
        }

        // From far to near, each one over what is behind it
        for (WallPiece wall : walls.reversed()) {
            wall.drawMasked(screen, graphics.lights(), wall.first(), wall.last());
        }
    }

    /** R_ProjectSprite. Nothing if it is out of view. */
    private void project(MapObject thing, int light) {
        Camera camera = view.camera();
        int cosine = Tables.cosine(camera.angle());
        int sine = Tables.sine(camera.angle());
        int trX = thing.x() - camera.x();
        int trY = thing.y() - camera.y();

        // How far it is towards the front
        int tz = Fixed.mul(trX, cosine) + Fixed.mul(trY, sine);

        if (tz < MIN_Z) {
            return;
        }

        int xScale = Fixed.div(View.PROJECTION, tz);
        // And to the right
        int tx = Fixed.mul(trX, sine) - Fixed.mul(trY, cosine);

        // Too far to a side: out of the 90 degrees for sure
        if (Math.abs(tx) > tz << 2) {
            return;
        }

        // Seen from the front when it looks at the camera: 180 degrees, and half a side more so that each side is
        // centered on its direction. The original writes it (ANG45/2)*9
        int rotation = (view.angleTo(thing.x(), thing.y()) - thing.angle() + Angle.ANG180 + Angle.ANG45 / 2)
                >>> ANGLE_TO_SIDE_SHIFT;
        SpriteSide side = graphics.sprites().find(thing.sprite(), thing.frame(), rotation);
        SpritePicture picture = side.picture();

        // The edges of the picture
        tx -= picture.left();
        int x1 = (View.CENTER_X_FRAC + Fixed.mul(tx, xScale)) >> Fixed.FRAC_BITS;

        // Off the right side? It should be >=: with x1 at the width, nothing is drawn
        if (x1 > View.WIDTH) {
            return;
        }

        tx += picture.width();
        int x2 = ((View.CENTER_X_FRAC + Fixed.mul(tx, xScale)) >> Fixed.FRAC_BITS) - 1;

        if (x2 < 0) {
            return;
        }

        int first = Math.max(x1, 0);
        int last = Math.min(x2, View.WIDTH - 1);
        int iScale = Fixed.div(Fixed.FRAC_UNIT, xScale);
        // Flipped, it starts at its last column and goes back
        int startFrac = side.flipped() ? picture.width() - 1 : 0;
        int xIScale = side.flipped() ? -iScale : iScale;

        if (first > x1) {
            startFrac += xIScale * (first - x1);
        }

        int top = thing.z() + picture.top();
        ColorMap colors =
                thing.bright() ? graphics.lights().full() : graphics.lights().forWall(light, xScale);
        sprites.add(new VisSprite(
                picture,
                thing.x(),
                thing.y(),
                thing.z(),
                top,
                top - camera.z(),
                first,
                last,
                xScale,
                startFrac,
                xIScale,
                colors));
    }

    /**
     * R_DrawSprite. The walls are looked at from far to near, and in each column the first one in front of the thing
     * decides: it is the farthest one, and it already has in its clips what the nearer ones took. The gratings behind
     * the thing are drawn before it.
     */
    private void drawSprite(VisSprite sprite, List<WallPiece> walls) {
        Arrays.fill(ceilingClip, sprite.first(), sprite.last() + 1, NOT_CLIPPED);
        Arrays.fill(floorClip, sprite.first(), sprite.last() + 1, NOT_CLIPPED);

        for (WallPiece wall : walls.reversed()) {
            if (wall.first() > sprite.last() || wall.last() < sprite.first()) {
                continue;
            }

            int r1 = Math.max(wall.first(), sprite.first());
            int r2 = Math.min(wall.last(), sprite.last());

            if (wall.isBehind(sprite.scale(), sprite.x(), sprite.y())) {
                wall.drawMasked(screen, graphics.lights(), r1, r2);
                continue;
            }

            boolean bottom = wall.hidesBottomOf(sprite.bottom());
            boolean top = wall.hidesTopOf(sprite.top());

            for (int x = r1; x <= r2; x++) {
                if (bottom && floorClip[x] == NOT_CLIPPED) {
                    floorClip[x] = wall.floorClip(x);
                }

                if (top && ceilingClip[x] == NOT_CLIPPED) {
                    ceilingClip[x] = wall.ceilingClip(x);
                }
            }
        }

        // What no wall hides. A wall whose clip is -2, under a floor far over the eyes, hides nothing either: the
        // thing is seen through it for a moment, as in the original
        for (int x = sprite.first(); x <= sprite.last(); x++) {
            if (floorClip[x] == NOT_CLIPPED) {
                floorClip[x] = View.HEIGHT;
            }

            if (ceilingClip[x] == NOT_CLIPPED) {
                ceilingClip[x] = -1;
            }
        }

        drawVisSprite(sprite, ceilingClip, floorClip);
    }

    /** R_DrawVisSprite: its columns, only between the rows that are free in each one. */
    private void drawVisSprite(VisSprite sprite, int[] ceilingClip, int[] floorClip) {
        int frac = sprite.startFrac();
        // dc_iscale: the pixels are square, so it goes down the picture as fast as across it
        int step = Math.abs(sprite.xIScale());

        for (int x = sprite.first(); x <= sprite.last(); x++) {
            Draw.maskedColumn(
                    screen,
                    x,
                    ceilingClip[x] + 1,
                    floorClip[x] - 1,
                    new MaskedColumn(
                            sprite.picture().column(frac >> Fixed.FRAC_BITS),
                            sprite.textureMid(),
                            sprite.scale(),
                            step,
                            sprite.colors()));
            frac += sprite.xIScale();
        }
    }
}
