// Ported from linuxdoom-1.10/r_defs.h (line_t) and p_maputl.c (P_PointOnLineSide, P_BoxOnLineSide, P_LineOpening)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.math.BoundingBox;
import doom.math.Fixed;
import doom.wad.MapLineDef;

/**
 * A line of the map, between two vertexes. The original also keeps its slope and its box, to avoid some sums.
 *
 * @param start where it starts
 * @param end where it ends
 * @param flags ML_ bits, such as {@link MapLineDef#TWO_SIDED}
 * @param special what it does: open a door, end the level... 0 for nothing
 * @param tag the sectors it does it to
 * @param front the side on its right, going from start to end
 * @param back the side on its left, or null if the line has a single side
 */
public record Line(Vertex start, Vertex end, int flags, int special, int tag, Side front, Side back) {

    public boolean isTwoSided() {
        return (flags & MapLineDef.TWO_SIDED) != 0;
    }

    /**
     * P_PointOnLineSide: if a point in fixed point is behind the line, as if it had no ends. Its front is on the right
     * of who goes from its start to its end.
     */
    public boolean isBehind(int x, int y) {
        int dx = end.x() - start.x();
        int dy = end.y() - start.y();

        // Vertical and horizontal lines only need a comparison
        if (dx == 0) {
            return x <= start.x() ? dy > 0 : dy < 0;
        }

        if (dy == 0) {
            return y <= start.y() ? dx < 0 : dx > 0;
        }

        int left = Fixed.mul(dy >> Fixed.FRAC_BITS, x - start.x());
        int right = Fixed.mul(y - start.y(), dx >> Fixed.FRAC_BITS);

        return right >= left;
    }

    /**
     * The start of PIT_CheckLine and P_BoxOnLineSide: if the line goes through a box. To touch its edge is not enough.
     */
    public boolean crosses(BoundingBox box) {
        if (box.right() <= Math.min(start.x(), end.x())
                || box.left() >= Math.max(start.x(), end.x())
                || box.top() <= Math.min(start.y(), end.y())
                || box.bottom() >= Math.max(start.y(), end.y())) {
            return false;
        }

        // It crosses if two opposite corners are on different sides. They are the farthest from the line, so they
        // depend on its slope. For a vertical or a horizontal line any two are good
        boolean rising = (end.x() > start.x()) == (end.y() > start.y());

        return rising
                ? isBehind(box.left(), box.top()) != isBehind(box.right(), box.bottom())
                : isBehind(box.right(), box.top()) != isBehind(box.left(), box.bottom());
    }

    /** P_LineOpening. The line needs its two sides. */
    public Opening opening() {
        Sector inFront = front.sector();
        Sector behind = back.sector();

        return new Opening(
                Math.max(inFront.floorHeight(), behind.floorHeight()),
                Math.min(inFront.ceilingHeight(), behind.ceilingHeight()),
                Math.min(inFront.floorHeight(), behind.floorHeight()));
    }
}
