// Ported from linuxdoom-1.10/r_defs.h (side_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

/**
 * One of the two faces of a line. Like Sector, it is a class because it changes during the game: some walls scroll. The
 * original keeps the number of each texture instead of its name.
 */
public final class Side {

    /** The name of no texture: texture number 0 in the original. */
    public static final String NO_TEXTURE = "-";

    private final int rowOffset;
    private final String topTexture;
    private final String bottomTexture;
    private final String middleTexture;
    private final Sector sector;

    private int textureOffset;

    /** Offsets are in fixed point. */
    public Side(
            int textureOffset,
            int rowOffset,
            String topTexture,
            String bottomTexture,
            String middleTexture,
            Sector sector) {
        this.textureOffset = textureOffset;
        this.rowOffset = rowOffset;
        this.topTexture = topTexture;
        this.bottomTexture = bottomTexture;
        this.middleTexture = middleTexture;
        this.sector = sector;
    }

    /** How far its textures are moved to the left, in fixed point. */
    public int textureOffset() {
        return textureOffset;
    }

    public void setTextureOffset(int textureOffset) {
        this.textureOffset = textureOffset;
    }

    /** And how far up. */
    public int rowOffset() {
        return rowOffset;
    }

    /** "-" for none. */
    public String topTexture() {
        return topTexture;
    }

    /** "-" for none. */
    public String bottomTexture() {
        return bottomTexture;
    }

    /** "-" for none. */
    public String middleTexture() {
        return middleTexture;
    }

    /** The sector in front of it. */
    public Sector sector() {
        return sector;
    }
}
