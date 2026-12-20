// Ported from linuxdoom-1.10/d_event.h (event_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.app;

/**
 * Something the player did (event_t). The mouse will come with the game.
 *
 * @param type what happened
 * @param key one of {@link Keys}, or 0 for QUIT
 */
public record Event(Type type, int key) {

    /** evtype_t, without the mouse and the joystick for now. */
    public enum Type {
        KEY_DOWN,
        KEY_UP,
        /** The window was closed. Not in the original, which was only quit from its menu. */
        QUIT
    }

    public static Event keyDown(int key) {
        return new Event(Type.KEY_DOWN, key);
    }

    public static Event keyUp(int key) {
        return new Event(Type.KEY_UP, key);
    }

    public static Event quit() {
        return new Event(Type.QUIT, 0);
    }

    public boolean isKeyDown(int key) {
        return type == Type.KEY_DOWN && this.key == key;
    }
}
