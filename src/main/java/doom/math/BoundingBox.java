// Ported from linuxdoom-1.10/m_bbox.h and m_bbox.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.math;

/**
 * The smallest rectangle around some points of the map, in fixed point, where y grows upwards.
 *
 * <p>The original stores a box as {@code fixed_t box[4]}, indexed with BOXTOP, BOXBOTTOM, BOXLEFT and BOXRIGHT. Here
 * each side is a field with its name. It is a mutable class, not a record, because a box grows point by point and the
 * game reuses the same box many times.
 */
public final class BoundingBox {

    private int top;
    private int bottom;
    private int left;
    private int right;

    /** An empty box: see {@link #clear()}. */
    public BoundingBox() {
        clear();
    }

    /** The square of a thing with its center at a point: the first lines of P_CheckPosition. */
    public static BoundingBox around(int x, int y, int radius) {
        BoundingBox box = new BoundingBox();
        box.left = x - radius;
        box.right = x + radius;
        box.bottom = y - radius;
        box.top = y + radius;
        return box;
    }

    /** Empties the box, with its sides swapped, so the next points move them (M_ClearBox). */
    public void clear() {
        top = Integer.MIN_VALUE;
        right = Integer.MIN_VALUE;
        bottom = Integer.MAX_VALUE;
        left = Integer.MAX_VALUE;
    }

    /**
     * Grows the box to hold the point (M_AddToBox).
     *
     * <p>The {@code else} is a quirk of the original, kept on purpose: the first point only moves left and bottom, so
     * right and top stay at {@code Integer.MIN_VALUE} until a later point is beyond left or bottom.
     */
    public void add(int x, int y) {
        if (x < left) {
            left = x;
        } else if (x > right) {
            right = x;
        }

        if (y < bottom) {
            bottom = y;
        } else if (y > top) {
            top = y;
        }
    }

    public int top() {
        return top;
    }

    public int bottom() {
        return bottom;
    }

    public int left() {
        return left;
    }

    public int right() {
        return right;
    }
}
