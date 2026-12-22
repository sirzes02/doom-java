// Ported from linuxdoom-1.10/r_defs.h (drawseg_t) and r_segs.c (R_StoreWallRange, R_RenderMaskedSegRange)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.play.Sector;
import doom.play.Seg;
import doom.video.Screen;
import java.util.Arrays;
import java.util.Optional;

/**
 * drawseg_t: what is remembered of a piece of wall once it is drawn. It says which part of the things behind it is
 * hidden and, if it has a grating, what is needed to draw it later, over what is behind it.
 */
final class WallPiece {

    private final Seg seg;

    /** x1 and x2: its columns on the screen. */
    private final int first;

    private final int last;

    /** scale1 and scale2: its scale at the first column and at the last one. */
    private final int scale;

    private final int lastScale;

    /** scalestep: how much it grows from a column to the next one. */
    private final int scaleStep;

    /**
     * silhouette, its SIL_BOTTOM bit: it hides the low part of the things behind it whose feet are under bottomHeight
     * (bsilheight). Integer.MAX_VALUE is all of them.
     */
    private boolean hidesBottom;

    private int bottomHeight;

    /** Its SIL_TOP bit: and the high part of those whose top is over topHeight (tsilheight). */
    private boolean hidesTop;

    private int topHeight;

    /** sprtopclip and sprbottomclip: what nearer walls and this one left free in each column, as in Walls. */
    private final int[] ceilingClip;

    private final int[] floorClip;

    /** If they are already set, they are not copied from Walls. */
    private boolean ceilingClipSet;

    private boolean floorClipSet;

    private final Optional<WallParts.Tier> masked;
    private final int light;

    /** maskedtexturecol: the column of the grating seen at each column of the screen. */
    private final int[] columns;

    /** The columns of the grating already drawn. The original writes MAXSHORT in maskedtexturecol instead. */
    private final boolean[] drawn;

    /**
     * A piece of wall seen from its front sector, with the eyes at a height. The original decides here what a line with
     * two sides can hide: the floor of its front side is higher than the one behind, which is seen from above, or the
     * one behind is over the eyes; and the same for the ceilings.
     */
    WallPiece(
            Seg seg,
            Sector front,
            int eyes,
            ColumnRange range,
            int scale,
            int lastScale,
            int scaleStep,
            Optional<WallParts.Tier> masked,
            int light) {
        this.seg = seg;
        this.first = range.first();
        this.last = range.last();
        this.scale = scale;
        this.lastScale = lastScale;
        this.scaleStep = scaleStep;
        this.masked = masked;
        this.light = light;
        int count = range.last() - range.first() + 1;
        this.ceilingClip = new int[count];
        this.floorClip = new int[count];
        this.columns = new int[count];
        this.drawn = new boolean[count];
        Sector back = seg.backSector();

        if (back == null) {
            // A line with one side hides everything behind it
            hideAllBottom();
            hideAllTop();
            return;
        }

        if (front.floorHeight() > back.floorHeight()) {
            hidesBottom = true;
            bottomHeight = front.floorHeight();
        } else if (back.floorHeight() > eyes) {
            hidesBottom = true;
            bottomHeight = Integer.MAX_VALUE;
        }

        if (front.ceilingHeight() < back.ceilingHeight()) {
            hidesTop = true;
            topHeight = front.ceilingHeight();
        } else if (back.ceilingHeight() < eyes) {
            hidesTop = true;
            topHeight = Integer.MIN_VALUE;
        }

        // A closed door
        if (back.ceilingHeight() <= front.floorHeight()) {
            hideAllBottom();
        }

        if (back.floorHeight() >= front.ceilingHeight()) {
            hideAllTop();
        }
    }

    /** negonearray: from below, the whole column is taken. */
    private void hideAllBottom() {
        hidesBottom = true;
        bottomHeight = Integer.MAX_VALUE;
        Arrays.fill(floorClip, -1);
        floorClipSet = true;
    }

    /** screenheightarray: and from above. */
    private void hideAllTop() {
        hidesTop = true;
        topHeight = Integer.MIN_VALUE;
        Arrays.fill(ceilingClip, View.HEIGHT);
        ceilingClipSet = true;
    }

    /** The column of the grating seen at column x of the screen. */
    void setColumn(int x, int column) {
        columns[x - first] = column;
    }

    /**
     * Copies what is free in its columns, if it is not set yet. Call it once its own seg is drawn: the upper wall and
     * the step of its line take their rows too, and walls farther away will change those arrays. The original copies
     * them only if it hides something or has a grating, because only then they are read.
     */
    void saveClips(int[] ceiling, int[] floor) {
        if (!ceilingClipSet) {
            System.arraycopy(ceiling, first, ceilingClip, 0, columns.length);
        }

        if (!floorClipSet) {
            System.arraycopy(floor, first, floorClip, 0, columns.length);
        }

        // Nothing is seen through a grating where it has no holes, whatever the heights are
        if (masked.isPresent()) {
            if (!hidesTop) {
                hidesTop = true;
                topHeight = Integer.MIN_VALUE;
            }

            if (!hidesBottom) {
                hidesBottom = true;
                bottomHeight = Integer.MAX_VALUE;
            }
        }
    }

    int first() {
        return first;
    }

    int last() {
        return last;
    }

    /**
     * If the wall is behind a thing: all of it is farther away, or only a part is and the thing is in front of its
     * line. scale and x, y are those of the thing, in fixed point.
     */
    boolean isBehind(int thingScale, int x, int y) {
        int smallest = Math.min(scale, lastScale);
        int largest = Math.max(scale, lastScale);
        return largest < thingScale || (smallest < thingScale && isInFront(x, y));
    }

    /** R_PointOnSegSide, which is 0 at the front: the right of the seg, going from its start to its end. */
    private boolean isInFront(int x, int y) {
        int startX = seg.start().x();
        int startY = seg.start().y();
        return Bsp.pointOnSide(
                        x, y, startX, startY, seg.end().x() - startX, seg.end().y() - startY)
                == 0;
    }

    /** If it hides the low part of a thing whose feet are at this height. */
    boolean hidesBottomOf(int bottom) {
        return hidesBottom && bottom < bottomHeight;
    }

    /** If it hides the high part of a thing whose top is at this height. */
    boolean hidesTopOf(int top) {
        return hidesTop && top > topHeight;
    }

    /** sprtopclip at column x of the screen. */
    int ceilingClip(int x) {
        return ceilingClip[x - first];
    }

    /** sprbottomclip at column x of the screen. */
    int floorClip(int x) {
        return floorClip[x - first];
    }

    /**
     * R_RenderMaskedSegRange: its grating, between two of its columns, over what is already on the screen. Each column
     * is drawn once: a thing in front of the grating can ask for the columns behind it before it is drawn.
     */
    void drawMasked(Screen screen, Lights lights, int from, int to) {
        if (masked.isEmpty()) {
            return;
        }

        WallParts.Tier tier = masked.get();

        for (int x = from; x <= to; x++) {
            int i = x - first;

            if (drawn[i]) {
                continue;
            }

            int columnScale = scale + scaleStep * i;
            Draw.maskedColumn(
                    screen,
                    x,
                    ceilingClip[i] + 1,
                    floorClip[i] - 1,
                    new MaskedColumn(
                            tier.texture().posts(columns[i]),
                            tier.textureTop(),
                            columnScale,
                            Integer.divideUnsigned(0xffffffff, columnScale),
                            lights.forWall(light, columnScale)));
            drawn[i] = true;
        }
    }
}
