// Ported from linuxdoom-1.10/r_bsp.c (R_RenderBSPNode, R_AddLine), r_main.c (R_ScaleFromGlobalAngle) and r_segs.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.math.Angle;
import doom.math.Fixed;
import doom.math.Tables;
import doom.play.Level;
import doom.play.MapObject;
import doom.play.Sector;
import doom.play.Seg;
import doom.play.Side;
import doom.play.SubSector;
import doom.video.Screen;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Draws one picture of a level: its walls, then the floors, ceilings and sky that are seen between them, then its
 * things, and then the gratings, over what is behind them.
 */
public final class Walls {

    /** HEIGHTBITS: rows keep 12 bits of fraction, not 16, so that walls far above or below the screen fit. */
    private static final int ROW_BITS = 12;

    private static final int ROW_UNIT = 1 << ROW_BITS;

    /** The >> 4 that turns a height in fixed point into one with ROW_BITS of fraction. */
    private static final int FIXED_TO_ROW = Fixed.FRAC_BITS - ROW_BITS;

    private static final int LARGEST_SCALE = 64 * Fixed.FRAC_UNIT;
    private static final int SMALLEST_SCALE = 256;

    private final View view;
    private final Graphics graphics;
    private final Screen screen;
    private final ColumnClipper clipper = new ColumnClipper();

    /** ceilingclip: in each column, the last row that walls already took from above. */
    private final int[] ceilingClip = new int[View.WIDTH];

    /** floorclip: and the first one they took from below. */
    private final int[] floorClip = new int[View.WIDTH];

    private final Planes planes;

    private final Sprites sprites;

    /** floorplane and ceilingplane: where the walls of the subsector being drawn put its floor and its ceiling. */
    private Plane floorPlane;

    private Plane ceilingPlane;

    /** The drawsegs with a grating, from near to far. */
    private final List<MaskedWall> maskedWalls = new ArrayList<>();

    public Walls(View view, Graphics graphics, Screen screen) {
        this.view = view;
        this.graphics = graphics;
        this.screen = screen;
        this.planes = new Planes(view, graphics, screen);
        this.sprites = new Sprites(view, graphics, screen);
    }

    /** A level without things. */
    public void draw(Level level) {
        draw(level, List.of());
    }

    /** R_RenderBSPNode, R_DrawPlanes and R_DrawMasked. */
    public void draw(Level level, List<MapObject> objects) {
        clipper.clear();
        // R_ClearPlanes: no row is taken yet
        Arrays.fill(ceilingClip, -1);
        Arrays.fill(floorClip, View.HEIGHT);
        planes.clear();
        maskedWalls.clear();
        sprites.clear();
        // validcount: a sector can have several subsectors, but its things are added once
        Set<Sector> seenSectors = Collections.newSetFromMap(new IdentityHashMap<>());

        for (int number : level.bsp().nearToFar(view.camera().x(), view.camera().y())) {
            if (clipper.isFull()) {
                break;
            }

            SubSector subSector = level.subSectors().get(number);
            Sector sector = subSector.sector();
            // R_Subsector. The original finds no plane for a floor above the eyes or a ceiling under them; here it is
            // found, but no wall reserves columns in it, so nothing of it is drawn
            floorPlane = planes.find(sector.floorHeight(), sector.floorPicture(), sector.lightLevel());
            ceilingPlane = planes.find(sector.ceilingHeight(), sector.ceilingPicture(), sector.lightLevel());

            // R_AddSprites
            if (seenSectors.add(sector)) {
                sprites.addSector(sector, objects);
            }

            for (Seg seg : subSector.segs()) {
                addSeg(seg, sector);
            }
        }

        planes.draw();
        sprites.draw();

        // The rest of R_DrawMasked: from far to near, each one over what is behind it
        for (MaskedWall wall : maskedWalls.reversed()) {
            wall.draw(screen, graphics.lights());
        }
    }

    /** R_AddLine, its last part. */
    private void addSeg(Seg seg, Sector front) {
        Optional<ColumnRange> columns = columnsOf(seg);

        if (columns.isEmpty() || isEmpty(seg, front)) {
            return;
        }

        for (ColumnRange part : clipper.visibleParts(columns.get())) {
            drawRange(seg, front, part);
        }

        // R_ClipSolidWallSegment or R_ClipPassWallSegment: what is behind a window can still be seen
        if (isSolid(seg, front)) {
            clipper.cover(columns.get());
        }
    }

    /** The door of a closed door has two sides, but no room between its floor and its ceiling. */
    private static boolean isSolid(Seg seg, Sector front) {
        Sector back = seg.backSector();

        return back == null
                || back.ceilingHeight() <= front.floorHeight()
                || back.floorHeight() >= front.ceilingHeight();
    }

    /**
     * A line with the same on both sides and no middle texture: maps use them to trigger things when they are crossed.
     * There is nothing to draw in them.
     */
    private static boolean isEmpty(Seg seg, Sector front) {
        Sector back = seg.backSector();

        return back != null
                && !isSolid(seg, front)
                && back.ceilingHeight() == front.ceilingHeight()
                && back.floorHeight() == front.floorHeight()
                && back.ceilingPicture().equals(front.ceilingPicture())
                && back.floorPicture().equals(front.floorPicture())
                && back.lightLevel() == front.lightLevel()
                && seg.side().middleTexture().equals(Side.NO_TEXTURE);
    }

    /**
     * R_AddLine, its first part: the columns a seg takes, hidden or not. Empty if it is out of view or seen from
     * behind. Angles are unsigned, so they are compared with Angle.compare.
     */
    private Optional<ColumnRange> columnsOf(Seg seg) {
        int clipAngle = view.clipAngle();
        int angle1 = view.angleTo(seg.start().x(), seg.start().y());
        int angle2 = view.angleTo(seg.end().x(), seg.end().y());
        // Seen from its front, a seg goes from left to right: from a larger angle to a smaller one
        int span = angle1 - angle2;

        if (Angle.compare(span, Angle.ANG180) >= 0) {
            return Optional.empty();
        }

        angle1 -= view.camera().angle();
        angle2 -= view.camera().angle();

        int tspan = angle1 + clipAngle;

        if (Angle.compare(tspan, 2 * clipAngle) > 0) {
            tspan -= 2 * clipAngle;

            // Totally off the left edge?
            if (Angle.compare(tspan, span) >= 0) {
                return Optional.empty();
            }

            angle1 = clipAngle;
        }

        tspan = clipAngle - angle2;

        if (Angle.compare(tspan, 2 * clipAngle) > 0) {
            tspan -= 2 * clipAngle;

            // Totally off the right edge?
            if (Angle.compare(tspan, span) >= 0) {
                return Optional.empty();
            }

            angle2 = -clipAngle;
        }

        int x1 = view.columnAt(angle1);
        int x2 = view.columnAt(angle2);

        // Does not cross a pixel?
        if (x1 == x2) {
            return Optional.empty();
        }

        return Optional.of(new ColumnRange(x1, x2 - 1));
    }

    /** R_StoreWallRange and R_RenderSegLoop. */
    private void drawRange(Seg seg, Sector front, ColumnRange range) {
        Camera camera = view.camera();
        // rw_distance: how far the line of the wall is, measured straight towards it
        int normal = seg.angle() + Angle.ANG90;
        int toStart = normal - view.angleTo(seg.start().x(), seg.start().y());
        // abs of an unsigned angle reads it as signed, as the original's abs does: 350 degrees are -10
        int offset = Math.abs(toStart);

        if (Angle.compare(offset, Angle.ANG90) > 0) {
            offset = Angle.ANG90;
        }

        int hypotenuse = view.distanceTo(seg.start().x(), seg.start().y());
        int distance = Fixed.mul(hypotenuse, Tables.sine(Angle.ANG90 - offset));

        // rw_offset: where the point of the wall straight in front of the camera is, from the start of the seg. With
        // the offsets of the side and of the seg in its line, it is the column of the texture there
        int alongWall = Fixed.mul(hypotenuse, Tables.sine(offset));
        int textureOffset = (Angle.compare(toStart, Angle.ANG180) < 0 ? -alongWall : alongWall)
                + seg.side().textureOffset()
                + seg.offset();

        // The exact scale at both ends. In between it grows by the same amount in each column: no more divisions
        int scale = scaleAt(camera.angle() + view.angleOf(range.first()), normal, distance);
        int scaleStep = 0;

        if (range.last() > range.first()) {
            int lastScale = scaleAt(camera.angle() + view.angleOf(range.last()), normal, distance);
            scaleStep = (lastScale - scale) / (range.last() - range.first());
        }

        WallParts parts = WallParts.of(seg, front, camera.z(), graphics.textures());
        int light = wallLight(seg, front);
        Edge top = new Edge(parts.top(), scale, scaleStep);
        Edge bottom = new Edge(parts.bottom(), scale, scaleStep);
        Edge high = new Edge(parts.high(), scale, scaleStep);
        Edge low = new Edge(parts.low(), scale, scaleStep);

        // R_CheckPlane
        if (parts.marksCeiling()) {
            ceilingPlane = planes.check(ceilingPlane, range.first(), range.last());
        }

        if (parts.marksFloor()) {
            floorPlane = planes.check(floorPlane, range.first(), range.last());
        }

        Optional<MaskedWall> masked = Optional.empty();

        if (parts.masked().isPresent()) {
            masked = Optional.of(new MaskedWall(parts.masked().get(), light, range, scale, scaleStep));
        }

        for (int x = range.first(); x <= range.last(); x++) {
            // The first and the last row of the wall, without going into the rows other walls already took
            int yl = Math.max(top.rowUnder(), ceilingClip[x] + 1);
            int yh = Math.min(bottom.rowOver(), floorClip[x] - 1);

            if (parts.marksCeiling()) {
                ceilingPlane.setRows(x, ceilingClip[x] + 1, Math.min(yl - 1, floorClip[x] - 1));
            }

            if (parts.marksFloor()) {
                floorPlane.setRows(x, Math.max(yh + 1, ceilingClip[x] + 1), floorClip[x] - 1);
            }

            int column = textureColumn(camera.angle() + view.angleOf(x) - normal, distance, textureOffset);
            ColorMap colors = graphics.lights().forWall(light, scale);
            // dc_iscale: how far down the texture each row of the screen goes, 1 / scale. 0xffffffff is the largest
            // unsigned int, because 2 to the 32 does not fit
            int step = Integer.divideUnsigned(0xffffffff, scale);

            if (parts.middle().isPresent()) {
                // A line with one side: nothing behind it can be seen
                drawTier(parts.middle().get(), x, yl, yh, column, step, colors);
                ceilingClip[x] = View.HEIGHT;
                floorClip[x] = -1;
            } else {
                // A line with two sides: what is farther can be seen between its upper wall and its step
                if (parts.upper().isPresent()) {
                    int mid = Math.min(high.rowOver(), floorClip[x] - 1);
                    drawTier(parts.upper().get(), x, yl, mid, column, step, colors);
                    ceilingClip[x] = Math.max(mid, yl - 1);
                } else if (parts.marksCeiling()) {
                    ceilingClip[x] = yl - 1;
                }

                if (parts.lower().isPresent()) {
                    int mid = Math.max(low.rowUnder(), ceilingClip[x] + 1);
                    drawTier(parts.lower().get(), x, mid, yh, column, step, colors);
                    floorClip[x] = Math.min(mid, yh + 1);
                } else if (parts.marksFloor()) {
                    floorClip[x] = yh + 1;
                }
            }

            if (masked.isPresent()) {
                masked.get().setColumn(x, column);
            }

            scale += scaleStep;
            top.next();
            bottom.next();
            high.next();
            low.next();
        }

        // Save the clipping info, now that the upper wall and the step of this line took their rows too
        if (masked.isPresent()) {
            masked.get().saveClips(ceilingClip, floorClip);
            maskedWalls.add(masked.get());
        }
    }

    private void drawTier(WallParts.Tier tier, int x, int first, int last, int column, int step, ColorMap colors) {
        Draw.column(
                screen, x, first, last, new TexturedColumn(tier.texture(), column, tier.textureTop(), step, colors));
    }

    /**
     * The column of the texture seen in a direction, measured from the one that goes straight to the wall: what the ray
     * goes along the wall from the point in front of the camera is tan(direction) * distance.
     */
    private static int textureColumn(int direction, int distance, int textureOffset) {
        // Along the wall, or past its end: the original reads outside its table here
        if (Angle.compare(direction + Angle.ANG90, Angle.ANG180) >= 0) {
            return textureOffset >> Fixed.FRAC_BITS;
        }

        return (textureOffset - Fixed.mul(Tables.tangent(direction), distance)) >> Fixed.FRAC_BITS;
    }

    /**
     * lightnum: the light level of a wall. Those that go from east to west are a bit darker and those from north to
     * south a bit lighter, so that corners can be seen. The flash of the weapon (extralight) comes with the player.
     */
    private static int wallLight(Seg seg, Sector front) {
        int light = front.lightLevel() >> Lights.LIGHT_SEG_SHIFT;

        if (seg.start().y() == seg.end().y()) {
            return light - 1;
        }

        if (seg.start().x() == seg.end().x()) {
            return light + 1;
        }

        return light;
    }

    /**
     * R_ScaleFromGlobalAngle: how large the wall is seen at an angle of the map, the projection divided by how far it
     * is towards the front.
     */
    private int scaleAt(int visibleAngle, int normal, int distance) {
        // Both sines are always positive
        int sineA = Tables.sine(Angle.ANG90 + (visibleAngle - view.camera().angle()));
        int sineB = Tables.sine(Angle.ANG90 + (visibleAngle - normal));
        int num = Fixed.mul(View.PROJECTION, sineB);
        int den = Fixed.mul(distance, sineA);

        // So close that the division would overflow
        if (den <= num >> 16) {
            return LARGEST_SCALE;
        }

        return Math.clamp(Fixed.div(num, den), SMALLEST_SCALE, LARGEST_SCALE);
    }

    /**
     * An edge of a wall on the screen: a straight line that goes up or down by the same amount in each column. These
     * are topfrac and topstep, bottomfrac, pixhigh and pixlow in the original.
     */
    private static final class Edge {

        /** With ROW_BITS of fraction. */
        private int row;

        private final int step;

        /** For a height from the eyes, in fixed point. */
        Edge(int height, int scale, int scaleStep) {
            int shifted = height >> FIXED_TO_ROW;
            row = (View.CENTER_Y_FRAC >> FIXED_TO_ROW) - Fixed.mul(shifted, scale);
            step = -Fixed.mul(scaleStep, shifted);
        }

        /** The first row fully under the edge: rounded up. */
        int rowUnder() {
            return (row + ROW_UNIT - 1) >> ROW_BITS;
        }

        /** The row the edge is in: rounded down. */
        int rowOver() {
            return row >> ROW_BITS;
        }

        void next() {
            row += step;
        }
    }
}
