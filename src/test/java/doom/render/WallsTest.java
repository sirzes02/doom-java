package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import doom.math.Angle;
import doom.math.Fixed;
import doom.play.MapLoader;
import doom.testsupport.TwoRooms;
import doom.video.Screen;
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
        new Walls(view, screen).draw(MapLoader.load(new WadFile(rooms.build()), "E1M1"));
        return screen;
    }

    @Test
    void drawsAWallAsTallAsItsDistanceSays() {
        // From the middle of the first room, the west wall is at 32 units and 64 wide, so it fills the 90 degrees of
        // the view. A unit takes 160 / 32 = 5 pixels: the ceiling, 88 above the eyes, and the floor, 40 below them,
        // are out of the screen
        Screen west = look(new TwoRooms(), 32, Angle.ANG180);
        assertEquals(88, west.pixel(160, 0)); // light 160, and one step lighter for going from south to north
        assertEquals(88, west.pixel(160, 199));
        assertEquals(88, west.pixel(5, 100));
        assertEquals(88, west.pixel(315, 100));
    }

    @Test
    void looksThroughALineWithTwoSides() {
        // To the east there is the step and, at 96 units, the wall of the second room. A unit takes 160 / 96 = 1.67
        // pixels: its ceiling is 32 above the eyes, 53 pixels, and its floor 32 below them
        Screen east = look(new TwoRooms(), 32, 0);
        assertEquals(195, east.pixel(160, 45)); // the sky
        assertEquals(80, east.pixel(160, 49));
        assertEquals(80, east.pixel(160, 151));
        assertEquals(64, east.pixel(160, 155)); // its floor, with light 255
    }

    @Test
    void doesNotDrawWallsFromBehind() {
        // Outside, to the west of the first room: its wall is in front, but only the one at the end faces the camera
        Screen screen = look(new TwoRooms(), -64, 0);
        assertEquals(80, screen.pixel(160, 100));
    }

    @Test
    void drawsTheStepAndTheUpperWallBetweenTwoSectors() {
        // The line between the rooms is at 60 units: 160 / 60 = 2.67 pixels each. The floor behind it is 32 under the
        // eyes, 85 pixels, and the ceiling 32 over them
        Screen east = look(new TwoRooms().stepUpper("BRICK1"), 4, 0);
        assertEquals(88, east.pixel(160, 14)); // the upper wall ends here
        assertEquals(195, east.pixel(160, 15));
        assertEquals(80, east.pixel(160, 100));
        assertEquals(64, east.pixel(160, 185));
        assertEquals(88, east.pixel(160, 186)); // and here starts the step
    }

    @Test
    void letsTheSkyGoOnOverALowerOne() {
        Screen east = look(new TwoRooms().stepUpper("BRICK1").firstCeiling("F_SKY1"), 4, 0);
        assertEquals(195, east.pixel(160, 5));
    }

    @Test
    void drawsAClosedDoorLikeAWall() {
        // The second room's ceiling comes down to the first room's floor
        Screen east = look(new TwoRooms().stepUpper("BIGDOOR2").secondCeiling(0), 32, 0);
        assertEquals(88, east.pixel(160, 0)); // the light of the first room
        assertEquals(88, east.pixel(160, 199));
    }
}
