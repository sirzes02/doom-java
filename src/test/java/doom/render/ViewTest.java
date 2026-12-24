package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.math.Angle;
import doom.math.Fixed;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class ViewTest {

    private static int at(int value) {
        return Fixed.fromInt(value);
    }

    private static View lookingFrom(int x, int y) {
        View view = new View();
        view.setCamera(new Camera(at(x), at(y), 0, 0));
        return view;
    }

    /** The table has steps, so the angles can be off by a little: here, less than a tenth of a degree. */
    private static void assertNear(int expected, int actual) {
        int difference = expected - actual;
        assertTrue(
                Angle.compare(difference, 0x120000) < 0 || Angle.compare(-difference, 0x120000) < 0,
                () -> Integer.toHexString(actual) + " is not near " + Integer.toHexString(expected));
    }

    @Test
    void findsTheDirectionOfAPointInThe8OctantsOfTheTurn() {
        View view = lookingFrom(100, 50);
        assertEquals(0, view.angleTo(at(100), at(50)));
        assertNear(0, view.angleTo(at(200), at(50)));
        assertNear(Angle.ANG45, view.angleTo(at(200), at(150)));
        assertNear(Angle.ANG90, view.angleTo(at(100), at(150)));
        assertNear(Angle.ANG90 + Angle.ANG45, view.angleTo(at(0), at(150)));
        assertNear(Angle.ANG180, view.angleTo(at(0), at(50)));
        assertNear(Angle.ANG180 + Angle.ANG45, view.angleTo(at(0), at(-50)));
        assertNear(Angle.ANG270, view.angleTo(at(100), at(-50)));
        assertNear(-Angle.ANG45, view.angleTo(at(200), at(-50)));

        // Between those, one point in each octant: 30 degrees from the nearest axis is a slope of 0.577
        int angle30 = 0x15555555;
        assertNear(angle30, view.angleTo(at(1100), at(627)));
        assertNear(Angle.ANG90 - angle30, view.angleTo(at(677), at(1050)));
        assertNear(Angle.ANG90 + angle30, view.angleTo(at(-477), at(1050)));
        assertNear(Angle.ANG180 - angle30, view.angleTo(at(-900), at(627)));
        assertNear(Angle.ANG180 + angle30, view.angleTo(at(-900), at(-527)));
        assertNear(Angle.ANG270 - angle30, view.angleTo(at(-477), at(-950)));
        assertNear(Angle.ANG270 + angle30, view.angleTo(at(677), at(-950)));
        assertNear(-angle30, view.angleTo(at(1100), at(-527)));
    }

    @Test
    void measuresDistancesWithoutASquareRoot() {
        View view = lookingFrom(100, 50);
        assertEquals(0, view.distanceTo(at(100), at(50)));
        assertEquals(64, Fixed.toInt(view.distanceTo(at(164), at(50))));
        int diagonal = Fixed.toInt(view.distanceTo(at(400), at(450))); // 300 and 400: exactly 500
        assertTrue(Math.abs(diagonal - 500) <= 1, () -> "the diagonal is " + diagonal);
    }

    @Test
    void puts90DegreesAcrossTheScreen() {
        View view = new View();
        assertEquals(View.CENTER_X, view.columnAt(0));
        assertEquals(0, view.columnAt(Angle.ANG45 + Angle.fromFine(8)));
        assertEquals(0, view.columnAt(Angle.ANG90 - Angle.fromFine(1)));
        assertEquals(View.WIDTH, view.columnAt(-Angle.ANG45 - Angle.fromFine(8)));
        assertEquals(View.WIDTH, view.columnAt(-Angle.ANG90));
        assertNear(Angle.ANG45, view.angleOf(0));
        assertNear(0, view.angleOf(View.CENTER_X));
        assertNear(-Angle.ANG45, view.angleOf(View.WIDTH));
    }

    @Test
    void cutsTheColumnsBetweenTwoDirectionsAtTheEdgesOfTheScreen() {
        View view = lookingFrom(0, 0);
        int angle30 = 0x15555555;
        // 160 * tan(30) = 92 columns to each side of the center
        assertEquals(Optional.of(new ColumnRange(68, 252)), view.columnsBetween(angle30, -angle30));
        assertEquals(Optional.of(new ColumnRange(0, 159)), view.columnsBetween(Angle.ANG90, 0));
        assertEquals(Optional.of(new ColumnRange(160, 319)), view.columnsBetween(0, -Angle.ANG90));

        assertEquals(Optional.empty(), view.columnsBetween(Angle.ANG90 + angle30, Angle.ANG90)); // to the left
        assertEquals(Optional.empty(), view.columnsBetween(-Angle.ANG90, -Angle.ANG90 - angle30)); // to the right
        assertEquals(Optional.empty(), view.columnsBetween(1, 0)); // between two columns
    }
}
