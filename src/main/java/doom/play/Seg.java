// Ported from linuxdoom-1.10/r_defs.h (seg_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

/**
 * A piece of a line, as the BSP tree cut it: what the renderer draws.
 *
 * @param start where it starts
 * @param end where it ends
 * @param offset from the start of its line to its own start, in fixed point
 * @param angle its direction, an angle read as unsigned
 * @param side the side of the line it is on
 * @param line the line it is a piece of
 * @param frontSector the sector in front of it
 * @param backSector the sector behind it, or null if it is a solid wall
 */
public record Seg(
        Vertex start, Vertex end, int offset, int angle, Side side, Line line, Sector frontSector, Sector backSector) {}
