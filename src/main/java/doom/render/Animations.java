// Ported from linuxdoom-1.10/p_spec.c (P_InitPicAnims, P_UpdateSpecials)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Says which picture is seen instead of each one: the acid is always moving. No picture is copied, only the numbers
 * change.
 */
final class Animations {

    /** The speed of all the animations of the original. */
    private static final int TICS_PER_PICTURE = 8;

    private final List<Cycle> cycles = new ArrayList<>();

    /** flattranslation or texturetranslation: for each number, the one that is seen now. */
    private final int[] translation;

    /**
     * P_InitPicAnims. The animations that the WAD does not have are ignored: each episode has its own.
     * IllegalArgumentException if one does not have an end after its start.
     *
     * @param numbers the number of each picture, in the order of the WAD
     * @param count how many numbers there are
     * @param names the animations
     */
    Animations(Map<String, Integer> numbers, int count, List<Names> names) {
        translation = new int[count];

        // Until the first tic, each one is itself
        for (int i = 0; i < count; i++) {
            translation[i] = i;
        }

        for (Names animation : names) {
            Integer first = numbers.get(animation.first());

            if (first == null) {
                continue;
            }

            Integer last = numbers.get(animation.last());

            if (last == null || last <= first) {
                throw new IllegalArgumentException("bad cycle from " + animation.first() + " to " + animation.last());
            }

            cycles.add(new Cycle(first, last - first + 1));
        }
    }

    /** P_UpdateSpecials: moves the animations to a tic, counted from 0. */
    void update(int tic) {
        for (Cycle cycle : cycles) {
            for (int i = cycle.first(); i < cycle.first() + cycle.size(); i++) {
                // It adds the whole number, not its place in the cycle. So a cycle may not start with its first
                // picture, but all of them go round the same
                translation[i] = cycle.first() + (tic / TICS_PER_PICTURE + i) % cycle.size();
            }
        }
    }

    /** What is seen now instead of a picture: itself, if it is not animated. */
    int current(int number) {
        return translation[number];
    }

    /** animdef_t: the first and the last picture of an animation. The ones between them are what the WAD has there. */
    record Names(String first, String last) {}

    /** anim_t: the same, with numbers. */
    private record Cycle(int first, int size) {}
}
