package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import doom.math.Fixed;
import doom.wad.MapBox;
import doom.wad.MapNode;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class BspTest {

    private static final MapBox NO_BOX = new MapBox(0, 0, 0, 0);
    private static final int LEAF = MapNode.SUBSECTOR;

    private static MapNode node(int x, int y, int dx, int dy, int rightChild, int leftChild) {
        return new MapNode(x, y, dx, dy, NO_BOX, NO_BOX, rightChild, leftChild);
    }

    private static int at(int value) {
        return Fixed.fromInt(value);
    }

    /** Three subsectors: 0 for x > 0, and to its left 1 for y > 0 and 2 for y < 0. */
    private static final List<MapNode> NODES = List.of(
            node(0, 0, -1, 0, LEAF | 1, LEAF | 2), // along y = 0, towards the west
            node(0, 0, 0, 1, LEAF | 0, 0)); // along x = 0, towards the north

    @Test
    void pointOnSideTellsTheRightOfALineFromItsLeft() {
        MapNode north = node(10, 0, 0, 5, 0, 0);
        assertEquals(0, Bsp.pointOnSide(at(11), at(0), north));
        assertEquals(1, Bsp.pointOnSide(at(9), at(0), north));
        assertEquals(1, Bsp.pointOnSide(at(10), at(0), north)); // on the line

        MapNode east = node(0, 10, 5, 0, 0, 0);
        assertEquals(0, Bsp.pointOnSide(at(0), at(9), east));
        assertEquals(1, Bsp.pointOnSide(at(0), at(11), east));

        MapNode northEast = node(0, 0, 2, 2, 0, 0);
        assertEquals(0, Bsp.pointOnSide(at(9), at(4), northEast));
        assertEquals(1, Bsp.pointOnSide(at(4), at(9), northEast));
        assertEquals(0, Bsp.pointOnSide(at(4), at(-4), northEast)); // decided by the signs
        assertEquals(1, Bsp.pointOnSide(at(-4), at(4), northEast));

        MapNode away = node(100, 10, 2, 2, 0, 0); // far from (0, 0), so that x and y are not mixed up
        assertEquals(0, Bsp.pointOnSide(at(110), at(15), away));
        assertEquals(1, Bsp.pointOnSide(at(105), at(30), away));
    }

    @Test
    void findsTheSubSectorOfAPoint() {
        Bsp bsp = new Bsp(NODES);
        assertEquals(0, bsp.subSectorAt(at(5), at(5)));
        assertEquals(1, bsp.subSectorAt(at(-5), at(5)));
        assertEquals(2, bsp.subSectorAt(at(-5), at(-5)));
    }

    @Test
    void goesFromTheNearestSubSectorToTheFarthest() {
        Bsp bsp = new Bsp(NODES);
        assertEquals(List.of(0, 1, 2), bsp.nearToFar(at(5), at(5)));
        assertEquals(List.of(0, 2, 1), bsp.nearToFar(at(5), at(-5)));
        assertEquals(List.of(2, 1, 0), bsp.nearToFar(at(-5), at(-5)));
    }

    @Test
    void acceptsAMapWithASingleSubSector() {
        Bsp single = new Bsp(List.of());
        assertEquals(0, single.subSectorAt(at(5), at(5)));
        assertEquals(List.of(0), single.nearToFar(at(5), at(5)));
    }

    @Test
    void rejectsADamagedTree() {
        List<MapNode> ownChild = List.of(node(0, 0, 1, 0, 0, LEAF)); // node 0 is its own child
        assertThrows(IllegalArgumentException.class, () -> new Bsp(ownChild));
    }

    @Test
    void skipsTheFarHalfWhenItsBoxCannotBeSeen() {
        MapBox east = new MapBox(10, -10, 0, 10);
        MapBox west = new MapBox(10, -10, -10, 0);
        // The same three subsectors, with the boxes of the first cut
        Bsp bsp = new Bsp(List.of(NODES.get(0), new MapNode(0, 0, 0, 1, east, west, LEAF | 0, 0)));

        List<Integer> visited = new ArrayList<>();
        List<MapBox> asked = new ArrayList<>();
        bsp.walk(at(5), at(5), visited::add, box -> {
            asked.add(box);
            return false;
        });

        assertEquals(List.of(0), visited);
        assertEquals(List.of(west), asked); // never about the near half
    }
}
