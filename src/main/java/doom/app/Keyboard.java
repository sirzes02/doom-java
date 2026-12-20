// Ported from linuxdoom-1.10/g_game.c (gamekeydown)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.app;

/** Remembers which keys are being held down (gamekeydown). */
public final class Keyboard {

    private final boolean[] down = new boolean[Keys.COUNT];

    public void handle(Event event) {
        if (event.key() < 0 || event.key() >= Keys.COUNT) {
            return;
        }

        switch (event.type()) {
            case KEY_DOWN -> down[event.key()] = true;
            case KEY_UP -> down[event.key()] = false;
            case QUIT -> {}
        }
    }

    public boolean isDown(int key) {
        return down[key];
    }
}
