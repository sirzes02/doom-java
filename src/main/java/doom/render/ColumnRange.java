// Ported from linuxdoom-1.10/r_bsp.c (cliprange_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

/**
 * Some columns of the screen in a row.
 *
 * @param first the leftmost one
 * @param last the rightmost one, included
 */
public record ColumnRange(int first, int last) {}
