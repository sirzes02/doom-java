// Ported from linuxdoom-1.10/r_data.c (the flats) and r_draw.c (R_DrawSpan)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

/** The picture of a floor or a ceiling: 64x64 pixels row by row, without header. */
public final class Flat {

    /** Its width and its height. */
    public static final int SIZE = 64;

    private final byte[] pixels;

    /** {@code pixels} has SIZE * SIZE. */
    Flat(byte[] pixels) {
        this.pixels = pixels;
    }

    /**
     * The color of a pixel, as R_DrawSpan finds it. Any column and row are good, also negative: the flat is repeated
     * all over the floor.
     */
    public int pixel(int column, int row) {
        return Byte.toUnsignedInt(pixels[(row & (SIZE - 1)) * SIZE + (column & (SIZE - 1))]);
    }
}
