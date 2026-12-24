// Ported from linuxdoom-1.10/d_think.h (thinker_t) and p_tick.c (P_RemoveThinker)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

/**
 * Something that does its work once per tic: a light that blinks, a door that opens... In the original each one starts
 * with a pointer to its function, which is how C does what an abstract method does here.
 */
public abstract class Thinker {

    private boolean removed;

    /** Its work of one tic. */
    protected abstract void think(World world);

    /** It will not think again. It leaves the list when its next turn comes, as in P_RemoveThinker. */
    public final void remove() {
        removed = true;
    }

    public final boolean isRemoved() {
        return removed;
    }
}
