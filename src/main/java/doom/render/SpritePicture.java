// Ported from linuxdoom-1.10/r_data.c (R_InitSpriteLumps)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.math.Fixed;
import doom.video.PatchHeader;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * A picture of a thing: a patch with the place of the thing in it (spritewidth, spriteoffset and spritetopoffset). In a
 * monster, that place is between its feet.
 */
public final class SpritePicture {

    private final int width;
    private final int left;
    private final int top;
    private final List<List<Post>> columns;

    public SpritePicture(int width, int left, int top, List<List<Post>> columns) {
        this.width = width;
        this.left = left;
        this.top = top;
        this.columns = columns;
    }

    /** IllegalArgumentException if the patch is damaged. */
    static SpritePicture read(ByteBuffer patch) {
        try {
            PatchHeader header = PatchHeader.read(patch);
            List<List<Post>> columns = new ArrayList<>();

            for (int x = 0; x < header.width(); x++) {
                columns.add(Post.read(patch, patch.getInt(PatchHeader.SIZE + x * 4)));
            }

            return new SpritePicture(
                    Fixed.fromInt(header.width()),
                    Fixed.fromInt(header.left()),
                    Fixed.fromInt(header.top()),
                    List.copyOf(columns));
        } catch (IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("damaged sprite", e);
        }
    }

    /** In fixed point. */
    public int width() {
        return width;
    }

    /** How far the thing is from the left edge of the picture, in fixed point. */
    public int left() {
        return left;
    }

    /** How high the picture goes over the thing, in fixed point. */
    public int top() {
        return top;
    }

    /** The posts of column x, from 0 to the width less one. */
    public List<Post> column(int x) {
        return columns.get(x);
    }
}
