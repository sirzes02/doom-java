// Ported from linuxdoom-1.10/i_video.c (UploadNewPalette) and st_stuff.c (the palettes of PLAYPAL)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.video;

import java.nio.ByteBuffer;

/** The 256 colors that can be on screen at the same time. A pixel of the screen is a position in this list. */
public final class Palette {

    /** Colors in one palette. */
    public static final int COLORS = 256;

    /** Bytes of one palette in PLAYPAL: red, green and blue for each color. */
    private static final int SIZE = COLORS * 3;

    /** Each color as 0xRRGGBB, the way Java's images store them. */
    private final int[] colors = new int[COLORS];

    private Palette() {}

    /**
     * One of the palettes of the PLAYPAL lump: 0 is the normal one, 1 to 8 turn red with pain, 9 to 12 turn yellow when
     * picking something up, and 13 is the green of the radiation suit. IllegalArgumentException if it does not exist.
     */
    public static Palette read(ByteBuffer playpal, int index) {
        if (index < 0 || index >= playpal.limit() / SIZE) {
            throw new IllegalArgumentException("palette " + index + " not found");
        }

        Palette palette = new Palette();
        int start = index * SIZE;

        for (int color = 0; color < COLORS; color++) {
            int red = Byte.toUnsignedInt(playpal.get(start + color * 3));
            int green = Byte.toUnsignedInt(playpal.get(start + color * 3 + 1));
            int blue = Byte.toUnsignedInt(playpal.get(start + color * 3 + 2));
            palette.colors[color] = red << 16 | green << 8 | blue;
        }

        return palette;
    }

    /** The color as 0xRRGGBB. */
    public int rgb(int color) {
        return colors[color];
    }

    /** All the colors as 0xRRGGBB, in a new array: changing it does not change the palette. */
    public int[] rgbs() {
        return colors.clone();
    }
}
