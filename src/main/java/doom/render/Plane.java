// Ported from linuxdoom-1.10/r_defs.h (visplane_t) and r_plane.c (R_CheckPlane)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import java.util.Arrays;

/**
 * visplane_t: a floor or a ceiling as it is seen in one picture. All its pixels have the same height, flat and light,
 * and it has at most one range of rows in each column. Walls fill it as they are drawn, and {@link Planes} draws it at
 * the end.
 */
final class Plane {

    /** The top of a column without rows: 0xff in the original, below any row of the screen. */
    static final int NO_ROWS = 0xff;

    private final int height;
    private final String picture;
    private final int light;

    /** minx and maxx: the columns reserved for it. With none, the first is after the last. */
    private int minX;

    private int maxX;

    /**
     * The first and the last row of each column, both included. Column x is at x + 1: like the pads of the original,
     * there is room for the column before the first and the one after the last, which never have rows.
     */
    private final int[] top = new int[View.WIDTH + 2];

    private final int[] bottom = new int[View.WIDTH + 2];

    public Plane(int height, String picture, int light, int minX, int maxX) {
        this.height = height;
        this.picture = picture;
        this.light = light;
        this.minX = minX;
        this.maxX = maxX;
        Arrays.fill(top, NO_ROWS);
    }

    /** In fixed point, from the floor of the map. */
    public int height() {
        return height;
    }

    /** The name of its flat. */
    public String picture() {
        return picture;
    }

    /** From 0 to 255, as in the sector. */
    public int light() {
        return light;
    }

    public int minX() {
        return minX;
    }

    public int maxX() {
        return maxX;
    }

    boolean is(int height, String picture, int light) {
        return this.height == height && this.picture.equals(picture) && this.light == light;
    }

    /**
     * R_CheckPlane, its first part: if none of the columns from start to stop has rows yet, they are reserved for this
     * plane. False if some has.
     */
    boolean reserve(int start, int stop) {
        for (int x = Math.max(start, minX); x <= Math.min(stop, maxX); x++) {
            if (top(x) != NO_ROWS) {
                return false;
            }
        }

        minX = Math.min(minX, start);
        maxX = Math.max(maxX, stop);

        return true;
    }

    /** The rows from first to last of column x, which has to be reserved. Nothing if first is after last. */
    void setRows(int x, int firts, int last) {
        if (firts <= last) {
            top[x + 1] = firts;
            bottom[x + 1] = last;
        }
    }

    /** From column -1 to View.WIDTH. */
    int top(int x) {
        return top[x + 1];
    }

    int bottom(int x) {
        return bottom[x + 1];
    }
}
