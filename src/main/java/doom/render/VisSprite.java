// Ported from linuxdoom-1.10/r_defs.h (vissprite_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

/**
 * vissprite_t: a thing as it is seen in one picture. Heights and positions are in fixed point.
 *
 * @param picture what is seen of it
 * @param x where it is in the map (gx)
 * @param y where it is in the map (gy)
 * @param bottom the height of its feet (gz)
 * @param top the height of the top of its picture (gzt)
 * @param textureMid that height from the eyes (texturemid)
 * @param first its first column on the screen (x1)
 * @param last its last column on the screen (x2); before first if none is left
 * @param scale how many pixels each pixel of the picture takes, in both directions
 * @param startFrac the column of the picture at the first column of the screen
 * @param xIScale how much the column of the picture advances for each column of the screen: negative if flipped
 * @param colors its light
 */
record VisSprite(
        SpritePicture picture,
        int x,
        int y,
        int bottom,
        int top,
        int textureMid,
        int first,
        int last,
        int scale,
        int startFrac,
        int xIScale,
        ColorMap colors) {}
