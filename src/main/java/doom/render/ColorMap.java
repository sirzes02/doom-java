// Ported from linuxdoom-1.10/r_defs.h (lighttable_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

/** For each color of the palette, the one to draw in its place: one of the light tables of COLORMAP. */
public final class ColorMap {

    /** One color for each color of the palette. */
    public static final int SIZE = 256;

    private final byte[] colors;

    /** {@code colors} has SIZE. */
    ColorMap(byte[] colors) {
        this.colors = colors;
    }

    /** The color to draw instead of this one. */
    public int apply(int color) {
        return Byte.toUnsignedInt(colors[color]);
    }
}
