package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import doom.math.Angle;
import doom.math.Fixed;
import doom.play.Level;
import doom.play.MapLoader;
import doom.play.World;
import doom.testsupport.TwoRooms;
import doom.video.Screen;
import doom.wad.MapLineDef;
import doom.wad.WadFile;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class WallsTest {

    /** What is seen from (x, 32) with the eyes at 40, looking at an angle. */
    private static Screen look(TwoRooms rooms, int x, int angle) {
        View view = new View();
        view.setCamera(new Camera(Fixed.fromInt(x), Fixed.fromInt(32), Fixed.fromInt(40), angle));
        Screen screen = new Screen();
        new Walls(view, TwoRooms.graphics(), screen).draw(MapLoader.load(new WadFile(rooms.build()), "E1M1"));
        return screen;
    }

    /** What is seen from (x, 32) with the eyes at a height, looking at an angle, with the things of the map. */
    private static Screen look(TwoRooms rooms, int x, int eyes, int angle) {
        View view = new View();
        view.setCamera(new Camera(Fixed.fromInt(x), Fixed.fromInt(32), Fixed.fromInt(eyes), angle));
        Screen screen = new Screen();
        Level level = MapLoader.load(new WadFile(rooms.build()), "E1M1");
        World world = new World(level); // it puts the things in the level
        new Walls(view, TwoRooms.graphics(), screen).draw(world.level());
        return screen;
    }

    /** A grating in the step, standing on the higher floor: from the eyes, at 40, down to 8. */
    private static TwoRooms standingGrating() {
        return new TwoRooms().stepMiddle("GRATING").stepFlags(MapLineDef.LOWER_UNPEGGED);
    }

    @Test
    void drawsAWallAsTallAsItsDistanceSays() {
        // From the middle of the first room, the west wall is at 32 units and 64 wide, so it fills the 90 degrees of
        // the view. A unit takes 160 / 32 = 5 pixels: the ceiling, 88 above the eyes, and the floor, 40 below them,
        // are out of the screen
        Screen west = look(new TwoRooms(), 32, Angle.ANG180);
        assertEquals(10, west.pixel(160, 0));
        assertEquals(10, west.pixel(160, 199));
        assertEquals(10, west.pixel(5, 100));
        assertEquals(10, west.pixel(315, 100));
    }

    @Test
    void looksThroughALineWithTwoSides() {
        // To the east there is the step and, at 96 units, the wall of the second room. A unit takes 160 / 96 = 1.67
        // pixels: its ceiling is 32 above the eyes, 53 pixels, and its floor 32 below them
        Screen east = look(new TwoRooms(), 32, 0);
        assertEquals(50, east.pixel(160, 45)); // the sky
        assertEquals(30, east.pixel(160, 49));
        assertEquals(30, east.pixel(160, 151));
        assertEquals(80, east.pixel(160, 155)); // its floor, with light 255
    }

    @Test
    void doesNotDrawWallsFromBehind() {
        // Outside, to the west of the first room: its wall is in front, but only the one at the end faces the camera
        Screen screen = look(new TwoRooms(), -64, 0);
        assertEquals(30, screen.pixel(160, 100));
    }

    @Test
    void drawsTheStepAndTheUpperWallBetweenTwoSectors() {
        // The line between the rooms is at 60 units: 160 / 60 = 2.67 pixels each. The floor behind it is 32 under the
        // eyes, 85 pixels, and the ceiling 32 over them
        Screen east = look(new TwoRooms().stepUpper("DOOR"), 4, 0);
        assertEquals(40, east.pixel(160, 14)); // the upper wall ends here
        assertEquals(50, east.pixel(160, 15));
        assertEquals(30, east.pixel(160, 100));
        assertEquals(80, east.pixel(160, 185));
        assertEquals(20, east.pixel(160, 186)); // and here starts the step
    }

    @Test
    void letsTheSkyGoOnOverALowerOne() {
        Screen east = look(new TwoRooms().stepUpper("DOOR").firstCeiling("F_SKY1"), 4, 0);
        assertEquals(50, east.pixel(160, 5));
    }

    @Test
    void drawsAClosedDoorLikeAWall() {
        // The second room's ceiling comes down to the first room's floor
        Screen east = look(new TwoRooms().stepUpper("DOOR").secondCeiling(0), 32, 0);
        assertEquals(40, east.pixel(160, 0));
        assertEquals(40, east.pixel(160, 199));
    }

    @Test
    void putsTheColumnsOfTheTextureAlongTheWall() {
        // The wall goes from south to north, so looking west it goes from left to right: 5 pixels each column
        Screen west = look(new TwoRooms().wall("COLUMNS"), 32, Angle.ANG180);
        assertEquals(32, west.pixel(162, 100));
        assertEquals(42, west.pixel(212, 100));
        assertEquals(22, west.pixel(112, 100));

        Screen moved = look(new TwoRooms().wall("COLUMNS").wallOffsets(5, 0), 32, Angle.ANG180);
        assertEquals(37, moved.pixel(162, 100));
    }

    @Test
    void putsTheFirstRowOfATextureWhereTheLineSays() {
        // The ceiling is 60 over the eyes
        TwoRooms rooms = new TwoRooms().wall("ROWS").firstCeilingHeight(100);
        assertEquals(60, look(rooms, 32, Angle.ANG180).pixel(160, 102));
        assertEquals(68, look(rooms.wallOffsets(0, 8), 32, Angle.ANG180).pixel(160, 102));

        // From the floor, 40 under the eyes, the texture of 72 gets 32 over them
        TwoRooms fromFloor = new TwoRooms().wall("ROWS").firstCeilingHeight(100).wallFlags(MapLineDef.LOWER_UNPEGGED);
        assertEquals(32, look(fromFloor, 32, Angle.ANG180).pixel(160, 102));
    }

    @Test
    void movesTheTextureOfADoorWithIt() {
        // The door, 32 units away, ends 10 under the eyes. Its last row is there, and at the eyes the one 10 before
        TwoRooms door = new TwoRooms().stepUpper("ROWS").secondCeiling(30);
        assertEquals(62, look(door, 32, 0).pixel(160, 102));
        assertEquals(88, look(door.stepFlags(MapLineDef.UPPER_UNPEGGED), 32, 0).pixel(160, 102));
    }

    @Test
    void canStartTheTextureOfAStepAtTheCeiling() {
        // The floor behind is 10 over the eyes
        TwoRooms step = new TwoRooms().stepLower("ROWS").secondFloor(50);
        assertEquals(10, look(step, 32, 0).pixel(160, 102));
        assertEquals(88, look(step.stepFlags(MapLineDef.LOWER_UNPEGGED), 32, 0).pixel(160, 102));
    }

    @Test
    void wallsAreDarkerWithLessLightAndFartherAway() {
        // Light 6, and 1 more for going from south to north: it starts at map 32. At 32 units, the lightest: 23 less
        TwoRooms rooms = new TwoRooms().wall("LIGHT").farWall("LIGHT").firstLight(96);
        assertEquals(9, look(rooms, 32, Angle.ANG180).pixel(160, 100));
        assertEquals(13, look(rooms.firstLight(80), 32, Angle.ANG180).pixel(160, 100));

        // The wall of the other room, light 8 and 1 more, from map 24: at 96 units 13 lighter, at 124 units 10
        rooms.secondLight(128);
        assertEquals(11, look(rooms, 32, 0).pixel(160, 100));
        assertEquals(14, look(rooms, 4, 0).pixel(160, 100));
    }

    @Test
    void drawsAGratingOverWhatIsBehindIt() {
        // At 32 units, 5 pixels each. It hangs from the lower ceiling, 32 over the eyes: its last row is at the eyes
        TwoRooms rooms = new TwoRooms().stepMiddle("GRATING");
        Screen hanging = look(rooms, 32, 0);
        assertEquals(30, hanging.pixel(160, 50)); // the hole, with the wall at the end behind it
        assertEquals(91, hanging.pixel(160, 70));
        assertEquals(91, hanging.pixel(160, 99));
        assertEquals(30, hanging.pixel(160, 102)); // it is not repeated

        // Standing on the higher floor, 32 under the eyes: its first row is at the eyes
        Screen standing = look(rooms.stepFlags(MapLineDef.LOWER_UNPEGGED), 32, 0);
        assertEquals(30, standing.pixel(160, 98));
        assertEquals(90, standing.pixel(160, 102));
        assertEquals(30, standing.pixel(160, 145));
    }

    @Test
    void drawsNoGratingInAClosedDoor() {
        Screen east =
                look(new TwoRooms().stepUpper("DOOR").stepMiddle("GRATING").secondCeiling(0), 32, 0);
        assertEquals(40, east.pixel(160, 102));
    }

    @Test
    void hidesTheFeetOfAThingBehindAStep() {
        // From the second room, looking west with the eyes 4 over its floor. The barrel stands on the lower floor of
        // the first room, 92 away: from row 66 it would go down to row 120, but the edge of the step is at row 110
        TwoRooms rooms = new TwoRooms().thing(32, 32, 0, 2035, 7);
        Screen west = look(rooms, 124, 12, Angle.ANG180);
        assertEquals(10, west.pixel(160, 65));
        assertEquals(100, west.pixel(160, 66));
        assertEquals(100, west.pixel(160, 110));
        assertEquals(80, west.pixel(160, 111)); // the floor of the second room
        assertEquals(80, west.pixel(160, 120));
    }

    @Test
    void drawsAGratingOverAThingBehindItAndUnderOneInFront() {
        // The grating has color 90 from row 100 to 121, a hole, and color 91 from row 164
        Screen behind = look(standingGrating().thing(96, 32, 0, 2035, 7), 4, 40, 0);
        assertEquals(90, behind.pixel(160, 110));
        assertEquals(100, behind.pixel(160, 130)); // seen through the hole
        assertEquals(91, behind.pixel(160, 170));

        Screen inFront = look(standingGrating().thing(48, 32, 0, 2035, 7), 4, 40, 0);
        assertEquals(90, inFront.pixel(160, 110)); // over its head
        assertEquals(100, inFront.pixel(160, 170));
    }
}
