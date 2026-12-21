// Ported from linuxdoom-1.10/r_plane.c, r_sky.c and r_main.c (yslope, distscale)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.math.Angle;
import doom.math.Fixed;
import doom.math.Tables;
import doom.play.Sector;
import doom.video.Screen;
import java.util.ArrayList;
import java.util.List;

/** The floors and ceilings of a picture: walls say which pixels they leave for them, and they are drawn at the end. */
final class Planes {

    /** ANGLETOSKYSHIFT: a whole turn has 1024 columns of the sky. */
    private static final int ANGLE_TO_SKY_SHIFT = 22;

    /** skytexturemid: the row of the sky that is at the center of the screen. */
    private static final int SKY_TEXTURE_MID = 100 * Fixed.FRAC_UNIT;

    /** The sky of the first episode. G_InitNew picks SKY2 and SKY3 for the others; it will come with the game. */
    private static final String SKY_TEXTURE = "SKY1";

    private final View view;
    private final Graphics graphics;
    private final Screen screen;

    /**
     * The original has an array of 128 (MAXVISPLANES) and stops the game when there are more. Here there is no limit.
     */
    private final List<Plane> planes = new ArrayList<>();

    /** yslope: for each row, how far away a floor 1 unit under the eyes is seen there. */
    private final int[] ySlope = new int[View.HEIGHT];

    /** distscale: for each column, how much longer its ray is than the one straight ahead, 1 / cos. */
    private final int[] distScale = new int[View.WIDTH];

    /** spanstart: the column where each row that is being drawn started. */
    private final int[] spanStart = new int[View.HEIGHT];

    /** basexscale and baseyscale: how much a point of the floor 1 unit away moves from a column to the next one. */
    private int baseXScale;

    private int baseYScale;

    /** The tables of R_ExecuteSetViewSize, with the view on the whole screen. */
    Planes(View view, Graphics graphics, Screen screen) {
        this.view = view;
        this.graphics = graphics;
        this.screen = screen;

        for (int y = 0; y < View.HEIGHT; y++) {
            // Measured at the middle of the row, so that it is never 0
            int dy = Math.abs(((y - View.HEIGHT / 2) << Fixed.FRAC_BITS) + Fixed.FRAC_UNIT / 2);
            ySlope[y] = Fixed.div(View.WIDTH / 2 * Fixed.FRAC_UNIT, dy);
        }

        for (int x = 0; x < View.WIDTH; x++) {
            distScale[x] = Fixed.div(Fixed.FRAC_UNIT, Math.abs(Tables.cosine(view.angleOf(x))));
        }
    }

    /** R_ClearPlanes, its part of the planes. Call it after the camera moves. */
    void clear() {
        planes.clear();
        // A point of the floor moves to the right of the camera; 1 unit for each column at the distance of the
        // projection (scale will be unit scale at SCREENWIDTH/2 distance)
        int right = view.camera().angle() - Angle.ANG90;
        baseXScale = Fixed.div(Tables.cosine(right), View.CENTER_X_FRAC);
        baseYScale = -Fixed.div(Tables.sine(right), View.CENTER_X_FRAC);
    }

    /** R_FindPlane: the plane of a floor or a ceiling, new or not. */
    Plane find(int height, String picture, int light) {
        // All the skies are one plane
        boolean sky = picture.equals(Sector.SKY_FLAT);
        int planeHeight = sky ? 0 : height;
        int planeLight = sky ? 0 : light;

        for (Plane plane : planes) {
            if (plane.is(planeHeight, picture, planeLight)) {
                return plane;
            }
        }

        Plane plane = new Plane(planeHeight, picture, planeLight, View.WIDTH, -1);
        planes.add(plane);
        return plane;
    }

    /**
     * R_CheckPlane: the plane where the rows of the columns from start to stop go. The same one if they have none yet
     * there, or a new one that is equal: a plane has only one range of rows in each column.
     */
    Plane check(Plane plane, int start, int stop) {
        if (plane.reserve(start, stop)) {
            return plane;
        }

        Plane other = new Plane(plane.height(), plane.picture(), plane.light(), start, stop);
        planes.add(other);
        return other;
    }

    /** R_DrawPlanes. */
    void draw() {
        for (Plane plane : planes) {
            if (plane.minX() > plane.maxX()) {
                continue;
            }

            if (plane.picture().equals(Sector.SKY_FLAT)) {
                drawSky(plane);
            } else {
                drawFlat(plane);
            }
        }
    }

    /**
     * The sky is a wall infinitely far away: it only moves when the camera turns, and it is always seen with the same
     * size and all its light. Because of that, the invulnerability does not change its colors either.
     */
    private void drawSky(Plane plane) {
        Texture sky = graphics.textures().find(SKY_TEXTURE).orElseThrow();

        for (int x = plane.minX(); x <= plane.maxX(); x++) {
            int column = (view.camera().angle() + view.angleOf(x)) >>> ANGLE_TO_SKY_SHIFT;
            // pspriteiscale: one row of the texture for each row of the screen
            Draw.column(
                    screen,
                    x,
                    plane.top(x),
                    plane.bottom(x),
                    new TexturedColumn(
                            sky,
                            column,
                            SKY_TEXTURE_MID,
                            Fixed.FRAC_UNIT,
                            graphics.lights().full()));
        }
    }

    /**
     * A plane is known by columns, but a floor is drawn by rows: all the points of a row are at the same distance. So
     * it goes from left to right, one column past the last one so that all the rows end.
     */
    private void drawFlat(Plane plane) {
        FlatSource source = new FlatSource(
                graphics.flats().find(plane.picture()),
                Math.abs(plane.height() - view.camera().z()),
                plane.light() >> Lights.LIGHT_SEG_SHIFT);

        for (int x = plane.minX(); x <= plane.maxX() + 1; x++) {
            makeSpans(source, x, plane.top(x - 1), plane.bottom(x - 1), plane.top(x), plane.bottom(x));
        }
    }

    /**
     * R_MakeSpans: column x has the rows from t2 to b2, and the one before had those from t1 to b1. The rows that were
     * there and are not any more end at x - 1, and those that were not there start at x.
     */
    private void makeSpans(FlatSource source, int x, int t1, int b1, int t2, int b2) {
        while (t1 < t2 && t1 <= b1) {
            mapPlane(source, t1, spanStart[t1], x - 1);
            t1++;
        }

        while (b1 > b2 && b1 >= t1) {
            mapPlane(source, b1, spanStart[b1], x - 1);
            b1--;
        }

        while (t2 < t1 && t2 <= b2) {
            spanStart[t2] = x;
            t2++;
        }

        while (b2 > b1 && b2 >= t2) {
            spanStart[b2] = x;
            b2--;
        }
    }

    /**
     * R_MapPlane: row y from column x1 to x2. The original keeps the numbers of each row (cachedheight) so as not to
     * multiply them again; they are the same, so here they are not kept.
     */
    private void mapPlane(FlatSource source, int y, int x1, int x2) {
        Camera camera = view.camera();
        // Towards the front, the same for all the row. Near the horizon it may not fit and become negative, like in
        // the original
        int distance = Fixed.mul(source.height(), ySlope[y]);
        // Along the ray of the first column
        int length = Fixed.mul(distance, distScale[x1]);
        int angle = camera.angle() + view.angleOf(x1);
        // The rows of a flat go from north to south, against the y of the map: that is the minus
        int x = camera.x() + Fixed.mul(Tables.cosine(angle), length);
        int yFrac = -camera.y() - Fixed.mul(Tables.sine(angle), length);

        Draw.span(
                screen,
                y,
                x1,
                x2,
                new TexturedSpan(
                        source.flat(),
                        x,
                        yFrac,
                        Fixed.mul(distance, baseXScale),
                        Fixed.mul(distance, baseYScale),
                        graphics.lights().forPlane(source.light(), distance)));
    }

    /**
     * What all the rows of a plane share: ds_source, planeheight and planezlight in the original.
     *
     * @param height how far the plane is above or under the eyes, in fixed point
     * @param light from 0 to 15
     */
    private record FlatSource(Flat flat, int height, int light) {}
}
