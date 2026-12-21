package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import doom.math.Fixed;
import doom.testsupport.TextureWad;
import doom.testsupport.WadBuilder;
import doom.wad.WadFile;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class LightsTest {

    private static Lights lights() {
        return new Lights(new WadFile(
                new WadBuilder().lump("COLORMAP", TextureWad.colorMap()).build()));
    }

    /** The number of the map used: 0 is the lightest. */
    private static int mapOf(Lights lights, int light, int scale) {
        return lights.forWall(light, scale).apply(255);
    }

    @Test
    void getDarkerWithTheLightOfTheSectorAndTheDistance() {
        Lights lights = lights();
        assertEquals(7, lights.forWall(0, 0).apply(7));

        assertEquals(0, mapOf(lights, 15, 0));
        assertEquals(12, mapOf(lights, 12, 0));
        assertEquals(4, mapOf(lights, 12, Fixed.fromInt(1))); // 16 steps: 8 maps lighter
        assertEquals(0, mapOf(lights, 12, Fixed.fromInt(2)));

        // The closest is 47 steps: 23 maps
        assertEquals(5, mapOf(lights, 8, Fixed.fromInt(3)));
        assertEquals(5, mapOf(lights, 8, Fixed.fromInt(64)));

        assertEquals(31, mapOf(lights, 0, 0));
        assertEquals(31, mapOf(lights, -1, 0));
        assertEquals(0, mapOf(lights, 16, 0));
    }

    @Test
    void needsItsLump() {
        assertThrows(IllegalArgumentException.class, () -> new Lights(new WadFile(new WadBuilder().build())));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Lights(
                        new WadFile(new WadBuilder().lump("COLORMAP", "short").build())));
    }

    @Test
    void getDarkerOnAFloorThatIsFartherAway() {
        Lights lights = lights();
        // Light 8 starts at map 28
        assertEquals(0, lights.forPlane(8, 0).apply(255));
        assertEquals(17, lights.forPlane(8, Fixed.fromInt(100)).apply(255)); // up to 112: scale 160 / 112, 22 steps
        assertEquals(17, lights.forPlane(8, Fixed.fromInt(111)).apply(255));
        assertEquals(18, lights.forPlane(8, Fixed.fromInt(112)).apply(255)); // up to 128: 20 steps
        assertEquals(28, lights.forPlane(8, Fixed.fromInt(3000)).apply(255));
        assertEquals(28, lights.forPlane(8, -1).apply(255)); // one that did not fit
        assertEquals(0, lights.full().apply(255));
    }
}
