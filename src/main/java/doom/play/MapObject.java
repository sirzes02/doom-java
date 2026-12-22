// Ported from linuxdoom-1.10/p_mobj.h (mobj_t), p_mobj.c (P_SpawnMapThing) and info.c (the spawn states)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.math.Angle;
import doom.math.Fixed;
import doom.wad.MapThing;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * mobj_t: a thing that is in the level, such as a monster, a barrel or a weapon to take. For now, only what is needed
 * to see it; the rest comes with the simulation, in phase 6.
 *
 * @param x where it is, in fixed point
 * @param y where it is, in fixed point
 * @param z the height of its feet, in fixed point
 * @param angle where it looks
 * @param sprite the 4 letters of its sprite
 * @param frame 0 for A
 * @param bright seen with all the light, like a lamp (FF_FULLBRIGHT)
 * @param sector where it is
 */
public record MapObject(int x, int y, int z, int angle, String sprite, int frame, boolean bright, Sector sector) {

    /** The bit of the medium skill in the options: 1 << (sk_medium - 1). */
    private static final int MEDIUM_SKILL = 2;

    /** Only in games with several players. It has no name in the original. */
    private static final int ONLY_MULTIPLAYER = 16;

    /** The things of E1M1. The rest will come in phase 6, with the whole tables of info.c. */
    private static final List<Look> LOOKS = List.of(
            new Look(10, "PLAY", 'W', false), // the remains of a player
            new Look(12, "PLAY", 'W', false), // the same
            new Look(15, "PLAY", 'N', false), // a dead player
            new Look(24, "POL5", 'A', false), // a pool of blood and bones
            new Look(35, "CBRA", 'A', true), // a candelabra
            new Look(48, "ELEC", 'A', false), // a tall technological pillar
            new Look(2001, "SHOT", 'A', false), // the shotgun
            new Look(2007, "CLIP", 'A', false), // bullets
            new Look(2008, "SHEL", 'A', false), // shells
            new Look(2011, "STIM", 'A', false), // a stimpack
            new Look(2012, "MEDI", 'A', false), // a medikit
            new Look(2014, "BON1", 'A', false), // a health potion
            new Look(2015, "BON2", 'A', false), // an armor helmet
            new Look(2018, "ARM1", 'A', false), // the green armor
            new Look(2019, "ARM2", 'A', false), // the blue armor
            new Look(2028, "COLU", 'A', true), // a lamp
            new Look(2035, "BAR1", 'A', false), // a barrel
            new Look(2048, "AMMO", 'A', false), // a box of bullets
            new Look(2049, "SBOX", 'A', false), // a box of shells
            new Look(3001, "TROO", 'A', false), // an imp
            new Look(3004, "POSS", 'A', false)); // a former human

    /** The direction a thing looks in. There are only 8: the degrees in between are lost. */
    public static int angleOf(MapThing thing) {
        return Angle.ANG45 * (thing.angle() / 45);
    }

    /**
     * P_SpawnMapThing for all the things of a level, with one player and the medium skill. Player starts are not
     * things. The original stops the game with a type it does not know; until info.c comes, only those of E1M1 are
     * known and the rest are left out.
     */
    public static List<MapObject> spawnAll(Level level) {
        List<MapObject> objects = new ArrayList<>();

        for (MapThing thing : level.things()) {
            Optional<Look> look = LOOKS.stream()
                    .filter(candidate -> candidate.type() == thing.type())
                    .findFirst();

            if ((thing.options() & ONLY_MULTIPLAYER) != 0 || (thing.options() & MEDIUM_SKILL) == 0 || look.isEmpty()) {
                continue;
            }

            int x = Fixed.fromInt(thing.x());
            int y = Fixed.fromInt(thing.y());
            // ONFLOORZ: on the floor of its sector
            Sector sector = level.sectorAt(x, y);
            objects.add(new MapObject(
                    x,
                    y,
                    sector.floorHeight(),
                    angleOf(thing),
                    look.get().sprite(),
                    look.get().frame() - 'A',
                    look.get().bright(),
                    sector));
        }

        return List.copyOf(objects);
    }

    /**
     * How a kind of thing is seen when it appears: the sprite and frame of its spawnstate in info.c.
     *
     * @param type its number in the map (doomednum)
     */
    private record Look(int type, String sprite, char frame, boolean bright) {}
}
