package doom.math;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.SplittableRandom;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("math")
class FixedTest {

    private static final int HALF = 0x8000;

    @Test
    void keepsTheIntegerInTheHigh16Bits() {
        assertEquals(65536, Fixed.fromInt(1));
        assertEquals(-131072, Fixed.fromInt(-2));
        assertEquals(0x18000, Fixed.fromInt(1) + HALF);
    }

    @Test
    void toIntRoundsDown() {
        assertEquals(1, Fixed.toInt(Fixed.fromInt(1) + HALF));
        assertEquals(-2, Fixed.toInt(-Fixed.fromInt(1) - HALF));
    }

    @Test
    void multiplies() {
        assertEquals(Fixed.fromInt(1) + HALF, Fixed.mul(Fixed.fromInt(3), HALF));
        assertEquals(Fixed.fromInt(-12), Fixed.mul(Fixed.fromInt(-3), Fixed.fromInt(4)));
    }

    @Test
    void divides() {
        assertEquals(HALF, Fixed.div(Fixed.fromInt(1), Fixed.fromInt(2)));
        assertEquals(21845, Fixed.div(Fixed.fromInt(1), Fixed.fromInt(3)));
        assertEquals(-21845, Fixed.div(Fixed.fromInt(-1), Fixed.fromInt(3)));
    }

    @Test
    void divisionSaturatesInsteadOfOverflowing() {
        assertEquals(Integer.MAX_VALUE, Fixed.div(Fixed.fromInt(1), 0));
        assertEquals(Integer.MIN_VALUE, Fixed.div(Fixed.fromInt(-1), 0));
        assertEquals(Integer.MAX_VALUE, Fixed.div(Fixed.fromInt(20000), Fixed.fromInt(1)));
        assertEquals(Integer.MIN_VALUE, Fixed.div(Integer.MIN_VALUE, Fixed.fromInt(1)));
    }

    @Test
    void divisionMatchesTheOriginalDoubleVersion() {
        SplittableRandom random = new SplittableRandom(1993);
        int checked = 0;
        while (checked < 100_000) {
            int a = random.nextInt();
            int b = random.nextInt() >> random.nextInt(32);
            if ((Math.abs((long) a) >> 14) >= Math.abs((long) b)) {
                continue;
            }
            // FixedDiv2, as id Software wrote it
            int original = (int) ((double) a / (double) b * Fixed.FRAC_UNIT);
            assertEquals(original, Fixed.div(a, b), () -> a + " / " + b);
            checked++;
        }
    }
}
