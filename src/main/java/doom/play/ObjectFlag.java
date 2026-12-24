// Ported from linuxdoom-1.10/p_mobj.h (mobjflag_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

/**
 * What a thing is like or what is happening to it. The original keeps a bit for each one in a number; here they go in a
 * Set. MF_TRANSLATION, the color of each player, is a number and not a flag: it is left for the games with several
 * players.
 */
public enum ObjectFlag {
    /** It can be picked up. */
    SPECIAL,
    SOLID,
    SHOOTABLE,
    /** It is in no list of its sector, so it is not seen. */
    NOSECTOR,
    /** It is not in the block map, so nothing bumps into it. */
    NOBLOCKMAP,
    /** A deaf monster: it waits until it sees the player. */
    AMBUSH,
    JUSTHIT,
    JUSTATTACKED,
    /** It hangs from the ceiling. */
    SPAWNCEILING,
    NOGRAVITY,
    /** It can go down high steps. */
    DROPOFF,
    /** It picks things up. */
    PICKUP,
    /** It goes through walls. */
    NOCLIP,
    /** It slides along walls. */
    SLIDE,
    /** It flies. */
    FLOAT,
    TELEPORT,
    MISSILE,
    /** A dead monster left it. */
    DROPPED,
    /** It is seen blurred, like a spectre. */
    SHADOW,
    /** It does not bleed, like a barrel. */
    NOBLOOD,
    CORPSE,
    INFLOAT,
    /** It counts for the kills at the end of the level. */
    COUNTKILL,
    /** It counts for the items at the end of the level. */
    COUNTITEM,
    /** A lost soul that attacks. */
    SKULLFLY,
    /** It is not in deathmatch games, like the keys. */
    NOTDMATCH
}
