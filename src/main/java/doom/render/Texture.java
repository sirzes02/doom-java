// Ported from linuxdoom-1.10/r_data.c (texture_t, R_GetColumn)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

/**
 * The picture of a wall, ready to be drawn: stored column after column, because walls are drawn in columns. Each column
 * has {@link #ROWS} rows, also in a shorter texture: the original reads that many without looking at the height, so
 * after the last row it goes on with whatever is next in memory. That is why a short texture is not repeated well on a
 * tall wall.
 */
public final class Texture {

    /** The rows R_DrawColumn can read: it takes the row & 127. */
    public static final int ROWS = 128;

    private final int width;
    private final int height;

    /** texturewidthmask: the largest power of two that fits in the width, less one. */
    private final int widthMask;

    private final byte[] pixels;

    /** {@code pixels} has ROWS for each column. */
    Texture(int width, int height, byte[] pixels) {
        this.width = width;
        this.height = height;
        this.widthMask = Integer.highestOneBit(width) - 1;
        this.pixels = pixels;
    }

    /** In map units. */
    public int width() {
        return width;
    }

    /** In map units. */
    public int height() {
        return height;
    }

    /**
     * R_GetColumn and R_DrawColumn: the color of a pixel. Any column and row are good, also negative: the texture is
     * repeated in both directions, as along a wall.
     */
    public int pixel(int column, int row) {
        return Byte.toUnsignedInt(pixels[(column & widthMask) * ROWS + (row & (ROWS - 1))]);
    }
}
