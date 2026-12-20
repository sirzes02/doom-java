// Ported from linuxdoom-1.10/doomdata.h (the bbox of mapnode_t) and m_bbox.h (the order of its sides)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

/** The rectangle that holds everything on one side of a node, in map units. */
public record MapBox(int top, int bottom, int left, int right) {}
