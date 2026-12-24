package doom.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import doom.math.Angle;
import doom.math.Fixed;
import doom.play.MapLoader;
import doom.play.MapObject;
import doom.play.World;
import doom.testsupport.TwoRooms;
import doom.wad.WadFile;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** The player starts at (32, 16) in the first of two rooms of 64x64, looking to the north. */
@Tag("app")
class FreeWalkTest {

    private final World world = new World(MapLoader.load(new WadFile(TwoRooms.wad()), "E1M1"));
    private final MapObject player = world.player();

    private void walk(int tics, int... keys) {
        Keyboard keyboard = new Keyboard();

        for (int key : keys) {
            keyboard.handle(Event.keyDown(key));
        }

        for (int i = 0; i < tics; i++) {
            FreeWalk.update(world, keyboard);
        }
    }

    @Test
    void walksWhereItLooks() {
        walk(4, Keys.UP_ARROW);
        assertEquals(47, Fixed.toInt(player.y())); // the table's largest sine is a bit less than 1
        walk(1, Keys.DOWN_ARROW);
        assertEquals(39, Fixed.toInt(player.y()));
        walk(1, Keys.UP_ARROW, Keys.DOWN_ARROW); // both: nothing
        assertEquals(39, Fixed.toInt(player.y()));
    }

    @Test
    void turnsToBothSides() {
        player.setAngle(0);
        walk(1, Keys.LEFT_ARROW);
        assertEquals(640 << 16, player.angle());
        walk(1, Keys.LEFT_ARROW, Keys.RIGHT_ARROW); // both: nothing
        assertEquals(640 << 16, player.angle());
    }

    @Test
    void slidesAlongAWall() {
        player.setAngle(Angle.ANG90 + Angle.ANG45); // to the north west
        walk(6, Keys.UP_ARROW);
        assertEquals(20, Fixed.toInt(player.x())); // the wall stops it at 16
        assertEquals(49, Fixed.toInt(player.y()));
    }

    @Test
    void goesUpTheSteps() {
        player.setAngle(0);
        walk(8, Keys.UP_ARROW);
        assertEquals(Fixed.fromInt(8), player.z());
    }
}
