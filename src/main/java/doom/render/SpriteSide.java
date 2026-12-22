// Ported from linuxdoom-1.10/r_defs.h (spriteframe_t, one of its rotations)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

/**
 * A thing seen from one side.
 *
 * @param picture what is seen
 * @param flipped whether the picture is drawn mirrored: many sides are the opposite one, flipped
 */
public record SpriteSide(SpritePicture picture, boolean flipped) {}
