package doom.math;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("math")
class BoundingBoxTest {

    @Test
    void growsToHoldItsPoints() {
        BoundingBox box = new BoundingBox();
        box.add(Fixed.fromInt(0), Fixed.fromInt(0));
        box.add(Fixed.fromInt(64), Fixed.fromInt(32));
        box.add(Fixed.fromInt(-16), Fixed.fromInt(8));

        assertEquals(Fixed.fromInt(-16), box.left());
        assertEquals(Fixed.fromInt(64), box.right());
        assertEquals(Fixed.fromInt(0), box.bottom());
        assertEquals(Fixed.fromInt(32), box.top());
    }

    @Test
    void ignoresAPointInsideIt() {
        BoundingBox box = new BoundingBox();
        box.add(Fixed.fromInt(0), Fixed.fromInt(0));
        box.add(Fixed.fromInt(64), Fixed.fromInt(64));
        box.add(Fixed.fromInt(10), Fixed.fromInt(10));

        assertEquals(Fixed.fromInt(0), box.left());
        assertEquals(Fixed.fromInt(64), box.right());
        assertEquals(Fixed.fromInt(0), box.bottom());
        assertEquals(Fixed.fromInt(64), box.top());
    }

    @Test
    void keepsTheOriginalsQuirkWithTheFirstPoint() {
        BoundingBox box = new BoundingBox();
        box.add(Fixed.fromInt(64), Fixed.fromInt(64));
        box.add(Fixed.fromInt(0), Fixed.fromInt(0));
        assertEquals(Integer.MIN_VALUE, box.right(), "not 64: the first point only moved left");

        box.add(Fixed.fromInt(64), Fixed.fromInt(64));
        assertEquals(Fixed.fromInt(64), box.right());
    }

    @Test
    void clearEmptiesTheBoxForReuse() {
        BoundingBox box = new BoundingBox();
        box.add(Fixed.fromInt(5), Fixed.fromInt(5));
        box.clear();

        assertEquals(Integer.MIN_VALUE, box.top());
        assertEquals(Integer.MAX_VALUE, box.bottom());
        assertEquals(Integer.MAX_VALUE, box.left());
        assertEquals(Integer.MIN_VALUE, box.right());
    }

    @Test
    void canBeTheSquareOfAThing() {
        BoundingBox box = BoundingBox.around(100, 50, 16);
        assertEquals(84, box.left());
        assertEquals(116, box.right());
        assertEquals(34, box.bottom());
        assertEquals(66, box.top());
    }
}
