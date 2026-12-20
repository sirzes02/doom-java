package doom.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("app")
class ImpWalkTest {

    private static Keyboard holding(int... keys) {
        Keyboard keyboard = new Keyboard();
        for (int key : keys) {
            keyboard.handle(Event.keyDown(key));
        }
        return keyboard;
    }

    @Test
    void walksWithTheArrows() {
        ImpWalk imp = new ImpWalk();
        imp.update(holding(Keys.RIGHT_ARROW, Keys.UP_ARROW));
        assertEquals(162, imp.x());
        assertEquals(118, imp.y());

        imp.update(holding(Keys.LEFT_ARROW, Keys.RIGHT_ARROW));
        assertEquals(162, imp.x());
    }

    @Test
    void staysOnTheScreen() {
        ImpWalk imp = new ImpWalk();
        Keyboard keyboard = holding(Keys.LEFT_ARROW, Keys.UP_ARROW);
        for (int tic = 0; tic < 200; tic++) {
            imp.update(keyboard);
        }
        assertEquals(40, imp.x());
        assertEquals(70, imp.y());
    }

    @Test
    void changesItsPictureEvery6TicsWhileItWalks() {
        ImpWalk imp = new ImpWalk();
        Keyboard keyboard = holding(Keys.RIGHT_ARROW);
        assertEquals("TROOA1", imp.sprite());

        for (int tic = 0; tic < 6; tic++) {
            imp.update(keyboard);
        }
        assertEquals("TROOB1", imp.sprite());

        for (int tic = 0; tic < 18; tic++) {
            imp.update(keyboard);
        }
        assertEquals("TROOA1", imp.sprite());

        imp.update(holding());
        assertEquals("TROOA1", imp.sprite());
    }
}
