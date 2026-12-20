// Ported from linuxdoom-1.10/r_defs.h (patch_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.video;

import java.nio.ByteBuffer;

/**
 * The start of a patch, the format of every picture with transparent parts: menus, status bar, sprites, wall pieces.
 *
 * @param width in pixels, which is also the number of columns
 * @param height in pixels
 * @param left how far the picture's origin is from its left edge (leftoffset). In a monster it is between its feet
 * @param top how far the picture's origin is from its top edge (topoffset)
 */
public record PatchHeader(int width, int height, int left, int top) {

    /** Bytes before the list of columns: four shorts. */
    public static final int SIZE = 8;

    public static PatchHeader read(ByteBuffer patch) {
        return new PatchHeader(patch.getShort(0), patch.getShort(2), patch.getShort(4), patch.getShort(6));
    }
}
