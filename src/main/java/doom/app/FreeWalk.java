package doom.app;

import doom.math.Fixed;
import doom.math.Tables;
import doom.play.Level;
import doom.play.MapObject;
import doom.play.Movement;
import doom.play.World;

/**
 * Moves the player with the arrow keys. Not in the original: it lets us walk until the player has its own movement,
 * with its speed and its weight. The walls already stop it.
 */
public final class FreeWalk {

    /** About what the player walks in a tic. */
    private static final int SPEED = Fixed.fromInt(8);

    /** What the player turns in a tic with the arrows: angleturn in g_game.c, which is added << 16. */
    private static final int TURN = 640 << 16;

    private FreeWalk() {}

    /** Moves the player one tic. */
    public static void update(World world, Keyboard keyboard) {
        MapObject player = world.player();

        if (keyboard.isDown(Keys.LEFT_ARROW)) {
            player.setAngle(player.angle() + TURN);
        }

        if (keyboard.isDown(Keys.RIGHT_ARROW)) {
            player.setAngle(player.angle() - TURN);
        }

        boolean forward = keyboard.isDown(Keys.UP_ARROW);

        if (forward != keyboard.isDown(Keys.DOWN_ARROW)) {
            walk(world.level(), player, forward ? SPEED : -SPEED);
        }
    }

    private static void walk(Level level, MapObject player, int speed) {
        int x = player.x() + Fixed.mul(speed, Tables.cosine(player.angle()));
        int y = player.y() + Fixed.mul(speed, Tables.sine(player.angle()));

        // If it cannot go there, only to the north or the south, and if not, only to the east or the west. So it
        // slides along the walls that go in those directions. The original does it when nothing better works
        // (P_SlideMove)
        if (Movement.tryMove(level, player, x, y)
                || Movement.tryMove(level, player, player.x(), y)
                || Movement.tryMove(level, player, x, player.y())) {
            player.setZ(player.floorZ()); // without weight, it goes down the steps at once
        }
    }
}
