// Ported from linuxdoom-1.10/p_tick.c (thinkercap, P_AddThinker, P_RunThinkers)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import java.util.ArrayList;
import java.util.List;

/** All the thinkers of a level. Their order matters: they take their random numbers in it. */
public final class Thinkers {

    private final List<Thinker> list = new ArrayList<>();

    /** At the end of the list. */
    public void add(Thinker thinker) {
        list.add(thinker);
    }

    /** One tic. Those that are added meanwhile also think in it. */
    public void run(World world) {
        int i = 0;

        // By index and not with a for-each, which does not let the list change: a thinker can add others
        while (i < list.size()) {
            Thinker thinker = list.get(i);

            if (thinker.isRemoved()) {
                list.remove(i);
            } else {
                thinker.think(world);
                i++;
            }
        }
    }
}
