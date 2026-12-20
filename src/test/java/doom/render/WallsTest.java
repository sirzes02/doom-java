package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import doom.math.Angle;
import doom.math.Fixed;
import doom.play.Level;
import doom.play.MapLoader;
import doom.testsupport.TwoRooms;
import doom.video.Screen;
import doom.wad.WadFile;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class WallsTest {

    private static Level twoRooms() {
        return MapLoader.load(new WadFile(TwoRooms.wad()), "E1M1");
    }

    /** What is seen from (x, 32) with the eyes at 40, looking at an angle. */
    private static Screen look(int x, int angle) {
        View view = new View();
        view.setCamera(new Camera(Fixed.fromInt(x), Fixed.fromInt(32), Fixed.fromInt(40), angle));
        Screen screen = new Screen();
        new Walls(view, screen).draw(twoRooms());
        return screen;
    }

    @Test
    void drawsAWallAsTallAsItsDistanceSays() {
        // From the middle of the first room, the west wall is at 32 units and 64 wide, so it fills the 90 degrees of
        // the view. A unit takes 160 / 32 = 5 pixels: the ceiling, 88 above the eyes, and the floor, 40 below them,
        // are out of the screen
        Screen west = look(32, Angle.ANG180);
        assertEquals(88, west.pixel(160, 0)); // light 160, and one step lighter for going from south to north
        assertEquals(88, west.pixel(160, 199));
        assertEquals(88, west.pixel(5, 100));
        assertEquals(88, west.pixel(315, 100));
    }

    @Test
    void looksThroughALineWithTwoSides() {
        // To the east there is the step and, at 96 units, the wall of the second room. A unit takes 160 / 96 = 1.67
        // pixels: its ceiling is 32 above the eyes, 53 pixels, and its floor 32 below them
        Screen east = look(32, 0);
        assertEquals(5, east.pixel(160, 45));
        assertEquals(80, east.pixel(160, 49));
        assertEquals(80, east.pixel(160, 151));
        assertEquals(76, east.pixel(160, 155));
    }

    @Test
    void doesNotDrawWallsFromBehind() {
        // Outside, to the west of the first room: its wall is in front, but only the one at the end faces the camera
        Screen screen = look(-64, 0);
        assertEquals(80, screen.pixel(160, 100));
    }
}
