// Ported from linuxdoom-1.10/r_state.h (the lists of a level) and r_main.c (R_PointInSubsector)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.render.Bsp;
import doom.wad.MapThing;
import java.util.List;

/**
 * A map while it is being played, with its pieces joined. In the original they are globals: numvertexes, vertexes...
 *
 * @param vertexes its points
 * @param sectors its areas
 * @param sides the faces of its lines
 * @param lines its lines
 * @param segs its lines as the BSP tree cut them
 * @param subSectors its convex pieces
 * @param things what was placed on it, as stored
 * @param bsp its tree
 * @param blockMap its lines by blocks, for the collisions
 */
public record Level(
        List<Vertex> vertexes,
        List<Sector> sectors,
        List<Side> sides,
        List<Line> lines,
        List<Seg> segs,
        List<SubSector> subSectors,
        List<MapThing> things,
        Bsp bsp,
        BlockMap blockMap) {

    public Level {
        vertexes = List.copyOf(vertexes);
        sectors = List.copyOf(sectors);
        sides = List.copyOf(sides);
        lines = List.copyOf(lines);
        segs = List.copyOf(segs);
        subSectors = List.copyOf(subSectors);
        things = List.copyOf(things);
    }

    /** The sector where a point in fixed point is (R_PointInSubsector). */
    public Sector sectorAt(int x, int y) {
        return subSectors.get(bsp.subSectorAt(x, y)).sector();
    }
}
