package doom.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.math.BoundingBox;
import doom.math.Fixed;
import doom.testsupport.TwoRooms;
import doom.wad.WadFile;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("play")
class LineTest {

    private static final Line NORTH = line(0, 0, 0, 100);
    private static final Line EAST = line(0, 0, 100, 0);
    private static final Line RISING = line(0, 0, 100, 100);
    private static final Line FALLING = line(0, 100, 100, 0);

    private static Line line(int startX, int startY, int endX, int endY) {
        return new Line(vertex(startX, startY), vertex(endX, endY), 0, 0, 0, null, null);
    }

    private static Vertex vertex(int x, int y) {
        return new Vertex(Fixed.fromInt(x), Fixed.fromInt(y));
    }

    private static boolean isBehind(Line line, int x, int y) {
        return line.isBehind(Fixed.fromInt(x), Fixed.fromInt(y));
    }

    /** If a line goes through a square of 20x20 around a point. */
    private static boolean crosses(Line line, int x, int y) {
        return line.crosses(BoundingBox.around(Fixed.fromInt(x), Fixed.fromInt(y), Fixed.fromInt(10)));
    }

    @Test
    void knowsWhichSideAPointIsOn() {
        assertFalse(isBehind(NORTH, 5, 50)); // towards the north, the front is at the east
        assertTrue(isBehind(NORTH, -5, 50));
        assertTrue(isBehind(line(0, 100, 0, 0), 5, 50));

        assertFalse(isBehind(EAST, 50, -5));
        assertTrue(isBehind(EAST, 50, 5));
        assertTrue(isBehind(line(100, 0, 0, 0), 50, -5));

        assertFalse(isBehind(RISING, 300, 200)); // also farther than its ends
        assertTrue(isBehind(RISING, 200, 300));
        assertTrue(isBehind(RISING, 50, 50)); // over it
    }

    @Test
    void knowsIfItCrossesABox() {
        assertTrue(crosses(NORTH, 9, 50));
        assertFalse(crosses(NORTH, 10, 50)); // only the edge
        assertFalse(crosses(NORTH, -10, 50));
        assertFalse(crosses(NORTH, 9, 110));
        assertTrue(crosses(EAST, 50, 9));
        assertFalse(crosses(EAST, 50, -10));

        // The boxes of both overlap, but the diagonal goes by the corner
        assertTrue(crosses(RISING, 60, 45));
        assertFalse(crosses(RISING, 70, 45));
        assertTrue(crosses(FALLING, 60, 55));
        assertFalse(crosses(FALLING, 70, 55));
    }

    @Test
    void leavesAHoleBetweenItsSectors() {
        // Floors at 0 and 8, and ceilings at 128 and 72
        Level level = MapLoader.load(new WadFile(TwoRooms.wad()), "E1M1");
        assertEquals(
                new Opening(Fixed.fromInt(8), Fixed.fromInt(72), 0),
                level.lines().get(1).opening());
    }
}
