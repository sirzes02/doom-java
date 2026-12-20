package doom.app;

import java.util.List;

/**
 * An imp that walks with the arrow keys. Not in the original: it lets us try the clock and the keyboard before there is
 * a game.
 */
public final class ImpWalk {

    /** Pixels per tic. */
    private static final int SPEED = 2;

    /** The imp seen from the front, in the four steps of its walk. Each one lasts 6 tics, as in the game (info.c). */
    private static final List<String> SPRITES = List.of("TROOA1", "TROOB1", "TROOC1", "TROOD1");

    private static final int TICS_PER_SPRITE = 6;

    private int x = 160;
    private int y = 120;
    private int walkedTics;

    /** Moves one tic. */
    public void update(Keyboard keyboard) {
        int right = direction(keyboard, Keys.RIGHT_ARROW, Keys.LEFT_ARROW);
        int down = direction(keyboard, Keys.DOWN_ARROW, Keys.UP_ARROW);

        if (right == 0 && down == 0) {
            walkedTics = 0;
            return;
        }

        // The limits keep the whole imp on the screen: a patch that does not fit is not drawn
        x = Math.clamp(x + right * SPEED, 40, 280);
        y = Math.clamp(y + down * SPEED, 70, 190);
        walkedTics++;
    }

    /** 1, -1 or 0 when both or none are held. */
    private static int direction(Keyboard keyboard, int positive, int negative) {
        return (keyboard.isDown(positive) ? 1 : 0) - (keyboard.isDown(negative) ? 1 : 0);
    }

    /** Where its feet are on the screen. */
    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    /** The lump with its picture. */
    public String sprite() {
        return SPRITES.get(walkedTics / TICS_PER_SPRITE % SPRITES.size());
    }
}
