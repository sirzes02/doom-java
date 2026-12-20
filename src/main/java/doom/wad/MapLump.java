// Ported from linuxdoom-1.10/doomdata.h (ML_LABEL to ML_BLOCKMAP)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

/** The lumps of a map. A map is an empty lump with its name, such as E1M1, followed by these lumps in this order. */
public enum MapLump {
    /** The empty lump with the map's name, such as E1M1. */
    LABEL(0),
    /** Monsters, items and where the players start. */
    THINGS(1),
    /** The lines of the map, as drawn in the editor. */
    LINEDEFS(2),
    /** The textures of each side of a line. */
    SIDEDEFS(3),
    /** The points the lines join. */
    VERTEXES(4),
    /** Pieces of lines, cut by the BSP builder. */
    SEGS(5),
    /** Convex areas, lists of segs. */
    SSECTORS(6),
    /** The BSP tree. */
    NODES(7),
    /** Areas with a floor, a ceiling and a light level. */
    SECTORS(8),
    /** Which sectors can see which. */
    REJECT(9),
    /** A grid of the lines, for collisions. */
    BLOCKMAP(10);

    private final int offset;

    MapLump(int offset) {
        this.offset = offset;
    }

    /** How many lumps after the map's name this one is. */
    public int offset() {
        return offset;
    }
}
