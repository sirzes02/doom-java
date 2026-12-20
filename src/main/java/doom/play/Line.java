// Ported from linuxdoom-1.10/r_defs.h (line_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.wad.MapLineDef;

/**
 * A line of the map, between two vertexes. What only movement needs (its slope and box) will come with movement.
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
}
