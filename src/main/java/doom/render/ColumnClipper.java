// Ported from linuxdoom-1.10/r_bsp.c (solidsegs, R_ClipSolidWallSegment)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Remembers which columns a solid wall already covers: what is behind it cannot be seen. The original keeps a sorted
 * list of ranges (solidsegs) that can get full; one mark per column gives the same answers and is simpler.
 */
public final class ColumnClipper {

    private final boolean[] covered = new boolean[View.WIDTH];
    private int coveredCount;

    /** R_ClearClipSegs: nothing is covered, for a new picture. */
    public void clear() {
        Arrays.fill(covered, false);
        coveredCount = 0;
    }

    /** The parts of a range that are still free, from left to right. */
    public List<ColumnRange> visibleParts(ColumnRange range) {
        List<ColumnRange> parts = new ArrayList<>();
        int start = -1;

        for (int x = range.first(); x <= range.last(); x++) {
            if (!covered[x] && start < 0) {
                start = x;
            } else if (covered[x] && start >= 0) {
                parts.add(new ColumnRange(start, x - 1));
                start = -1;
            }
        }

        if (start >= 0) {
            parts.add(new ColumnRange(start, range.last()));
        }

        return parts;
    }

    public void cover(ColumnRange range) {
        for (int x = range.first(); x <= range.last(); x++) {
            if (!covered[x]) {
                covered[x] = true;
                coveredCount++;
            }
        }
    }

    /** True if nothing else can be seen. */
    public boolean isFull() {
        return coveredCount == View.WIDTH;
    }
}
