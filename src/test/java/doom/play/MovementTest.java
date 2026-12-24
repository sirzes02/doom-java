package doom.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.math.Fixed;
import doom.testsupport.TwoRooms;
import doom.wad.MapLineDef;
import doom.wad.WadFile;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Two rooms of 64x64. The step between them is at x = 64: the second floor is at 8 and its ceiling at 72. */
@Tag("play")
class MovementTest {

    private static Level load(TwoRooms rooms) {
        return MapLoader.load(new WadFile(rooms.build()), "E1M1");
    }

    /** A thing on the floor, in the middle of the room from north to south. */
    private static MapObject put(Level level, ObjectKind kind, int x) {
        int y = Fixed.fromInt(32);
        Sector sector = level.sectorAt(Fixed.fromInt(x), y);
        return new MapObject(kind, Fixed.fromInt(x), y, sector.floorHeight(), 0, sector);
    }

    private static boolean move(Level level, MapObject object, int x) {
        return Movement.tryMove(level, object, Fixed.fromInt(x), Fixed.fromInt(32));
    }

    /** If the player can put a foot on the step, from the first room. */
    private static boolean goesUp(TwoRooms rooms) {
        Level level = load(rooms);
        return move(level, put(level, ObjectKind.PLAYER, 32), 49);
    }

    @Test
    void aWallStopsThePlayerAtItsRadius() {
        Level level = load(new TwoRooms());
        MapObject player = put(level, ObjectKind.PLAYER, 32);
        assertTrue(move(level, player, 16));
        assertFalse(move(level, player, 15));
        assertEquals(Fixed.fromInt(16), player.x());

        player.add(ObjectFlag.NOCLIP);
        assertTrue(move(level, player, 15));
    }

    @Test
    void aFootOnAStepIsEnoughToBeOnIt() {
        Level level = load(new TwoRooms());
        MapObject player = put(level, ObjectKind.PLAYER, 32);
        assertTrue(move(level, player, 49));
        assertSame(level.sectors().get(0), player.sector());
        assertEquals(Fixed.fromInt(8), player.floorZ());
        assertEquals(Fixed.fromInt(72), player.ceilingZ());

        assertTrue(move(level, player, 96));
        assertSame(level.sectors().get(1), player.sector());
    }

    @Test
    void aStepCanBeUpTo24() {
        assertTrue(goesUp(new TwoRooms().secondCeiling(128).secondFloor(24)));
        assertFalse(goesUp(new TwoRooms().secondCeiling(128).secondFloor(25)));
    }

    @Test
    void thePlayerNeedsItsHeight() {
        // It measures 56, and the floor is at 8
        assertTrue(goesUp(new TwoRooms().secondCeiling(64)));
        assertFalse(goesUp(new TwoRooms().secondCeiling(63)));

        // It fits, but its head is too high
        Level level = load(new TwoRooms().secondCeiling(64));
        MapObject player = put(level, ObjectKind.PLAYER, 32);
        player.setZ(Fixed.fromInt(9));
        assertFalse(move(level, player, 49));
        player.add(ObjectFlag.TELEPORT);
        assertTrue(move(level, player, 49));
    }

    @Test
    void monstersDoNotJump() {
        Level level = load(new TwoRooms().secondCeiling(128).secondFloor(25));
        assertFalse(move(level, put(level, ObjectKind.TROOP, 96), 70));
        assertTrue(move(level, put(level, ObjectKind.PLAYER, 96), 70));
    }

    @Test
    void someLinesOnlyStopWhoWalks() {
        Level level = load(new TwoRooms().stepFlags(MapLineDef.BLOCKS_MONSTERS));
        assertTrue(move(level, put(level, ObjectKind.PLAYER, 32), 49));
        assertFalse(move(level, put(level, ObjectKind.TROOP, 32), 49));

        level = load(new TwoRooms().stepFlags(MapLineDef.BLOCKS));
        assertFalse(move(level, put(level, ObjectKind.PLAYER, 32), 49));
        assertTrue(move(level, put(level, ObjectKind.TROOPSHOT, 32), 60));
    }

    @Test
    void solidThingsStopTheOthers() {
        Level level = load(new TwoRooms());
        MapObject barrel = put(level, ObjectKind.BARREL, 100);
        barrel.enterMap(level);
        put(level, ObjectKind.CLIP, 60).enterMap(level); // it does not stop anyone
        MapObject player = put(level, ObjectKind.PLAYER, 32);

        // Their radiuses are 10 and 16
        assertTrue(move(level, player, 74));
        assertFalse(move(level, player, 75));
        barrel.setZ(Fixed.fromInt(1000)); // also over its head
        assertFalse(move(level, player, 75));

        // The barrel moves away, and where it was is free
        barrel.setZ(barrel.floorZ());
        assertTrue(move(level, barrel, 110));
        assertTrue(move(level, player, 84));
        assertFalse(move(level, player, 85));
    }

    @Test
    void aThingOfTheNextBlockAlsoStops() {
        Level level = load(new TwoRooms());
        put(level, ObjectKind.BARREL, 120).enterMap(level); // the second block starts at 120
        MapObject player = put(level, ObjectKind.PLAYER, 32);
        assertEquals(1, level.blockMap().objectsAt(1, 0).size());
        assertTrue(move(level, player, 94));
        assertFalse(move(level, player, 95));
    }
}
