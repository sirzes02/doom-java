// Ported from linuxdoom-1.10/doomdef.h (VERSION) and d_main.c (the startup banner)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.app;

/** The version of the game the port is based on. */
public final class Version {

    /** linuxdoom-1.10/doomdef.h: {@code enum { VERSION = 110 };} */
    public static final int VERSION = 110;

    private Version() {}

    /** "1.10", as D_DoomMain prints it in the startup banner. */
    public static String versionText() {
        return VERSION / 100 + "." + VERSION % 100;
    }
}
