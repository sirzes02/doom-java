// Ported from linuxdoom-1.10/r_main.c (viewx, viewy, viewz, viewangle)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

/**
 * Where the player's eyes are and where they look.
 *
 * @param x in fixed point
 * @param y in fixed point
 * @param z the height of the eyes, in fixed point
 * @param angle where they look, read as unsigned: 0 is east and ANG90 north
 */
public record Camera(int x, int y, int z, int angle) {}
