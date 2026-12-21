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
