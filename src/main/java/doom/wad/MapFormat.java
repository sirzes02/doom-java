// Ported from linuxdoom-1.10/doomdata.h and p_setup.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the lumps of a map as they are stored. Every number is a little-endian short; like the original, all of them
 * are read with their sign, even vertex indexes, which only matters in maps with more than 32767 vertexes.
 */
public final class MapFormat {

    /** sizeof(mapvertex_t): x and y. */
    private static final int VERTEX_SIZE = 4;

    /** sizeof(maplinedef_t): seven shorts. */
    private static final int LINEDEF_SIZE = 14;

    private MapFormat() {}

    /** The contents of one lump of a map. IllegalArgumentException if the WAD does not have it. */
    public static ByteBuffer findLump(WadFile wad, String map, MapLump lump) {
        int label = wad.find(map).orElseThrow(() -> new IllegalArgumentException("map not found: " + map));
        int index = label + lump.offset();

        if (index >= wad.lumps().size()) {
            throw new IllegalArgumentException("incomplete map: " + map);
        }

        return wad.data(wad.lumps().get(index));
    }

    /** VERTEXES: a list of mapvertex_t. */
    public static List<MapVertex> readVertexes(ByteBuffer data) {
        List<MapVertex> vertexes = new ArrayList<>();

        for (int offset = 0; offset + VERTEX_SIZE <= data.limit(); offset += VERTEX_SIZE) {
            vertexes.add(new MapVertex(data.getShort(offset), data.getShort(offset + 2)));
        }

        return List.copyOf(vertexes);
    }

    /** LINEDEFS: a list of maplinedef_t. */
    public static List<MapLineDef> readLineDefs(ByteBuffer data) {
        List<MapLineDef> lines = new ArrayList<>();

        for (int offset = 0; offset + LINEDEF_SIZE <= data.limit(); offset += LINEDEF_SIZE) {
            lines.add(new MapLineDef(
                    data.getShort(offset),
                    data.getShort(offset + 2),
                    data.getShort(offset + 4),
                    data.getShort(offset + 6),
                    data.getShort(offset + 8),
                    data.getShort(offset + 10),
                    data.getShort(offset + 12)));
        }

        return List.copyOf(lines);
    }
}
