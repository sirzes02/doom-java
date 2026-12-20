// Ported from linuxdoom-1.10/i_system.c (I_GetTime) and d_net.c (TryRunTics)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.app;

import java.time.Duration;

/** Doom's time goes in tics, 35 per second. Says how many tics the game has to run to keep up with the clock. */
public final class TicCounter {

    /** TICRATE: everything in the game moves once per tic. */
    public static final int TIC_RATE = 35;

    /**
     * BACKUPTICS, the original's limit. After a longer pause, such as dragging the window, the game goes on from where
     * it was instead of running all the tics it missed.
     */
    public static final int MAX_TICS = 12;

    private static final long NANOS_PER_SECOND = 1_000_000_000L;

    private long lastTic;

    /** The tics between the last call and {@code time}, which counts from the start of the game. */
    public int advanceTo(Duration time) {
        long tic = time.toNanos() * TIC_RATE / NANOS_PER_SECOND;
        long elapsed = tic - lastTic;
        lastTic = tic;

        return Math.clamp(elapsed, 0, MAX_TICS);
    }
}
