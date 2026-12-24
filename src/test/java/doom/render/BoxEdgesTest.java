package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import doom.math.Fixed;
import doom.wad.MapBox;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class BoxEdgesTest {

    private static final MapBox BOX = new MapBox(20, 10, 100, 200);

    private static Optional<BoxEdges> from(int x, int y) {
        return BoxEdges.of(BOX, Fixed.fromInt(x), Fixed.fromInt(y));
    }

    private static Optional<BoxEdges> edges(int leftX, int leftY, int rightX, int rightY) {
        return Optional.of(
                new BoxEdges(Fixed.fromInt(leftX), Fixed.fromInt(leftY), Fixed.fromInt(rightX), Fixed.fromInt(rightY)));
    }

    @Test
    void findsTheCornersFromThe8PlacesAroundABox() {
        assertEquals(edges(200, 20, 100, 10), from(50, 30));
        assertEquals(edges(200, 20, 100, 20), from(150, 30));
        assertEquals(edges(200, 10, 100, 20), from(250, 30));
        assertEquals(edges(100, 20, 100, 10), from(50, 15));
        assertEquals(edges(200, 10, 200, 20), from(250, 15));
        assertEquals(edges(100, 20, 200, 10), from(50, 5));
        assertEquals(edges(100, 10, 200, 10), from(150, 5));
        assertEquals(edges(100, 10, 200, 20), from(250, 5));
    }

    @Test
    void hasNoEdgesFromInside() {
        assertEquals(Optional.empty(), from(150, 15));
        // On a side it is already outside
        assertEquals(edges(100, 20, 100, 10), from(100, 15));
        assertEquals(edges(200, 10, 200, 20), from(200, 15));
        assertEquals(edges(200, 20, 100, 20), from(150, 20));
        assertEquals(edges(100, 10, 200, 10), from(150, 10));
    }
}
