// Ported from linuxdoom-1.10/r_segs.c (R_StoreWallRange)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.play.Sector;
import doom.play.Seg;
import doom.play.Side;

/**
 * What has to be drawn of a seg. Heights are in fixed point and measured from the eyes: positive above them.
 *
 * @param top the ceiling in front (worldtop)
 * @param bottom the floor in front (worldbottom)
 * @param high the ceiling behind (worldhigh), 0 if there is nothing behind
 * @param low the floor behind (worldlow), 0 if there is nothing behind
 * @param hasMiddle a line with one side: a wall from the ceiling to the floor
 * @param hasUpper a wall from the ceiling in front down to the one behind
 * @param hasLower a step from the floor behind down to the one in front
 * @param marksCeiling the ceiling in front ends at this line
 * @param marksFloor the floor in front ends at this line
 */
record WallParts(
        int top,
        int bottom,
        int high,
        int low,
        boolean hasMiddle,
        boolean hasUpper,
        boolean hasLower,
        boolean marksCeiling,
        boolean marksFloor) {

    /** The decisions of R_StoreWallRange, with the eyes at a height. */
    static WallParts of(Seg seg, Sector front, int eyes) {
        int top = front.ceilingHeight() - eyes;
        int bottom = front.floorHeight() - eyes;
        int high = 0;
        int low = 0;
        boolean hasMiddle = false;
        boolean hasUpper = false;
        boolean hasLower = false;
        // A line with one side ends the view, so it marks where the floor and the ceiling end
        boolean marksCeiling = true;
        boolean marksFloor = true;
        Sector back = seg.backSector();

        if (back == null) {
            hasMiddle = !seg.side().middleTexture().equals(Side.NO_TEXTURE);
        } else {
            high = back.ceilingHeight() - eyes;
            low = back.floorHeight() - eyes;

            // Hack to allow height changes in outdoor areas: the sky goes on over a lower ceiling
            if (front.hasSky() && back.hasSky()) {
                top = high;
            }

            // The planes go on behind the line if nothing changes in them
            boolean otherLight = back.lightLevel() != front.lightLevel();
            boolean closedDoor =
                    back.ceilingHeight() <= front.floorHeight() || back.floorHeight() >= front.ceilingHeight();
            marksFloor = low != bottom || !back.floorPicture().equals(front.floorPicture()) || otherLight || closedDoor;
            marksCeiling =
                    high != top || !back.ceilingPicture().equals(front.ceilingPicture()) || otherLight || closedDoor;
            hasUpper = high < top && !seg.side().topTexture().equals(Side.NO_TEXTURE);
            hasLower = low > bottom && !seg.side().bottomTexture().equals(Side.NO_TEXTURE);
        }

        // A floor above the eyes, or a ceiling below them, is seen from behind: it cannot be seen
        if (front.floorHeight() >= eyes) {
            marksFloor = false;
        }

        if (front.ceilingHeight() <= eyes && !front.hasSky()) {
            marksCeiling = false;
        }

        return new WallParts(top, bottom, high, low, hasMiddle, hasUpper, hasLower, marksCeiling, marksFloor);
    }
}
