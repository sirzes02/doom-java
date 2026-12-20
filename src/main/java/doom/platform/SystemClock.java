// Ported from linuxdoom-1.10/i_system.c (I_GetTime)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.platform;

import java.time.Duration;
import java.util.concurrent.locks.LockSupport;

/** The computer's clock, from when this object was made (the original's basetime). */
public final class SystemClock {

    /** About a millisecond: a 35th of a second is 28. */
    private static final long PAUSE_NANOS = 1_000_000L;

    private final long start = System.nanoTime();

    public Duration elapsed() {
        return Duration.ofNanos(System.nanoTime() - start);
    }

    /** Lets the processor rest a moment, instead of asking for the time again and again while no tic has passed. */
    public void pause() {
        LockSupport.parkNanos(PAUSE_NANOS);
    }
}
