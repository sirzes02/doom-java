// Ported from linuxdoom-1.10/r_bsp.c (R_RenderBSPNode) and r_main.c (R_PointOnSide, R_PointInSubsector)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.math.Fixed;
import doom.wad.MapBox;
import doom.wad.MapNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Predicate;

/** The tree that cuts a map in two again and again, until each piece is a convex subsector. */
public final class Bsp {

    private final List<MapNode> nodes;

    /** IllegalArgumentException if the tree is damaged. */
    public Bsp(List<MapNode> nodes) {
        this.nodes = List.copyOf(nodes);

        // A node always comes after its children. Checking it here makes sure that going down the tree ends
        for (int i = 0; i < this.nodes.size(); i++) {
            MapNode node = this.nodes.get(i);

            for (int side = 0; side < 2; side++) {
                int child = node.child(side);

                if (!isSubSector(child) && child >= i) {
                    throw new IllegalArgumentException("damaged map: wrong BSP tree");
                }
            }
        }
    }

    /** The number of the subsector where a point is (R_PointInSubsector). The point is in fixed point. */
    public int subSectorAt(int x, int y) {
        int child = root();

        while (!isSubSector(child)) {
            MapNode node = nodes.get(child);
            child = node.child(pointOnSide(x, y, node));
        }

        return subSectorNumber(child);
    }

    /**
     * Goes through the subsectors from the nearest to the farthest from a point in fixed point: none can hide one that
     * comes before it (R_RenderBSPNode).
     *
     * @param visit receives the number of each subsector
     * @param mayBeSeen is asked about the box of the far half of each cut, when the near half is done: if the answer is
     *     no, all that half is skipped
     */
    public void walk(int x, int y, IntConsumer visit, Predicate<MapBox> mayBeSeen) {
        walkFrom(root(), x, y, visit, mayBeSeen);
    }

    private void walkFrom(int child, int x, int y, IntConsumer visit, Predicate<MapBox> mayBeSeen) {
        if (isSubSector(child)) {
            visit.accept(subSectorNumber(child));
            return;
        }

        MapNode node = nodes.get(child);
        int near = pointOnSide(x, y, node);
        int far = near ^ 1;
        walkFrom(node.child(near), x, y, visit, mayBeSeen);

        if (mayBeSeen.test(node.box(far))) {
            walkFrom(node.child(far), x, y, visit, mayBeSeen);
        }
    }

    /** All the subsectors, in the same order. */
    public List<Integer> nearToFar(int x, int y) {
        List<Integer> order = new ArrayList<>();
        walk(x, y, order::add, box -> true);

        return List.copyOf(order);
    }

    /**
     * The first cut is the last node. A map with a single subsector has none: the original then uses -1, whose bits
     * include NF_SUBSECTOR, as subsector 0; here it is said directly.
     */
    private int root() {
        return nodes.isEmpty() ? MapNode.SUBSECTOR : nodes.size() - 1;
    }

    private static boolean isSubSector(int child) {
        return (child & MapNode.SUBSECTOR) != 0;
    }

    private static int subSectorNumber(int child) {
        return child & ~MapNode.SUBSECTOR;
    }

    /** Which side of the line of a node a point in fixed point is on: 0 is the right and 1 the left (R_PointOnSide). */
    public static int pointOnSide(int x, int y, MapNode node) {
        // node_t keeps them in fixed point, as P_LoadNodes converts them
        return pointOnSide(
                x,
                y,
                Fixed.fromInt(node.x()),
                Fixed.fromInt(node.y()),
                Fixed.fromInt(node.dx()),
                Fixed.fromInt(node.dy()));
    }

    /**
     * Which side of a line a point is on: 0 is the right and 1 the left. The line starts at (lineX, lineY) and goes
     * (lineDx, lineDy), all in fixed point. R_PointOnSegSide is the same code, for a seg.
     */
    public static int pointOnSide(int x, int y, int lineX, int lineY, int lineDx, int lineDy) {
        if (lineDx == 0) {
            if (x <= lineX) {
                return lineDy > 0 ? 1 : 0;
            }

            return lineDy < 0 ? 1 : 0;
        }

        if (lineDy == 0) {
            if (y <= lineY) {
                return lineDx < 0 ? 1 : 0;
            }

            return lineDx > 0 ? 1 : 0;
        }

        int dx = x - lineX;
        int dy = y - lineY;

        // Try to quickly decide by looking at sign bits
        if (((lineDy ^ lineDx ^ dx ^ dy) & 0x80000000) != 0) {
            // Left is negative
            return ((lineDy ^ dx) & 0x80000000) != 0 ? 1 : 0;
        }

        int left = Fixed.mul(lineDy >> Fixed.FRAC_BITS, dx);
        int right = Fixed.mul(dy, lineDx >> Fixed.FRAC_BITS);

        return right < left ? 0 : 1;
    }
}
