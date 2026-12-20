// Ported from linuxdoom-1.10/doomdata.h (mapseg_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

/**
 * A piece of a line: the tool that made the BSP tree cut the lines that crossed several subsectors.
 *
 * @param start index of the first vertex
 * @param end index of the second vertex
 * @param angle its direction, as the 16 high bits of an angle
 * @param line index of the line it is a piece of
 * @param side which side of the line it is: 0 for the front, 1 for the back
 * @param offset from the start of the line to the start of the piece
 */
public record MapSeg(int start, int end, int angle, int line, int side, int offset) {}
