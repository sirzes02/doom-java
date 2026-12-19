package doom.math;

import static doom.math.Angle.ANG180;
import static doom.math.Angle.ANG270;
import static doom.math.Angle.ANG45;
import static doom.math.Angle.ANG90;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("math")
class AngleTest {

    @Test
    void wrapsAroundAfterAFullTurn() {
        // A variable, not ANG270 + ANG180: Error Prone rejects constants that overflow (ConstantOverflow)
        int angle = ANG270;
        assertEquals(ANG90, angle + ANG180);
        assertEquals(ANG270 + ANG45, ANG45 - ANG90);
        assertEquals(ANG270, -ANG90);
    }

    @Test
    void convertsToFineAngles() {
        assertEquals(2048, Angle.toFine(ANG90));
        assertEquals(6144, Angle.toFine(ANG270)); // with >> it would be negative
        assertEquals(ANG180, Angle.fromFine(4096));
        assertEquals(0, Angle.fromFine(8192));
    }

    @Test
    void comparesAsUnsigned() {
        assertTrue(ANG180 < ANG90, "as signed ints, 180 degrees is negative");
        assertTrue(Angle.compare(ANG180, ANG90) > 0);
        assertTrue(Angle.compare(ANG45, ANG270) < 0);
        assertEquals(0, Angle.compare(ANG90, ANG90));
    }
}
