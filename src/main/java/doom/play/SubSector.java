// Ported from linuxdoom-1.10/r_defs.h (subsector_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import java.util.List;

/**
 * A convex piece of the map: the original keeps the number of its first seg and how many it has.
 *
 * @param sector the sector it is part of
 * @param segs its walls, some of the level's segs in a row
 */
public record SubSector(Sector sector, List<Seg> segs) {

    public SubSector {
        segs = List.copyOf(segs);
    }
}
