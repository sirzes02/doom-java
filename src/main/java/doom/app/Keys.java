// Ported from linuxdoom-1.10/doomdef.h (KEY_)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.app;

/**
 * The game's numbers for the keys. Letters, digits and signs are their ASCII character, in lower case; the others are
 * 0x80 plus their PC keyboard scancode. The game saves them in its settings file, so they cannot change.
 */
public class Keys {

    public static final int TAB = 9;
    public static final int ENTER = 13;
    public static final int ESCAPE = 27;
    public static final int BACKSPACE = 127;
    public static final int RIGHT_CTRL = 0x80 + 0x1d;
    public static final int LEFT_ARROW = 0xac;
    public static final int UP_ARROW = 0xad;
    public static final int RIGHT_ARROW = 0xae;
    public static final int DOWN_ARROW = 0xaf;
    public static final int RIGHT_SHIFT = 0x80 + 0x36;
    public static final int RIGHT_ALT = 0x80 + 0x38;

    /** F2 to F10 follow it. */
    public static final int F1 = 0x80 + 0x3b;

    public static final int F11 = 0x80 + 0x57;
    public static final int F12 = 0x80 + 0x58;
    public static final int PAUSE = 0xff;

    /** NUMKEYS: a key is a number from 0 to 255. */
    public static final int COUNT = 256;

    private Keys() {}
}
