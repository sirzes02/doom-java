package doom.app;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("app")
class KeyboardTest {

    @Test
    void remembersWhichKeysAreHeldDown() {
        Keyboard keyboard = new Keyboard();
        keyboard.handle(Event.keyDown(Keys.UP_ARROW));
        keyboard.handle(Event.keyDown('a'));
        keyboard.handle(Event.keyUp('a'));

        assertTrue(keyboard.isDown(Keys.UP_ARROW));
        assertFalse(keyboard.isDown('a'));
        assertFalse(keyboard.isDown(Keys.DOWN_ARROW));
    }

    @Test
    void ignoresKeysOutOfRangeAndQuit() {
        Keyboard keyboard = new Keyboard();
        keyboard.handle(Event.keyDown(300));
        keyboard.handle(Event.keyDown(-1));
        keyboard.handle(Event.quit());
        assertFalse(keyboard.isDown(0));
    }

    @Test
    void anEventKnowsWhichKeyWentDown() {
        assertTrue(Event.keyDown(Keys.ENTER).isKeyDown(Keys.ENTER));
        assertFalse(Event.keyUp(Keys.ENTER).isKeyDown(Keys.ENTER));
        assertFalse(Event.keyDown(Keys.ESCAPE).isKeyDown(Keys.ENTER));
    }
}
