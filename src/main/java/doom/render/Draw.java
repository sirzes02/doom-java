// Ported from linuxdoom-1.10/r_draw.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.math.Fixed;
import doom.video.Screen;

/** The loops that put textures on the screen, pixel by pixel. */
public final class Draw {

    private Draw() {}

    /**
     * R_DrawColumn: the rows from first to last, both included, of column x of the screen. Nothing if first is below
     * last. They have to be inside the screen.
     */
    public static void column(Screen screen, int x, int first, int last, TexturedColumn source) {
        if (first > last) {
            return;
        }

        // The row at the center of the screen is at the height of the eyes
        int row = source.top() + (first - View.CENTER_Y) * source.step();

        for (int y = first; y <= last; y++) {
            screen.setPixel(
                    x, y, source.colors().apply(source.texture().pixel(source.column(), row >> Fixed.FRAC_BITS)));
            row += source.step();
        }
    }

    /**
     * R_DrawMaskedColumn: the posts of a column, only what falls between rows first and last, both included. The holes
     * are left as they were.
     */
    public static void maskedColumn(Screen screen, int x, int first, int last, MaskedColumn source) {
        int scale = source.scale();
        // sprtopscreen: the row of the screen where row 0 of the column goes, in fixed point
        int topScreen = View.CENTER_Y_FRAC - Fixed.mul(source.top(), scale);

        for (Post post : source.posts()) {
            int postTop = topScreen + scale * post.top();
            int postBottom = topScreen + scale * post.length();
            // The rows whose center the post covers, as the edges of a wall
            int yl = Math.max((postTop + Fixed.FRAC_UNIT - 1) >> Fixed.FRAC_BITS, first);
            int yh = Math.min((postBottom - 1) >> Fixed.FRAC_BITS, first);
            // dc_texturemid moved to the first pixel of the post
            int row = source.top() - (post.top() << Fixed.FRAC_BITS) + (yl - View.CENTER_Y) * source.step();

            for (int y = yl; y <= yh; y++) {
                // The step is rounded, so the first pixel can fall just above the post, or the last one just below.
                // The original draws there what is next in memory, a loose pixel of any color; this one, the nearest
                // pixel of the post
                int pixel = post.pixel(Math.clamp(row >> Fixed.FRAC_BITS, 0, post.length() - 1));
                screen.setPixel(x, y, source.colors().apply(pixel));
                row += source.step();
            }
        }
    }

    /**
     * R_DrawSpan: the columns from first to last, both included, of row y of the screen. They have to be inside the
     * screen. The original draws at least one pixel even if first is after last; this one draws none.
     */
    public static void span(Screen screen, int y, int first, int last, TexturedSpan source) {
        int xFrac = source.x();
        int yFrac = source.y();

        for (int x = first; x <= last; x++) {
            int color = source.flat().pixel(xFrac >> Fixed.FRAC_BITS, yFrac >> Fixed.FRAC_BITS);
            screen.setPixel(x, y, source.colors().apply(color));
            xFrac += source.stepX();
            yFrac += source.stepY();
        }
    }
}
