// Ported from linuxdoom-1.10/r_segs.c (R_StoreWallRange)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.math.Fixed;
import doom.play.Sector;
import doom.play.Seg;
import doom.play.Side;
import doom.wad.MapLineDef;
import java.util.Optional;

/**
 * What has to be drawn of a seg. Heights are in fixed point and measured from the eyes: positive above them.
 *
 * @param top the ceiling in front (worldtop)
 * @param bottom the floor in front (worldbottom)
 * @param high the ceiling behind (worldhigh), 0 if there is nothing behind
 * @param low the floor behind (worldlow), 0 if there is nothing behind
 * @param middle a line with one side: a wall from the ceiling to the floor
 * @param upper a wall from the ceiling in front down to the one behind
 * @param lower a step from the floor behind down to the one in front
 * @param masked a texture with holes in the middle of a line with two sides, such as a grating
 * @param marksCeiling the ceiling in front ends at this line
 * @param marksFloor the floor in front ends at this line
 */
record WallParts(
        int top,
        int bottom,
        int high,
        int low,
        Optional<Tier> middle,
        Optional<Tier> upper,
        Optional<Tier> lower,
        Optional<Tier> masked,
        boolean marksCeiling,
        boolean marksFloor) {

    /**
     * One of the three pieces of wall a seg can have: without a texture, there is none.
     *
     * @param texture its picture
     * @param textureTop the height, from the eyes, where the first row of the texture goes (rw_midtexturemid,
     *     rw_toptexturemid and rw_bottomtexturemid), in fixed point
     */
    record Tier(Texture texture, int textureTop) {}

    /** The decisions of R_StoreWallRange, with the eyes at a height. */
    static WallParts of(Seg seg, Sector front, int eyes, Textures textures) {
        int top = front.ceilingHeight() - eyes;
        int bottom = front.floorHeight() - eyes;
        int high = 0;
        int low = 0;
        Optional<Tier> middle = Optional.empty();
        Optional<Tier> upper = Optional.empty();
        Optional<Tier> lower = Optional.empty();
        Optional<Tier> masked = Optional.empty();
        // A line with one side ends the view, so it marks where the floor and the ceiling end
        boolean marksCeiling = true;
        boolean marksFloor = true;
        Sector back = seg.backSector();
        Side side = seg.side();
        int flags = seg.line().flags();

        if (back == null) {
            Optional<Texture> texture = textures.find(side.middleTexture());

            if (texture.isPresent()) {
                // Hanging from the ceiling or, unpegged, standing on the floor
                int textureTop = (flags & MapLineDef.LOWER_UNPEGGED) != 0
                        ? bottom + Fixed.fromInt(texture.get().height())
                        : top;
                middle = Optional.of(new Tier(texture.get(), textureTop + side.rowOffset()));
            }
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

            if (high < top) {
                Optional<Texture> texture = textures.find(side.topTexture());

                if (texture.isPresent()) {
                    // Its bottom at the ceiling behind, so that it moves with it, like a door. Unpegged, its top at the
                    // ceiling in front, like the frame of a door
                    int textureTop = (flags & MapLineDef.UPPER_UNPEGGED) != 0
                            ? top
                            : high + Fixed.fromInt(texture.get().height());
                    upper = Optional.of(new Tier(texture.get(), textureTop + side.rowOffset()));
                }
            }

            if (low > bottom) {
                Optional<Texture> texture = textures.find(side.bottomTexture());

                if (texture.isPresent()) {
                    // Its top at the floor behind. Unpegged, as if it came down from the ceiling in front, to go on
                    // with the wall next to it
                    int textureTop = (flags & MapLineDef.LOWER_UNPEGGED) != 0 ? top : low;
                    lower = Optional.of(new Tier(texture.get(), textureTop + side.rowOffset()));
                }
            }

            Optional<Texture> maskedTexture = textures.find(side.middleTexture());

            if (maskedTexture.isPresent()) {
                // Drawn only once, not repeated up and down: it hangs from the lower ceiling or, unpegged, stands on
                // the higher floor
                int textureTop = (flags & MapLineDef.LOWER_UNPEGGED) != 0
                        ? Math.max(front.floorHeight(), back.floorHeight())
                                + Fixed.fromInt(maskedTexture.get().height())
                                - eyes
                        : Math.min(front.ceilingHeight(), back.ceilingHeight()) - eyes;
                masked = Optional.of(new Tier(maskedTexture.get(), textureTop + side.rowOffset()));
            }
        }

        // A floor above the eyes, or a ceiling below them, is seen from behind: it cannot be seen
        if (front.floorHeight() >= eyes) {
            marksFloor = false;
        }

        if (front.ceilingHeight() <= eyes && !front.hasSky()) {
            marksCeiling = false;
        }

        return new WallParts(top, bottom, high, low, middle, upper, lower, masked, marksCeiling, marksFloor);
    }
}
