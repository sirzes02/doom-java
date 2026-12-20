// Ported from linuxdoom-1.10/doomdata.h (mapsidedef_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

/**
 * One of the two faces of a line: its textures and the sector in front of it. A texture called "-" is none.
 *
 * @param textureOffset how far its textures are moved to the left
 * @param rowOffset and how far up
 * @param topTexture above the opening of a line with two sides, when the ceiling behind is lower
 * @param bottomTexture below it, when the floor behind is higher: a step
 * @param middleTexture the wall itself, or bars on a line with two sides
 * @param sector index of the sector in front of it
 */
public record MapSideDef(
        int textureOffset, int rowOffset, String topTexture, String bottomTexture, String middleTexture, int sector) {}
