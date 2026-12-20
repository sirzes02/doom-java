// Ported from linuxdoom-1.10/doomdata.h (mapthing_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

/**
 * A thing placed on the map: a monster, an item, a lamp... or where a player starts.
 *
 * @param x where it is
 * @param y where it is
 * @param angle where it looks, in degrees: 0 is east and 90 is north
 * @param type what it is, such as {@link #PLAYER1_START}
 * @param options the skill levels it appears in, and whether it is deaf or only in multiplayer games
 */
public record MapThing(int x, int y, int angle, int type, int options) {

    /** Where the first player starts. */
    public static final int PLAYER1_START = 1;
}
