// Ported from linuxdoom-1.10/doomdata.h (mapnode_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

/**
 * A cut of the map in two by a straight line, which goes through (x, y) in the direction (dx, dy). Side 0 is its right
 * and side 1 its left. The two arrays of the original, bbox[2] and children[2], are one component for each side.
 *
 * @param x a point of the line
 * @param y a point of the line
 * @param dx its direction
 * @param dy its direction
 * @param rightBox what is on its right
 * @param leftBox what is on its left
 * @param rightChild the node or, with {@link #SUBSECTOR}, the subsector on its right
 * @param leftChild the same on its left
 */
public record MapNode(int x, int y, int dx, int dy, MapBox rightBox, MapBox leftBox, int rightChild, int leftChild) {

    /** NF_SUBSECTOR: with this bit, a child is the number of a subsector and not of another node. */
    public static final int SUBSECTOR = 0x8000;

    /** children[side]. */
    public int child(int side) {
        return side == 0 ? rightChild : leftChild;
    }

    /** bbox[side]. */
    public MapBox box(int side) {
        return side == 0 ? rightBox : leftBox;
    }
}
