// Ported from linuxdoom-1.10/r_defs.h (sector_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

/**
 * A part of the map with the same floor, ceiling and light. The original keeps the number of each flat instead of its
 * name; the names stay until there are flats to look up.
 *
 * @param floorHeight in fixed point
 * @param ceilingHeight in fixed point
 * @param floorPicture the name of its floor's flat
 * @param ceilingPicture the name of its ceiling's flat
 * @param lightLevel from 0, dark, to 255
 * @param special what it does: blink, hurt, be a secret...
 * @param tag the lines with the same number act on it
 */
public record Sector(
        int floorHeight,
        int ceilingHeight,
        String floorPicture,
        String ceilingPicture,
        int lightLevel,
        int special,
        int tag) {

    /** skyflatnum: a ceiling with this flat is the open sky. */
    public static final String SKY_FLAT = "F_SKY1";

    public boolean hasSky() {
        return ceilingPicture.equals(SKY_FLAT);
    }
}
