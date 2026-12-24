// Ported from linuxdoom-1.10/p_mobj.h (mobj_t), p_mobj.c and p_maputl.c (P_SetThingPosition,
// P_UnsetThingPosition)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.math.Angle;
import doom.math.Fixed;
import doom.math.Random;
import doom.wad.MapThing;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * mobj_t: a thing that is in the level, such as a monster, a barrel or a weapon to take. It goes through the states of
 * its animation, and Movement moves it. Positions are in fixed point. In the original its first field is a thinker_t:
 * here it is a Thinker.
 */
public final class MapObject extends Thinker {

    /** The bit of the medium skill in the options: 1 << (sk_medium - 1). */
    private static final int MEDIUM_SKILL = 2;

    /** Only in games with several players. It has no name in the original. */
    private static final int ONLY_MULTIPLAYER = 16;

    /** The places where the 4 players start are numbered from 1 to 4. */
    private static final int LAST_PLAYER_START = 4;

    /** A place where players start in a deathmatch. */
    private static final int DEATHMATCH_START = 11;

    private final ObjectKind kind;
    /** It starts with those of its kind. */
    private final Set<ObjectFlag> flags;

    private int x;
    private int y;
    private int z;
    private int angle;
    private Sector sector;
    private int floorZ;
    private int ceilingZ;

    private StateId stateId;

    /** How long it will still be in its state, or State.FOREVER. */
    private int tics;

    /**
     * A thing in the first state of its kind. Without its action, as in P_SpawnMobj: the level may not be ready yet.
     */
    public MapObject(ObjectKind kind, int x, int y, int z, int angle, Sector sector) {
        this.kind = kind;
        this.x = x;
        this.y = y;
        this.z = z;
        this.angle = angle;
        this.sector = sector;
        this.floorZ = sector.floorHeight();
        this.ceilingZ = sector.ceilingHeight();
        this.flags = EnumSet.noneOf(ObjectFlag.class);
        this.flags.addAll(Info.of(kind).flags());
        this.stateId = Info.of(kind).spawnState();
        this.tics = state().tics();
    }

    /** The direction a thing looks in. There are only 8: the degrees in between are lost. */
    public static int angleOf(MapThing thing) {
        return Angle.ANG45 * (thing.angle() / 45);
    }

    /**
     * P_SpawnMapThing for all the things of a level, with one player and the medium skill. They are not in the map
     * until World adds them.
     */
    public static List<MapObject> spawnAll(Level level, Random random) {
        List<MapObject> objects = new ArrayList<>();

        for (MapThing thing : level.things()) {
            if (isInGame(thing)) {
                objects.add(spawn(level, thing, random));
            }
        }

        return objects;
    }

    private static boolean isInGame(MapThing thing) {
        // The first player is always there. The others are not playing
        if (thing.type() <= LAST_PLAYER_START) {
            return thing.type() == MapThing.PLAYER1_START;
        }

        return thing.type() != DEATHMATCH_START
                && (thing.options() & ONLY_MULTIPLAYER) == 0
                && (thing.options() & MEDIUM_SKILL) != 0;
    }

    /** The rest of P_SpawnMapThing, P_SpawnPlayer and P_SpawnMobj. */
    private static MapObject spawn(Level level, MapThing thing, Random random) {
        ObjectKind kind = kindOf(thing);
        ObjectInfo info = Info.of(kind);
        int x = Fixed.fromInt(thing.x());
        int y = Fixed.fromInt(thing.y());
        Sector sector = level.sectorAt(x, y);
        // ONCEILINGZ or ONFLOORZ
        int z = info.flags().contains(ObjectFlag.SPAWNCEILING)
                ? sector.ceilingHeight() - info.height()
                : sector.floorHeight();
        MapObject object = new MapObject(kind, x, y, z, angleOf(thing), sector);

        // lastlook: the player a monster looks for first. There is only one, but the number has to be taken: without
        // it, all the ones after it would be others
        random.next();

        // Each one starts at another moment of its state, so that they do not all move at once
        if (object.tics > 0) {
            object.tics = 1 + random.next() % object.tics;
        }

        return object;
    }

    private static ObjectKind kindOf(MapThing thing) {
        // The player has no number in mobjinfo
        if (thing.type() == MapThing.PLAYER1_START) {
            return ObjectKind.PLAYER;
        }

        return Info.kindOf(thing.type())
                .orElseThrow(() -> new IllegalArgumentException(
                        "unknown thing " + thing.type() + " at (" + thing.x() + ", " + thing.y() + ")"));
    }

    /** P_MobjThinker and, when it has to disappear, P_RemoveMobj. */
    @Override
    protected void think(World world) {
        if (!update()) {
            leaveMap(world.level());
            remove();
        }
    }

    /** One tic (P_MobjThinker, its last part). False if it has to disappear. */
    public boolean update() {
        if (tics == State.FOREVER) {
            return true;
        }

        tics--;

        return tics != 0 || setState(state().next());
    }

    /**
     * P_SetMobjState: goes into a state, and on to the next ones while they last 0 tics. False if it has to disappear,
     * which is what StateId.NULL means.
     */
    public boolean setState(StateId id) {
        StateId next = id;

        do {
            stateId = next;

            if (next == StateId.NULL) {
                return false;
            }

            tics = state().tics();
            // Here the original calls the action of the state. They come with the monsters and the weapons
            next = state().next();
        } while (tics == 0);

        return true;
    }

    /**
     * P_SetThingPosition: tells the sector and the block where it is that they have it. Some things cannot be seen, and
     * others cannot be hit.
     */
    void enterMap(Level level) {
        if (!has(ObjectFlag.NOSECTOR)) {
            sector.addObject(this);
        }

        if (!has(ObjectFlag.NOBLOCKMAP)) {
            level.blockMap().add(this);
        }
    }

    /** P_UnsetThingPosition: the opposite. It goes before any change of its position. */
    void leaveMap(Level level) {
        if (!has(ObjectFlag.NOSECTOR)) {
            sector.removeObject(this);
        }

        if (!has(ObjectFlag.NOBLOCKMAP)) {
            level.blockMap().remove(this);
        }
    }

    /** Puts it in a place that has already been checked: the end of P_TryMove. */
    void moveTo(Level level, int newX, int newY, Spot spot) {
        leaveMap(level);
        x = newX;
        y = newY;
        sector = spot.sector();
        floorZ = spot.floor();
        ceilingZ = spot.ceiling();
        enterMap(level);
    }

    private State state() {
        return Info.state(stateId);
    }

    public ObjectKind kind() {
        return kind;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    /** The height of its feet. */
    public int z() {
        return z;
    }

    public void setZ(int z) {
        this.z = z;
    }

    /** The highest floor it touches. With a foot on a step, it is not the one of its sector. */
    public int floorZ() {
        return floorZ;
    }

    /** The lowest ceiling over it. */
    public int ceilingZ() {
        return ceilingZ;
    }

    /** Where it looks. */
    public int angle() {
        return angle;
    }

    public void setAngle(int angle) {
        this.angle = angle;
    }

    /** Half its width: for the walls a thing is a square that does not turn. */
    public int radius() {
        return Info.of(kind).radius();
    }

    public int height() {
        return Info.of(kind).height();
    }

    public boolean has(ObjectFlag flag) {
        return flags.contains(flag);
    }

    public void add(ObjectFlag flag) {
        flags.add(flag);
    }

    public Sector sector() {
        return sector;
    }

    public StateId stateId() {
        return stateId;
    }

    public int tics() {
        return tics;
    }

    /** The 4 letters of the sprite that is seen now. */
    public String sprite() {
        return state().sprite();
    }

    /** 0 for A. */
    public int frame() {
        return state().frame();
    }

    /** Seen with all the light, like a lamp. */
    public boolean bright() {
        return state().bright();
    }
}
