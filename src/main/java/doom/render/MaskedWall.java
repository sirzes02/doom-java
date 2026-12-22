// Ported from linuxdoom-1.10/r_defs.h (drawseg_t) and r_segs.c (R_RenderMaskedSegRange)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.render.WallParts.Tier;
import doom.video.Screen;

/**
 * drawseg_t, its part for a texture with holes: a grating in the middle of a line with two sides. It can only be drawn
 * after what is behind it, so this is what has to be remembered of it until then.
 */
final class MaskedWall {

    private final WallParts.Tier tier;
    private final int light;

    /** x1: its first column on the screen. */
    private final int first;

    /** scale1: its scale at the first column. */
    private final int scale;

    /** scalestep: how much it grows from a column to the next one. */
    private final int scaleStep;

    /** maskedtexturecol: the column of the texture seen at each column of the screen. */
    private final int[] columns;

    /** sprtopclip and sprbottomclip: what nearer walls left free in each column, as in ceilingClip and floorClip. */
    private final int[] ceilingClip;

    private final int[] floorClip;

    public MaskedWall(Tier tier, int light, ColumnRange range, int scale, int scaleStep) {
        this.tier = tier;
        this.light = light;
        this.first = range.first();
        this.scale = scale;
        this.scaleStep = scaleStep;
        int count = range.last() - range.first() + 1;
        this.columns = new int[count];
        this.ceilingClip = new int[count];
        this.floorClip = new int[count];
    }

    /** The column of the texture seen at column x of the screen. */
    void setColumn(int x, int column) {
        columns[x - first] = column;
    }

    /**
     * Copies what is free in its columns. Call it once its own seg is drawn: the upper wall and the step of its line
     * take their rows too, and walls farther away will change those arrays.
     */
    void saveClips(int[] ceiling, int[] floor) {
        System.arraycopy(ceiling, first, ceilingClip, 0, columns.length);
        System.arraycopy(floor, first, floorClip, 0, columns.length);
    }

    /**
     * R_RenderMaskedSegRange, over what is already on the screen. The original marks each column it draws (MAXSHORT),
     * so that a grating cut by sprites is not drawn twice; that will come with the sprites.
     */
    void draw(Screen screen, Lights lights) {
        int columnScale = scale;

        for (int i = 0; i < columns.length; i++) {
            Draw.maskedColumn(
                    screen,
                    first + i,
                    ceilingClip[i] + 1,
                    floorClip[i] - 1,
                    new MaskedColumn(
                            tier.texture().posts(columns[i]),
                            tier.textureTop(),
                            columnScale,
                            Integer.divideUnsigned(0xffffffff, columnScale),
                            lights.forWall(light, columnScale)));
            columnScale += scaleStep;
        }
    }
}
