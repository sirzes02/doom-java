package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import doom.math.Fixed;
import doom.video.Screen;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class DrawTest {

    /** A texture of one column where each pixel is the number of its row. */
    private static Texture rows() {
        byte[] pixels = new byte[Texture.ROWS];

        for (int row = 0; row < pixels.length; row++) {
            pixels[row] = (byte) row;
        }

        return new Texture(1, Texture.ROWS, pixels);
    }

    /** A light that gives some more to each color. */
    private static ColorMap plus(int amount) {
        byte[] colors = new byte[ColorMap.SIZE];

        for (int color = 0; color < colors.length; color++) {
            colors[color] = (byte) (color + amount);
        }

        return new ColorMap(colors);
    }

    @Test
    void stretchesAColumnOfATexture() {
        Screen screen = new Screen();
        // Twice as large, with its row 10 at the center of the screen
        Draw.column(screen, 7, 90, 120, new TexturedColumn(rows(), 0, Fixed.fromInt(10), Fixed.fromInt(2), plus(100)));
        assertEquals(0, screen.pixel(7, 89));
        assertEquals(105, screen.pixel(7, 90));
        assertEquals(110, screen.pixel(7, 100));
        assertEquals(110, screen.pixel(7, 102)); // the step is a bit less than 1/2: 0xffffffff instead of 2 to the 32
        assertEquals(111, screen.pixel(7, 103));
        assertEquals(0, screen.pixel(7, 121));
        assertEquals(0, screen.pixel(8, 100));
    }

    @Test
    void repeatsTheTextureEvery128Rows() {
        Screen screen = new Screen();
        Draw.column(screen, 9, 100, 100, new TexturedColumn(rows(), 0, Fixed.fromInt(130), Fixed.FRAC_UNIT, plus(100)));
        assertEquals(102, screen.pixel(9, 100));
    }

    @Test
    void drawsNothingIfTheFirstRowIsBelowTheLast() {
        Screen screen = new Screen();
        Draw.column(screen, 8, 100, 99, new TexturedColumn(rows(), 0, Fixed.fromInt(10), Fixed.FRAC_UNIT, plus(100)));
        assertEquals(0, screen.pixel(8, 100));
    }

    @Test
    void goesThroughAFlatInAnyDirection() {
        // Each pixel is its column, and 100 more from row 32 on
        byte[] pixels = new byte[Flat.SIZE * Flat.SIZE];

        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = (byte) (i % Flat.SIZE + (i / Flat.SIZE >= 32 ? 100 : 0));
        }

        Screen screen = new Screen();
        // Half a column to the right and 2 rows up for each pixel, from column 62 and row 33
        Draw.span(
                screen,
                5,
                10,
                14,
                new TexturedSpan(
                        new Flat(pixels), 62 << 16, 33 << 16, Fixed.FRAC_UNIT / 2, Fixed.fromInt(-2), plus(1)));
        assertEquals(0, screen.pixel(9, 5));
        assertEquals(163, screen.pixel(10, 5)); // column 62, row 33
        assertEquals(63, screen.pixel(11, 5)); // 62.5 and 31
        assertEquals(64, screen.pixel(12, 5)); // 63 and 29
        assertEquals(1, screen.pixel(14, 5)); // 64 is 0 again: it is repeated
        assertEquals(0, screen.pixel(15, 5));
    }
}
