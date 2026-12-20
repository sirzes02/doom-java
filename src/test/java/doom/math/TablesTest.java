package doom.math;

import static doom.math.Angle.ANG180;
import static doom.math.Angle.ANG45;
import static doom.math.Angle.ANG90;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("math")
class TablesTest {

    @Test
    void sineAndCosineReadTheOriginalTable() {
        assertEquals(25, Tables.sine(0), "not 0: the table is sampled half a step ahead");
        assertEquals(65535, Tables.sine(ANG90));
        assertEquals(-25, Tables.sine(ANG180));
        assertEquals(65535, Tables.cosine(0));
        assertEquals(-65535, Tables.cosine(ANG180));
    }

    @Test
    void cosineReachesTheEndOfTheTable() {
        assertEquals(65535, Tables.cosine(Angle.fromFine(8191)));
    }

    @Test
    void cosineIsTheSineAQuarterTurnAhead() {
        for (int fine = 0; fine < 6144; fine++) {
            int angle = Angle.fromFine(fine);
            assertEquals(Tables.sine(angle + ANG90), Tables.cosine(angle));
        }
    }

    @Test
    void cosineReadsTheExtraQuarterNotTheStartOfTheTable() {
        // From 270 degrees on, cosine reads past the first turn. That extra quarter repeats the start of the table,
        // except in 12 places where it was rounded the other way.
        assertEquals(3541, Tables.sine(Angle.fromFine(70)));
        assertEquals(3542, Tables.cosine(Angle.fromFine(6144 + 70)));
    }

    @Test
    void tangentCoversFromMinus90To90Degrees() {
        assertEquals(-170910304, Tables.tangent(-ANG90));
        assertEquals(25, Tables.tangent(0));
        assertEquals(170910304, Tables.tangent(Angle.fromFine(2047)));
    }

    @Test
    void tangentOf90DegreesIsOutsideTheTable() {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> Tables.tangent(ANG90));
    }

    @Test
    void slopeToAngleTurnsASlopeIntoAnAngle() {
        assertEquals(0, Tables.slopeToAngle(Fixed.fromInt(0), Fixed.fromInt(10)));
        assertEquals(ANG45, Tables.slopeToAngle(Fixed.fromInt(10), Fixed.fromInt(10)));
        assertEquals(316933408, Tables.slopeToAngle(Fixed.fromInt(5), Fixed.fromInt(10)), "26.57 degrees");
    }

    @Test
    void slopeToAngleAnswers45DegreesWhenTheRunIsAlmostZero() {
        assertEquals(ANG45, Tables.slopeToAngle(1, 511));
    }

    @Test
    void slopeDivTreatsItsArgumentsAsUnsigned() {
        // 0x10000000 << 3 is 0x80000000: negative as a signed int, but a huge unsigned number, so the slope saturates
        assertEquals(2048, Tables.slopeDiv(0x10000000, Fixed.fromInt(1)));
    }

    @Test
    void arcTangentReadsASlopeAlreadyDivided() {
        assertEquals(0, Tables.arcTangent(0));
        assertEquals(Angle.ANG45, Tables.arcTangent(Fixed.FRAC_UNIT));
    }
}
