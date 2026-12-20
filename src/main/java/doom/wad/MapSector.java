// Ported from linuxdoom-1.10/doomdata.h (mapsector_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

/**
 * A part of the map with the same floor, ceiling and light. It can have any shape.
 *
 * @param floorHeight in map units
 * @param ceilingHeight in map units
 * @param floorPicture the name of its floor's flat
 * @param ceilingPicture the name of its ceiling's flat; F_SKY1 is the sky
 * @param lightLevel from 0, dark, to 255
 * @param special what it does: blink, hurt, be a secret...
 * @param tag the lines with the same number act on it
 */
public record MapSector(
        int floorHeight,
        int ceilingHeight,
        String floorPicture,
        String ceilingPicture,
        int lightLevel,
        int special,
        int tag) {}
