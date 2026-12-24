package doom.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.math.Angle;
import doom.math.Fixed;
import doom.math.Random;
import doom.testsupport.TwoRooms;
import doom.wad.WadFile;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("play")
class MapObjectTest {

    private static final Sector SECTOR = new Sector(0, Fixed.fromInt(128), "FLOOR", "CEILING", 255, 0, 0);

    private static Level load(TwoRooms rooms) {
        return MapLoader.load(new WadFile(rooms.build()), "E1M1");
    }

    private static MapObject object(ObjectKind kind) {
        return new MapObject(kind, 0, 0, 0, 0, SECTOR);
    }

    private static void update(List<MapObject> objects, int tics) {
        for (int i = 0; i < tics; i++) {
            objects.removeIf(object -> !object.update());
        }
    }

    @Test
    void putsTheThingsOnTheFloor() {
        Level level = load(new TwoRooms()
                .thing(32, 32, 0, 2, 7) // the second player, who is not playing
                .thing(96, 32, 100, 2028, 7) // a lamp in the second room
                .thing(32, 32, 0, 15, 2) // a dead player, only in the medium skill
                .thing(32, 32, 0, 2035, 5) // a barrel, but not in the medium skill
                .thing(32, 32, 0, 2035, 7 | 16) // only with several players
                .thing(32, 32, 0, 11, 7)); // a place of a deathmatch

        List<MapObject> objects = MapObject.spawnAll(level, new Random());
        assertEquals(3, objects.size());
        assertEquals(ObjectKind.PLAYER, objects.get(0).kind()); // TwoRooms always has the first player

        MapObject lamp = objects.get(1);
        assertEquals(ObjectKind.MISC31, lamp.kind());
        assertEquals(Fixed.fromInt(96), lamp.x());
        assertEquals(Fixed.fromInt(32), lamp.y());
        assertEquals(Fixed.fromInt(8), lamp.z()); // the floor of the second room
        assertEquals(Angle.ANG90, lamp.angle()); // 100 degrees are 90
        assertEquals("COLU", lamp.sprite());
        assertEquals(0, lamp.frame());
        assertTrue(lamp.bright());
        assertSame(level.sectors().get(1), lamp.sector());

        assertEquals(13, objects.get(2).frame()); // N
        assertFalse(objects.get(2).bright());
    }

    @Test
    void hangsSomeThingsFromTheCeiling() {
        // A body of 68, in the first room, of 128
        Level level = load(new TwoRooms().thing(32, 32, 0, 49, 7));
        MapObject body = MapObject.spawnAll(level, new Random()).get(1);
        assertEquals(Fixed.fromInt(128 - 68), body.z());
    }

    @Test
    void rejectsAnUnknownThing() {
        Level level = load(new TwoRooms().thing(32, 32, 0, 9999, 7));
        assertThrows(IllegalArgumentException.class, () -> MapObject.spawnAll(level, new Random()));
    }

    @Test
    void startsEachAnimationAtAnotherMoment() {
        Level level = load(new TwoRooms().thing(32, 32, 0, 3001, 7).thing(32, 32, 0, 3001, 7));
        Random random = new Random();
        List<MapObject> objects = MapObject.spawnAll(level, random);

        // The random table starts with 8, 109, 220, 222, 241 and 149. The player takes one, and each imp another and
        // then one more for its 10 tics
        assertEquals(State.FOREVER, objects.get(0).tics());
        assertEquals(1 + 220 % 10, objects.get(1).tics());
        assertEquals(1 + 241 % 10, objects.get(2).tics());
        assertEquals(149, random.next());
    }

    @Test
    void goesThroughTheStates() {
        MapObject imp = object(ObjectKind.TROOP);
        List<MapObject> objects = new ArrayList<>(List.of(imp));

        update(objects, 9);
        assertEquals(StateId.TROO_STND, imp.stateId());
        update(objects, 1);
        assertEquals(StateId.TROO_STND2, imp.stateId());
        assertEquals(1, imp.frame());
        assertEquals(10, imp.tics());
        update(objects, 10);
        assertEquals(StateId.TROO_STND, imp.stateId()); // and around again
    }

    @Test
    void takesAwayTheThingsThatEnd() {
        // The smoke of a shot has 4 states of 4 tics. A lamp never changes
        MapObject lamp = object(ObjectKind.MISC31);
        List<MapObject> objects = new ArrayList<>(List.of(object(ObjectKind.PUFF), lamp));

        update(objects, 15);
        assertEquals(2, objects.size());
        update(objects, 1);
        assertEquals(List.of(lamp), objects);
        assertEquals(State.FOREVER, lamp.tics());
    }

    @Test
    void goesOnWhileTheStatesLastNothing() {
        MapObject object = object(ObjectKind.TROOP);
        assertTrue(object.setState(StateId.POSS_STND));
        assertEquals("POSS", object.sprite());
        // It lasts 0 tics and has nothing after it
        assertFalse(object.setState(StateId.LIGHTDONE));
        assertEquals(StateId.NULL, object.stateId());
    }

    @Test
    void tellsItsSectorAndItsBlock() {
        Level level = load(new TwoRooms());
        int middle = Fixed.fromInt(32);
        Sector room = level.sectors().get(0);
        MapObject imp = new MapObject(ObjectKind.TROOP, middle, middle, 0, 0, room);
        MapObject smoke = new MapObject(ObjectKind.PUFF, middle, middle, 0, 0, room);
        MapObject teleport = new MapObject(ObjectKind.TELEPORTMAN, middle, middle, 0, 0, room);

        imp.enterMap(level);
        smoke.enterMap(level);
        teleport.enterMap(level);
        assertEquals(List.of(smoke, imp), room.objects()); // the last one goes first, and a teleport is not seen
        assertEquals(List.of(imp), level.blockMap().objectsAt(0, 0)); // nothing hits the other two
        assertEquals(List.of(), level.blockMap().objectsAt(1, 0));
        assertEquals(List.of(), level.blockMap().objectsAt(-1, 0));

        imp.leaveMap(level);
        assertEquals(List.of(smoke), room.objects());
        assertEquals(List.of(), level.blockMap().objectsAt(0, 0));
    }
}
