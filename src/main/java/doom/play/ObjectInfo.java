// Ported from linuxdoom-1.10/info.h (mobjinfo_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.sound.SoundId;
import java.util.Set;

/**
 * What all the things of a kind have in common. A state that is StateId.NULL is something they never do.
 *
 * @param mapNumber their number in the maps, or -1 if they cannot be there (doomednum)
 * @param spawnState the state they appear in
 * @param health how much damage they take before they die
 * @param seeState when they see the player
 * @param seeSound the sound they make then
 * @param reactionTime tics until they attack
 * @param attackSound when they attack
 * @param painState when they are hurt
 * @param painChance how often that happens, out of 256
 * @param painSound the sound they make then
 * @param meleeState when they attack from near
 * @param missileState when they attack from far
 * @param deathState when they die
 * @param gibState when they die in pieces (xdeathstate)
 * @param deathSound the sound they make then
 * @param speed in map units for the monsters, and in fixed point for what they shoot
 * @param radius half their width, in fixed point
 * @param height in fixed point
 * @param mass how hard they are to push
 * @param damage what they do when they hit
 * @param activeSound the sound they make while they walk
 * @param flags what they are like
 * @param raiseState when an arch-vile brings them back to life
 */
public record ObjectInfo(
        int mapNumber,
        StateId spawnState,
        int health,
        StateId seeState,
        SoundId seeSound,
        int reactionTime,
        SoundId attackSound,
        StateId painState,
        int painChance,
        SoundId painSound,
        StateId meleeState,
        StateId missileState,
        StateId deathState,
        StateId gibState,
        SoundId deathSound,
        int speed,
        int radius,
        int height,
        int mass,
        int damage,
        SoundId activeSound,
        Set<ObjectFlag> flags,
        StateId raiseState) {

    public ObjectInfo {
        flags = Set.copyOf(flags);
    }
}
