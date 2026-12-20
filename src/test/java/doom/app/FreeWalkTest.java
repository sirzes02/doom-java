package doom.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import doom.math.Angle;
import doom.math.Fixed;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("app")
class FreeWalkTest {

    @Test
    void walksWhereItLooks() {
        FreeWalk walk = new FreeWalk(Fixed.fromInt(100), 0, Angle.ANG90);
        Keyboard keyboard = new Keyboard();
        keyboard.handle(Event.keyDown(Keys.UP_ARROW));
        for (int tic = 0; tic < 10; tic++) {
            walk.update(keyboard);
        }
        assertEquals(79, Fixed.toInt(walk.y())); // the table's largest sine is a bit less than 1
        assertEquals(99, Fixed.toInt(walk.x()));

        keyboard.handle(Event.keyUp(Keys.UP_ARROW));
        keyboard.handle(Event.keyDown(Keys.DOWN_ARROW));
        walk.update(keyboard);
        assertEquals(71, Fixed.toInt(walk.y()));
    }

    @Test
    void turnsToBothSides() {
        FreeWalk walk = new FreeWalk(0, 0, 0);
        Keyboard keyboard = new Keyboard();
        keyboard.handle(Event.keyDown(Keys.LEFT_ARROW));
        walk.update(keyboard);
        assertEquals(640 << 16, walk.angle());

        keyboard.handle(Event.keyDown(Keys.RIGHT_ARROW)); // both: nothing
        walk.update(keyboard);
        assertEquals(640 << 16, walk.angle());
    }
}
