// Ported from linuxdoom-1.10/r_draw.c (dc_source, dc_texturemid, dc_iscale)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

/**
 * A column of a texture and how it is seen.
 *
 * @param texture its picture
 * @param column which of its columns; any number, it is repeated
 * @param top the height, from the eyes, of its first row (dc_texturemid), in fixed point
 * @param scale how many pixels of the screen each pixel of the texture takes, in fixed point; more than 0
 * @param colors its light (dc_colormap)
 */
public record TexturedColumn(Texture texture, int column, int top, int scale, ColorMap colors) {}
