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

    /** A light that gives 100 more to each color. */
    private static ColorMap plus100() {
        byte[] colors = new byte[ColorMap.SIZE];

        for (int color = 0; color < colors.length; color++) {
            colors[color] = (byte) (color + 100);
        }

        return new ColorMap(colors);
    }

    @Test
    void stretchesAColumnOfATexture() {
        Screen screen = new Screen();
        // Twice as large, with its row 10 at the center of the screen
        Draw.column(screen, 7, 90, 120, new TexturedColumn(rows(), 0, Fixed.fromInt(10), Fixed.fromInt(2), plus100()));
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
        Draw.column(screen, 9, 100, 100, new TexturedColumn(rows(), 0, Fixed.fromInt(130), Fixed.FRAC_UNIT, plus100()));
        assertEquals(102, screen.pixel(9, 100));
    }

    @Test
    void drawsNothingIfTheFirstRowIsBelowTheLast() {
        Screen screen = new Screen();
        Draw.column(screen, 8, 100, 99, new TexturedColumn(rows(), 0, Fixed.fromInt(10), Fixed.FRAC_UNIT, plus100()));
        assertEquals(0, screen.pixel(8, 100));
    }
}
