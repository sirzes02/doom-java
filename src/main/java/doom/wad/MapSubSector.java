// Ported from linuxdoom-1.10/doomdata.h (mapsubsector_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

/**
 * A convex piece of the map: {@code segCount} segs in a row, from {@code firstSeg}.
 *
 * @param segCount how many segs it has
 * @param firstSeg index of its first seg
 */
public record MapSubSector(int segCount, int firstSeg) {}
