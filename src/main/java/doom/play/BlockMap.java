// Ported from linuxdoom-1.10/p_setup.c (P_LoadBlockMap) and p_maputl.c (P_BlockLinesIterator,
// P_BlockThingsIterator)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.math.Fixed;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The map divided in square blocks of 128 units, with the lines that go through each one (the lump BLOCKMAP) and the
 * things that are in it. To know what something hits, it is enough to look at the blocks around it, and not at the
 * hundreds of lines of the map.
 */
public final class BlockMap {

    /** MAPBLOCKSHIFT: from fixed point to blocks. 2^7 is 128 units. */
    private static final int BLOCK_SHIFT = Fixed.FRAC_BITS + 7;

    /** The corner, the columns and the rows, before the position of each list. */
    private static final int HEADER_SIZE = 4;

    /** The corner at the south west, in fixed point. */
    private final int originX;

    private final int originY;
    private final int columns;
    private final int rows;

    /** Row after row. */
    private final List<Block> blocks = new ArrayList<>();

    /** IllegalArgumentException if the lump is damaged or has a line that does not exist. */
    BlockMap(ByteBuffer data, List<Line> lines) {
        try {
            originX = Fixed.fromInt(numberAt(data, 0));
            originY = Fixed.fromInt(numberAt(data, 1));
            columns = numberAt(data, 2);
            rows = numberAt(data, 3);

            for (int i = 0; i < columns * rows; i++) {
                // The original reads it with its sign, so it gets lost in the largest maps. Here they work
                int position = Short.toUnsignedInt(numberAt(data, HEADER_SIZE + i));
                blocks.add(new Block(readLines(data, position, lines), new ArrayList<>()));
            }
        } catch (IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("damaged block map", e);
        }
    }

    /** All the lists start with a 0 that means nothing. The original takes it for the line 0, and so do we. */
    private static List<Line> readLines(ByteBuffer data, int start, List<Line> lines) {
        List<Line> found = new ArrayList<>();
        int position = start;

        while (numberAt(data, position) != -1) {
            found.add(lines.get(Short.toUnsignedInt(numberAt(data, position))));
            position++;
        }

        return List.copyOf(found);
    }

    /** The whole lump is made of shorts, and the positions in it are also counted in shorts. */
    private static short numberAt(ByteBuffer data, int position) {
        return data.getShort(position * 2);
    }

    /** The column of blocks of a point in fixed point. It can be out of the map, also with a negative number. */
    public int columnOf(int x) {
        return (x - originX) >> BLOCK_SHIFT;
    }

    /** And its row. */
    public int rowOf(int y) {
        return (y - originY) >> BLOCK_SHIFT;
    }

    /** The lines of a block, or none if it is out of the map. A long line is in several blocks. */
    public List<Line> linesAt(int column, int row) {
        return isInside(column, row) ? blockAt(column, row).lines() : List.of();
    }

    /** blocklinks: the things whose center is in a block. The last one that came is the first. */
    public List<MapObject> objectsAt(int column, int row) {
        return isInside(column, row)
                ? Collections.unmodifiableList(blockAt(column, row).objects())
                : List.of();
    }

    /** Only for MapObject, which knows when it comes and goes. Out of the map there is no block to put it in. */
    void add(MapObject object) {
        int column = columnOf(object.x());
        int row = rowOf(object.y());

        if (isInside(column, row)) {
            blockAt(column, row).objects().addFirst(object);
        }
    }

    /** It has to be where it was when it was added. */
    void remove(MapObject object) {
        int column = columnOf(object.x());
        int row = rowOf(object.y());

        if (isInside(column, row)) {
            blockAt(column, row).objects().remove(object);
        }
    }

    private boolean isInside(int column, int row) {
        return column >= 0 && row >= 0 && column < columns && row < rows;
    }

    private Block blockAt(int column, int row) {
        return blocks.get(row * columns + column);
    }

    /** The lines never change, and the things do. */
    private record Block(List<Line> lines, List<MapObject> objects) {}
}
