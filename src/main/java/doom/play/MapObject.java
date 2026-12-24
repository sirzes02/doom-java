// Ported from linuxdoom-1.10/p_mobj.h (mobj_t) and p_mobj.c (P_SpawnMapThing, P_SpawnMobj)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.math.Angle;
import doom.math.Fixed;
import doom.wad.MapThing;
import java.util.List;

/**
 * mobj_t: a thing that is in the level, such as a monster, a barrel or a weapon to take. For now, only what is needed
 * to see it; the rest comes with the simulation, in phase 6.
 *
 * @param kind what it is
 * @param x where it is, in fixed point
 * @param y where it is, in fixed point
 * @param z the height of its feet, in fixed point
 * @param angle where it looks
 * @param sprite the 4 letters of its sprite
 * @param frame 0 for A
 * @param bright seen with all the light, like a lamp (FF_FULLBRIGHT)
 * @param sector where it is
 */
public record MapObject(
        ObjectKind kind, int x, int y, int z, int angle, String sprite, int frame, boolean bright, Sector sector) {

    /** The bit of the medium skill in the options: 1 << (sk_medium - 1). */
    private static final int MEDIUM_SKILL = 2;

    /** Only in games with several players. It has no name in the original. */
    private static final int ONLY_MULTIPLAYER = 16;

    /** The places where the 4 players start are numbered from 1 to 4. */
    private static final int LAST_PLAYER_START = 4;

    /** A place where players start in a deathmatch. */
    private static final int DEATHMATCH_START = 11;

    /** The direction a thing looks in. There are only 8: the degrees in between are lost. */
    public static int angleOf(MapThing thing) {
        return Angle.ANG45 * (thing.angle() / 45);
    }

    /**
     * P_SpawnMapThing for all the things of a level, with one player and the medium skill. The players come later: the
     * places where they start are not things.
     */
    public static List<MapObject> spawnAll(Level level) {
        return level.things().stream()
                .filter(MapObject::isInGame)
                .map(thing -> spawn(level, thing))
                .toList();
    }

    private static boolean isInGame(MapThing thing) {
        return thing.type() > LAST_PLAYER_START
                && thing.type() != DEATHMATCH_START
                && (thing.options() & ONLY_MULTIPLAYER) == 0
                && (thing.options() & MEDIUM_SKILL) != 0;
    }

    /** The rest of P_SpawnMapThing, and P_SpawnMobj. */
    private static MapObject spawn(Level level, MapThing thing) {
        ObjectKind kind = Info.kindOf(thing.type())
                .orElseThrow(() -> new IllegalArgumentException(
                        "unknown thing " + thing.type() + " at (" + thing.x() + ", " + thing.y() + ")"));
        ObjectInfo info = Info.of(kind);
        State state = Info.state(info.spawnState());
        int x = Fixed.fromInt(thing.x());
        int y = Fixed.fromInt(thing.y());
        Sector sector = level.sectorAt(x, y);
        // ONCEILINGZ or ONFLOORZ
        int z = info.flags().contains(ObjectFlag.SPAWNCEILING)
                ? sector.ceilingHeight() - info.height()
                : sector.floorHeight();

        return new MapObject(kind, x, y, z, angleOf(thing), state.sprite(), state.frame(), state.bright(), sector);
    }
}
