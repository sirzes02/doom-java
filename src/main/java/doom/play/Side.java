// Ported from linuxdoom-1.10/r_defs.h (side_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

/**
 * One of the two faces of a line. The original keeps the number of each texture; the names stay until there are
 * textures to look up.
 *
 * @param textureOffset how far its textures are moved to the left, in fixed point
 * @param rowOffset and how far up
 * @param topTexture "-" for none
 * @param bottomTexture "-" for none
 * @param middleTexture "-" for none
 * @param sector the sector in front of it
 */
public record Side(
        int textureOffset,
        int rowOffset,
        String topTexture,
        String bottomTexture,
        String middleTexture,
        Sector sector) {

    /** The name of no texture: texture number 0 in the original. */
    public static final String NO_TEXTURE = "-";
}
