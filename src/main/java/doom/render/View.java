// Ported from linuxdoom-1.10/r_main.c and r_bsp.c (what R_AddLine and R_CheckBBox share)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.math.Angle;
import doom.math.Fixed;
import doom.math.Tables;
import doom.video.Screen;
import java.util.Optional;

/** Turns points of the map into columns of the screen. It sees 90 degrees, 45 to each side of the center. */
public final class View {

    public static final int WIDTH = Screen.WIDTH;
    public static final int HEIGHT = Screen.HEIGHT;
    public static final int CENTER_X = WIDTH / 2;
    public static final int CENTER_Y = HEIGHT / 2;

    /** centerxfrac. */
    public static final int CENTER_X_FRAC = CENTER_X << Fixed.FRAC_BITS;

    /** centeryfrac. */
    public static final int CENTER_Y_FRAC = CENTER_Y << Fixed.FRAC_BITS;

    /** projection: how many pixels a wall of size 1 takes at distance 1. It is what makes the view 90 degrees. */
    public static final int PROJECTION = CENTER_X_FRAC;

    /** viewangletox: the column where each angle from -90 to 90 degrees is seen, in fine angles. */
    private final int[] angleToColumn = new int[Angle.FINE_ANGLES / 2];

    /** xtoviewangle: the angle of each column from the center; the last one is the right edge. */
    private final int[] columnToAngle = new int[WIDTH + 1];

    private Camera camera = new Camera(0, 0, 0, 0);

    /** R_InitTextureMapping. */
    public View() {
        // The distance to a screen where 45 degrees are seen at its edge
        int focalLenght = Fixed.div(CENTER_X_FRAC, Tables.tangent(Angle.ANG45));

        for (int i = 0; i < angleToColumn.length; i++) {
            int tangent = Tables.tangent(Angle.fromFine(i) - Angle.ANG90);
            int column;

            if (tangent > 2 * Fixed.FRAC_UNIT) {
                column = -1;
            } else if (tangent < -2 * Fixed.FRAC_UNIT) {
                column = WIDTH + 1;
            } else {
                // Rounded up, to the next column
                column = (CENTER_X_FRAC - Fixed.mul(tangent, focalLenght) + Fixed.FRAC_UNIT - 1) >> Fixed.FRAC_BITS;
                column = Math.clamp(column, -1, WIDTH + 1);
            }

            angleToColumn[i] = column;
        }

        // The other way around: the smallest angle that falls on each column
        for (int x = 0; x <= WIDTH; x++) {
            int i = 0;

            while (angleToColumn[i] > x) {
                i++;
            }

            columnToAngle[x] = Angle.fromFine(i) - Angle.ANG90;
        }

        // Take out the fencepost cases
        for (int i = 0; i < angleToColumn.length; i++) {
            angleToColumn[i] = Math.clamp(angleToColumn[i], 0, WIDTH);
        }
    }

    public Camera camera() {
        return camera;
    }

    public void setCamera(Camera camera) {
        this.camera = camera;
    }

    /** clipangle: the angle of the left edge of the view, about 45 degrees. */
    public int clipAngle() {
        return columnToAngle[0];
    }

    /** The column where something is seen at an angle from the center of the view, from -90 to 90 degrees. */
    public int columnAt(int angle) {
        return angleToColumn[Angle.toFine(angle + Angle.ANG90)];
    }

    /** The angle of a column from the center of the view: positive to the left. Column WIDTH is the right edge. */
    public int angleOf(int column) {
        return columnToAngle[column];
    }

    /**
     * The columns between two directions of the map, cut at the edges of the screen. Empty if they are out of view or
     * fall between two columns. R_AddLine and R_CheckBBox both have this code.
     *
     * @param start the direction of the left end
     * @param end the direction of the right end, less than half a turn away
     */
    public Optional<ColumnRange> columnsBetween(int start, int end) {
        int clipAngle = clipAngle();
        int span = start - end;
        // From the center of the view
        int angle1 = start - camera.angle();
        int angle2 = end - camera.angle();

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

        int x1 = columnAt(angle1);
        int x2 = columnAt(angle2);

        // Does not cross a pixel?
        if (x1 == x2) {
            return Optional.empty();
        }

        return Optional.of(new ColumnRange(x1, x2 - 1));
    }

    /** R_PointToAngle: the direction of a point of the map from the camera, in the 8 octants of the turn. */
    public int angleTo(int x, int y) {
        int dx = x - camera.x();
        int dy = y - camera.y();

        if (dx == 0 && dy == 0) {
            return 0;
        }

        // ANG180 - 1 would be a constant that overflows, which Error Prone rejects: the - 1 goes at the end
        if (dx >= 0) {
            if (dy >= 0) {
                return dx > dy
                        ? Tables.slopeToAngle(dy, dx) // octant 0
                        : Angle.ANG90 - Tables.slopeToAngle(dx, dy) - 1; // octant 1
            }

            dy = -dy;

            return dx > dy
                    ? -Tables.slopeToAngle(dy, dx) // octant 8
                    : Angle.ANG270 + Tables.slopeToAngle(dx, dy); // octant 7
        }

        dx = -dx;

        if (dy >= 0) {
            return dx > dy
                    ? Angle.ANG180 - Tables.slopeToAngle(dy, dx) - 1 // octant 3
                    : Angle.ANG90 + Tables.slopeToAngle(dx, dy); // octant 2
        }

        dy = -dy;

        return dx > dy
                ? Angle.ANG180 + Tables.slopeToAngle(dy, dx) // octant 4
                : Angle.ANG270 - Tables.slopeToAngle(dx, dy) - 1; // octant 5
    }

    /** R_PointToDist: how far a point is, with a division and two tables instead of a square root. */
    public int distanceTo(int x, int y) {
        int dx = Math.abs(x - camera.x());
        int dy = Math.abs(y - camera.y());

        if (dy > dx) {
            int temp = dx;
            dx = dy;
            dy = temp;
        }

        // The original divides by zero here, and reads outside its table
        if (dx == 0) {
            return 0;
        }

        int angle = Tables.arcTangent(Fixed.div(dy, dx)) + Angle.ANG90;

        // The sine 90 degrees ahead is the cosine
        return Fixed.div(dx, Tables.sine(angle));
    }
}
