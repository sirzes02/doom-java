// Ported from linuxdoom-1.10/p_map.c (tmfloorz, tmceilingz and tmdropoffz)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

/**
 * What a thing finds in a place where no wall stops it. Heights are in fixed point.
 *
 * @param sector the one of its center
 * @param floor the highest floor it touches
 * @param ceiling the lowest ceiling
 * @param lowFloor the lowest floor, to know if there is a drop
 */
record Spot(Sector sector, int floor, int ceiling, int lowFloor) {}
