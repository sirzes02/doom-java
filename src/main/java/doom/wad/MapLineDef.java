// Ported from linuxdoom-1.10/doomdata.h (maplinedef_t and the ML_ flags)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

/**
 * A line of the map, between two vertexes: a wall, a step or the edge of something that moves.
 *
 * @param start index of the first vertex
 * @param end index of the second vertex
 * @param flags ML_ bits, such as {@link #TWO_SIDED}
 * @param special what it does: open a door, end the level... 0 for nothing
 * @param tag the sectors it does it to
 * @param frontSide index of the side definition on the right, going from start to end
 * @param backSide index of the side definition on the left, or -1 if the line has one side (sidenum[2])
 */
public record MapLineDef(int start, int end, int flags, int special, int tag, int frontSide, int backSide) {

    /** ML_BLOCKING: nothing that walks can cross it, although it may have two sides. */
    public static final int BLOCKS = 1;

    /** ML_BLOCKMONSTERS: only the player can cross it. */
    public static final int BLOCKS_MONSTERS = 2;

    /** ML_TWOSIDED: there is floor on both sides, so it is not a solid wall. */
    public static final int TWO_SIDED = 4;

    /** ML_DONTPEGTOP: the upper texture starts at the ceiling in front, instead of moving with the one behind. */
    public static final int UPPER_UNPEGGED = 8;

    /** ML_DONTPEGBOTTOM: the lower and middle textures are lined up from the bottom. */
    public static final int LOWER_UNPEGGED = 16;

    public boolean isTwoSided() {
        return (flags & TWO_SIDED) != 0;
    }
}
