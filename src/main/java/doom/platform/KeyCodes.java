// Ported from linuxdoom-1.10/i_video.c (xlatekey)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.platform;

import doom.app.Keys;
import java.awt.event.KeyEvent;
import java.util.OptionalInt;

/** Turns Java's key codes into the game's numbers (xlatekey). */
final class KeyCodes {

    private KeyCodes() {}

    /** Empty for a key the game does not use. */
    static OptionalInt toKey(int keyCode) {
        if (keyCode >= KeyEvent.VK_F1 && keyCode <= KeyEvent.VK_F10) {
            return OptionalInt.of(Keys.F1 + keyCode - KeyEvent.VK_F1);
        }

        // Java's codes for digits and letters are their ASCII characters, with letters in upper case
        if (keyCode >= KeyEvent.VK_0 && keyCode <= KeyEvent.VK_9) {
            return OptionalInt.of(keyCode);
        }

        if (keyCode >= KeyEvent.VK_A && keyCode <= KeyEvent.VK_Z) {
            return OptionalInt.of(keyCode - 'A' + 'a');
        }

        return switch (keyCode) {
            case KeyEvent.VK_LEFT -> OptionalInt.of(Keys.LEFT_ARROW);
            case KeyEvent.VK_RIGHT -> OptionalInt.of(Keys.RIGHT_ARROW);
            case KeyEvent.VK_DOWN -> OptionalInt.of(Keys.DOWN_ARROW);
            case KeyEvent.VK_UP -> OptionalInt.of(Keys.UP_ARROW);
            case KeyEvent.VK_ESCAPE -> OptionalInt.of(Keys.ESCAPE);
            case KeyEvent.VK_ENTER -> OptionalInt.of(Keys.ENTER);
            case KeyEvent.VK_TAB -> OptionalInt.of(Keys.TAB);
            case KeyEvent.VK_F11 -> OptionalInt.of(Keys.F11);
            case KeyEvent.VK_F12 -> OptionalInt.of(Keys.F12);
            case KeyEvent.VK_BACK_SPACE, KeyEvent.VK_DELETE -> OptionalInt.of(Keys.BACKSPACE);
            case KeyEvent.VK_PAUSE -> OptionalInt.of(Keys.PAUSE);
            case KeyEvent.VK_SUBTRACT -> OptionalInt.of('-'); // the keypad's
            // Doom does not tell the left one from the right one
            case KeyEvent.VK_SHIFT -> OptionalInt.of(Keys.RIGHT_SHIFT);
            case KeyEvent.VK_CONTROL -> OptionalInt.of(Keys.RIGHT_CTRL);
            case KeyEvent.VK_ALT, KeyEvent.VK_META -> OptionalInt.of(Keys.RIGHT_ALT); // Meta is Command on a Mac
            // These codes are ASCII too
            case KeyEvent.VK_SPACE,
                    KeyEvent.VK_COMMA,
                    KeyEvent.VK_MINUS,
                    KeyEvent.VK_PERIOD,
                    KeyEvent.VK_SLASH,
                    KeyEvent.VK_SEMICOLON,
                    KeyEvent.VK_EQUALS,
                    KeyEvent.VK_OPEN_BRACKET,
                    KeyEvent.VK_BACK_SLASH,
                    KeyEvent.VK_CLOSE_BRACKET -> OptionalInt.of(keyCode);
            default -> OptionalInt.empty();
        };
    }
}
