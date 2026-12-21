// Ported from linuxdoom-1.10/r_draw.c (dc_source, dc_texturemid, dc_iscale)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

/**
 * A column of a texture and how it is seen.
 *
 * @param texture its picture
 * @param column which of its columns; any number, it is repeated
 * @param top the height, from the eyes, of its first row (dc_texturemid), in fixed point
 * @param step how far down the texture it goes for each row of the screen (dc_iscale), in fixed point
 * @param colors its light (dc_colormap)
 */
public record TexturedColumn(Texture texture, int column, int top, int step, ColorMap colors) {}
