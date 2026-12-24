// Ported from linuxdoom-1.10/info.h (state_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

/**
 * A step of an animation: what is seen, for how long, and what comes next. A monster that walks, shoots or dies goes
 * from state to state.
 *
 * @param sprite the 4 letters of its sprite
 * @param frame 0 for A
 * @param bright seen with all the light, like a lamp (FF_FULLBRIGHT)
 * @param tics how long it lasts, or {@link #FOREVER}
 * @param action what the thing does when it comes into the state
 * @param next the state after it; with StateId.NULL, the thing disappears
 */
public record State(String sprite, int frame, boolean bright, int tics, Action action, StateId next) {

    public static final int FOREVER = -1;
}
