// Ported from linuxdoom-1.10/r_things.c (spryscale, sprtopscreen) and r_draw.c (dc_texturemid, dc_iscale)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import java.util.List;

/**
 * A column with holes and how it is seen: of a texture with holes, and later of a sprite.
 *
 * @param posts its runs of pixels
 * @param top the height, from the eyes, of its row 0 (dc_texturemid), in fixed point
 * @param scale how many pixels of the screen each row takes (spryscale), in fixed point; more than 0
 * @param step how far down the column it goes for each row of the screen (dc_iscale), in fixed point. About 1 / scale,
 *     but sprites round it their own way
 * @param colors its light (dc_colormap)
 */
public record MaskedColumn(List<Post> posts, int top, int scale, int step, ColorMap colors) {}
