// Ported from linuxdoom-1.10/doomdata.h and p_setup.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Reads the lumps of a map as they are stored. Every number is a little-endian short read with its sign, like the
 * original, even indexes, which only matters in maps with more than 32767 pieces. The children of a node are the
 * exception: the original keeps them in an unsigned short.
 */
public final class MapFormat {

    /** sizeof(mapthing_t): five shorts. */
    private static final int THING_SIZE = 10;

    /** sizeof(maplinedef_t): seven shorts. */
    private static final int LINEDEF_SIZE = 14;

    /** sizeof(mapsidedef_t): two shorts, three names and a short. */
    private static final int SIDEDEF_SIZE = 30;

    /** sizeof(mapsector_t): two shorts, two names and three shorts. */
    private static final int SECTOR_SIZE = 26;

    /** The names of textures and flats, like those of lumps, have up to 8 characters. */
    private static final int NAME_SIZE = 8;

    /** sizeof(mapvertex_t): x and y. */
    private static final int VERTEX_SIZE = 4;

    /** sizeof(mapseg_t): six shorts. */
    private static final int SEG_SIZE = 12;

    /** sizeof(mapsubsector_t): two shorts. */
    private static final int SUBSECTOR_SIZE = 4;

    /** sizeof(mapnode_t): four shorts, two boxes of four and two children. */
    private static final int NODE_SIZE = 28;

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

    /** THINGS: a list of mapthing_t. */
    public static List<MapThing> readThings(ByteBuffer data) {
        return readAll(
                data,
                THING_SIZE,
                offset -> new MapThing(
                        data.getShort(offset),
                        data.getShort(offset + 2),
                        data.getShort(offset + 4),
                        data.getShort(offset + 6),
                        data.getShort(offset + 8)));
    }

    /** LINEDEFS: a list of maplinedef_t. */
    public static List<MapLineDef> readLineDefs(ByteBuffer data) {
        return readAll(
                data,
                LINEDEF_SIZE,
                offset -> new MapLineDef(
                        data.getShort(offset),
                        data.getShort(offset + 2),
                        data.getShort(offset + 4),
                        data.getShort(offset + 6),
                        data.getShort(offset + 8),
                        data.getShort(offset + 10),
                        data.getShort(offset + 12)));
    }

    /** SIDEDEFS: a list of mapsidedef_t. */
    public static List<MapSideDef> readSideDefs(ByteBuffer data) {
        return readAll(
                data,
                SIDEDEF_SIZE,
                offset -> new MapSideDef(
                        data.getShort(offset),
                        data.getShort(offset + 2),
                        readName(data, offset + 4),
                        readName(data, offset + 12),
                        readName(data, offset + 20),
                        data.getShort(offset + 28)));
    }

    /** VERTEXES: a list of mapvertex_t. */
    public static List<MapVertex> readVertexes(ByteBuffer data) {
        return readAll(data, VERTEX_SIZE, offset -> new MapVertex(data.getShort(offset), data.getShort(offset + 2)));
    }

    /** SEGS: a list of mapseg_t. */
    public static List<MapSeg> readSegs(ByteBuffer data) {
        return readAll(
                data,
                SEG_SIZE,
                offset -> new MapSeg(
                        data.getShort(offset),
                        data.getShort(offset + 2),
                        data.getShort(offset + 4),
                        data.getShort(offset + 6),
                        data.getShort(offset + 8),
                        data.getShort(offset + 10)));
    }

    /** SSECTORS: a list of mapsubsector_t. */
    public static List<MapSubSector> readSubSectors(ByteBuffer data) {
        return readAll(
                data, SUBSECTOR_SIZE, offset -> new MapSubSector(data.getShort(offset), data.getShort(offset + 2)));
    }

    /** NODES: a list of mapnode_t. */
    public static List<MapNode> readNodes(ByteBuffer data) {
        return readAll(
                data,
                NODE_SIZE,
                offset -> new MapNode(
                        data.getShort(offset),
                        data.getShort(offset + 2),
                        data.getShort(offset + 4),
                        data.getShort(offset + 6),
                        readBox(data, offset + 8),
                        readBox(data, offset + 16),
                        Short.toUnsignedInt(data.getShort(offset + 24)),
                        Short.toUnsignedInt(data.getShort(offset + 26))));
    }

    /** SECTORS: a list of mapsector_t. */
    public static List<MapSector> readSectors(ByteBuffer data) {
        return readAll(
                data,
                SECTOR_SIZE,
                offset -> new MapSector(
                        data.getShort(offset),
                        data.getShort(offset + 2),
                        readName(data, offset + 4),
                        readName(data, offset + 12),
                        data.getShort(offset + 20),
                        data.getShort(offset + 22),
                        data.getShort(offset + 24)));
    }

    /** bbox[i]: top, bottom, left and right, as in m_bbox.h. */
    private static MapBox readBox(ByteBuffer data, int offset) {
        return new MapBox(
                data.getShort(offset), data.getShort(offset + 2), data.getShort(offset + 4), data.getShort(offset + 6));
    }

    /** A name of up to 8 characters: a shorter one is filled with zeros. */
    private static String readName(ByteBuffer data, int offset) {
        StringBuilder name = new StringBuilder();

        for (int i = 0; i < NAME_SIZE; i++) {
            int letter = Byte.toUnsignedInt(data.get(offset + i));

            if (letter == 0) {
                break;
            }

            name.append((char) letter);
        }

        return name.toString();
    }

    /**
     * Reads one record of {@code size} bytes after another, while a whole one fits. Bytes left at the end, too few for
     * a record, are ignored, as the original did when it divided the size of the lump.
     */
    private static <T> List<T> readAll(ByteBuffer data, int size, IntFunction<T> readOne) {
        List<T> records = new ArrayList<>();
        for (int offset = 0; offset + size <= data.limit(); offset += size) {
            records.add(readOne.apply(offset));
        }
        return List.copyOf(records);
    }
}
