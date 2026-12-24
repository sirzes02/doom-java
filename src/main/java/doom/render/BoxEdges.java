// Ported from linuxdoom-1.10/r_bsp.c (checkcoord and the first part of R_CheckBBox)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.math.Fixed;
import doom.wad.MapBox;
import java.util.Optional;

/** The two corners of a box that are seen at its left and at its right from a point, in fixed point. */
public record BoxEdges(int leftX, int leftY, int rightX, int rightY) {

    /** Empty if the point is inside the box: then it is all around, and has no edges. */
    public static Optional<BoxEdges> of(MapBox box, int x, int y) {
        int top = Fixed.fromInt(box.top());
        int bottom = Fixed.fromInt(box.bottom());
        int left = Fixed.fromInt(box.left());
        int right = Fixed.fromInt(box.right());

        // The 9 places where the point can be, as a grid of 3x3 with the box in the middle
        int column = x <= left ? 0 : x < right ? 1 : 2;
        int row = y >= top ? 0 : y > bottom ? 1 : 2;

        // checkcoord. The original multiplies the row by 4, which leaves unused lines in its table
        BoxEdges edges = switch (row * 3 + column) {
            case 0 -> new BoxEdges(right, top, left, bottom); // above, to the left
            case 1 -> new BoxEdges(right, top, left, top); // above
            case 2 -> new BoxEdges(right, bottom, left, top); // above, to the right
            case 3 -> new BoxEdges(left, top, left, bottom); // to the left
            case 5 -> new BoxEdges(right, bottom, right, top); // to the right
            case 6 -> new BoxEdges(left, top, right, bottom); // below, to the left
            case 7 -> new BoxEdges(left, bottom, right, bottom); // below
            case 8 -> new BoxEdges(left, bottom, right, top); // below, to the right
            default -> null; // inside
        };

        return Optional.ofNullable(edges);
    }
}
