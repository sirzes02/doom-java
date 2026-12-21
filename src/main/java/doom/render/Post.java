// Ported from linuxdoom-1.10/r_defs.h (post_t, column_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** post_t: a run of pixels of a column without holes. Between two of them, what is behind can be seen. */
public final class Post {

    /** Its row, its length and an unused byte. */
    private static final int HEADER_SIZE = 3;

    /** The row of a post that ends the column. */
    private static final int LAST = 0xff;

    private final int top;
    private final byte[] pixels;

    Post(int top, byte[] pixels) {
        this.top = top;
        this.pixels = pixels;
    }

    /**
     * The posts of the column that starts at {@code offset} of a patch. IllegalArgumentException if the patch is
     * damaged.
     */
    static List<Post> read(ByteBuffer patch, int offset) {
        List<Post> posts = new ArrayList<>();

        try {
            while (Byte.toUnsignedInt(patch.get(offset)) != LAST) {
                byte[] pixels = new byte[Byte.toUnsignedInt(patch.get(offset + 1))];
                patch.get(offset + HEADER_SIZE, pixels);
                posts.add(new Post(Byte.toUnsignedInt(patch.get(offset)), pixels));

                // The pixels and another unused byte
                offset += HEADER_SIZE + pixels.length + 1;
            }
        } catch (IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("damaged patch", e);
        }

        return List.copyOf(posts);
    }

    /** topdelta: the row of its first pixel. */
    public int top() {
        return top;
    }

    public int length() {
        return pixels.length;
    }

    /** The color of one of its pixels, from 0 to length() - 1. */
    public int pixel(int row) {
        return Byte.toUnsignedInt(pixels[row]);
    }

    /** The same pixels, some rows lower. */
    Post moved(int rows) {
        return new Post(top + rows, pixels);
    }

    /** Copies its first {@code count} pixels to {@code destination}, from {@code start} on. */
    void copyTo(byte[] destination, int start, int count) {
        System.arraycopy(pixels, 0, destination, start, count);
    }
}
