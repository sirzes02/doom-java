package doom.app;

import doom.math.Fixed;
import doom.math.Tables;

/**
 * Walks through the map with the arrow keys, and through its walls too. Not in the original: it lets us look around
 * until there is a player.
 */
public final class FreeWalk {

    /** About what the player walks in a tic. */
    private static final int SPEED = Fixed.fromInt(8);

    /** What the player turns in a tic with the arrows: angleturn in g_game.c, which is added << 16. */
    private static final int TURN = 640 << 16;

    private int x;
    private int y;
    private int angle;

    /** Where it starts, in fixed point, and where it looks. */
    public FreeWalk(int x, int y, int angle) {
        this.x = x;
        this.y = y;
        this.angle = angle;
    }

    /** Moves one tic. */
    public void update(Keyboard keyboard) {
        if (keyboard.isDown(Keys.LEFT_ARROW)) {
            angle += TURN;
        }

        if (keyboard.isDown(Keys.RIGHT_ARROW)) {
            angle -= TURN;
        }

        int stepX = Fixed.mul(SPEED, Tables.cosine(angle));
        int stepY = Fixed.mul(SPEED, Tables.sine(angle));

        if (keyboard.isDown(Keys.UP_ARROW)) {
            x += stepX;
            y += stepY;
        }

        if (keyboard.isDown(Keys.DOWN_ARROW)) {
            x -= stepX;
            y -= stepY;
        }
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public int angle() {
        return angle;
    }
}
