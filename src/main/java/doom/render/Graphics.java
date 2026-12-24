// Ported from linuxdoom-1.10/r_data.c (R_InitData)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.wad.WadFile;

/** What the renderer needs from the WAD, the same for all the maps (R_InitData). */
public record Graphics(Textures textures, Flats flats, SpriteFrames sprites, Lights lights) {

    /** IllegalArgumentException if a lump is missing or damaged. */
    public static Graphics read(WadFile wad) {
        return new Graphics(new Textures(wad), new Flats(wad), new SpriteFrames(wad), new Lights(wad));
    }

    /** Moves the animated pictures to a tic, counted from 0. */
    public void update(int tic) {
        textures.update(tic);
        flats.update(tic);
    }
}
