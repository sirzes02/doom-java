// Ported from linuxdoom-1.10/r_draw.c (ds_source, ds_xfrac, ds_yfrac, ds_xstep, ds_ystep, ds_colormap)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

/**
 * A row of a floor or a ceiling and how it is seen. Positions in the flat have 16 bits of fraction, like fixed point;
 * they can overflow, since only the remainder of 64 is used.
 *
 * @param flat its picture
 * @param x the column of the flat at the first pixel (ds_xfrac)
 * @param y and its row (ds_yfrac)
 * @param stepX how much x changes from a pixel to the next one (ds_xstep)
 * @param stepY and y (ds_ystep)
 * @param colors its light (ds_colormap)
 */
public record TexturedSpan(Flat flat, int x, int y, int stepX, int stepY, ColorMap colors) {}
