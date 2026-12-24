// Ported from linuxdoom-1.10/p_maputl.c (opentop, openbottom and lowfloor)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

/**
 * The hole that a line with two sides leaves, in fixed point.
 *
 * @param bottom the highest of its two floors
 * @param top the lowest of its two ceilings
 * @param lowFloor the lowest of its two floors
 */
public record Opening(int bottom, int top, int lowFloor) {}
