// Ported from linuxdoom-1.10/r_defs.h (vertex_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

/**
 * A point of the map, in fixed point.
 *
 * @param x grows to the east
 * @param y grows to the north
 */
public record Vertex(int x, int y) {}
