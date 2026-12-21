// Ported from linuxdoom-1.10/v_video.h and v_video.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.video;

import java.nio.ByteBuffer;

/** A picture of 320x200 pixels in memory (screens[0]), where each pixel is a position in a {@link Palette}. */
public final class Screen {

    /** SCREENWIDTH. */
    public static final int WIDTH = 320;

    /** SCREENHEIGHT. */
    public static final int HEIGHT = 200;

    /** post_t: the topdelta that ends a column. */
    private static final int LAST_POST = 0xff;

    /** Row by row, from the top left corner. Bytes, read with Byte.toUnsignedInt: colors go from 0 to 255. */
    private final byte[] pixels = new byte[WIDTH * HEIGHT];

    /** The color of a pixel, from 0 to 255. */
    public int pixel(int x, int y) {
        return Byte.toUnsignedInt(pixels[y * WIDTH + x]);
    }

    public void setPixel(int x, int y, int color) {
        pixels[y * WIDTH + x] = (byte) color;
    }

    /** Copies the pixels, row by row, to an array of WIDTH * HEIGHT bytes: what I_FinishUpdate sends to the window. */
    public void copyTo(byte[] destination) {
        System.arraycopy(pixels, 0, destination, 0, pixels.length);
    }

    /** Makes this screen a copy of another one, such as a background to draw over (V_CopyRect of a whole screen). */
    public void copyFrom(Screen other) {
        System.arraycopy(other.pixels, 0, pixels, 0, pixels.length);
    }

    /** Paints the rows from top to bottom, both included, of a column. Nothing if top is below bottom. */
    public void fillColumn(int x, int top, int bottom, int color) {
        for (int y = top; y <= bottom; y++) {
            pixels[y * WIDTH + x] = (byte) color;
        }
    }

    /**
     * Draws a patch over what there is (V_DrawPatch), with its origin at (x, y). One that does not fit entirely is
     * ignored, like in the original. IllegalArgumentException if the patch is damaged.
     */
    public void drawPatch(int x, int y, ByteBuffer patch) {
        PatchHeader header = PatchHeader.read(patch);
        int left = x - header.left();
        int top = y - header.top();

        if (left < 0 || left + header.width() > WIDTH || top < 0 || top + header.height() > HEIGHT) {
            return;
        }

        try {
            for (int column = 0; column < header.width(); column++) {
                drawColumn(left + column, top, patch, patch.getInt(PatchHeader.SIZE + column * 4));
            }
        } catch (IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("damaged patch", e);
        }
    }

    /**
     * A column is a list of posts, the runs of pixels that are not transparent: the row where it starts (topdelta), how
     * many pixels it has, an unused byte, the pixels and another unused byte. 0xff instead of a row ends the list.
     */
    private void drawColumn(int x, int top, ByteBuffer patch, int offset) {
        int post = offset;

        while (Byte.toUnsignedInt(patch.get(post)) != LAST_POST) {
            int row = top + Byte.toUnsignedInt(patch.get(post));
            int length = Byte.toUnsignedInt(patch.get(post + 1));

            if (row + length > HEIGHT) {
                throw new IllegalArgumentException("damaged patch: a column goes past the bottom of the screen");
            }

            for (int i = 0; i < length; i++) {
                pixels[(row + i) * WIDTH + x] = patch.get(post + 3 + i);
            }

            post += length + 4;
        }
    }
}
