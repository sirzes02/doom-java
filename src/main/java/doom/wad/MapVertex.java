// Ported from linuxdoom-1.10/doomdata.h (mapvertex_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

/**
 * A point of the map, in map units (whole numbers, not fixed point). For scale, the player is 32 units wide.
 *
 * @param x grows to the east
 * @param y grows to the north
 */
public record MapVertex(int x, int y) {}
