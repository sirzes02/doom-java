package doom.video;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("video")
class ScreenTest {

    /**
     * 2 pixels wide and 3 high, with its origin at its second column. The first column has a hole in the middle and the
     * second one is empty.
     */
    private static final int[] PATCH = {
        2, 0, 3, 0, 1, 0, 0, 0, // width, height, left, top
        16, 0, 0, 0, // where the first column starts
        27, 0, 0, 0, // where the second column starts
        0, 1, 0, 7, 0, // row 0: one pixel, of color 7
        2, 1, 0, 8, 0, // row 2: one pixel, of color 8
        0xff, // end of the first column
        0xff, // end of the second column
    };

    private static ByteBuffer patch(int... bytes) {
        ByteBuffer data = ByteBuffer.allocate(bytes.length).order(ByteOrder.LITTLE_ENDIAN);
        for (int value : bytes) {
            data.put((byte) value);
        }
        return data.flip();
    }

    private static boolean isEmpty(Screen screen) {
        for (int y = 0; y < Screen.HEIGHT; y++) {
            for (int x = 0; x < Screen.WIDTH; x++) {
                if (screen.pixel(x, y) != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    @Test
    void drawsAPatchAndLeavesItsHolesAlone() {
        Screen screen = new Screen();
        screen.drawPatch(11, 20, patch(PATCH));
        assertEquals(7, screen.pixel(10, 20));
        assertEquals(0, screen.pixel(10, 21));
        assertEquals(8, screen.pixel(10, 22));
        assertEquals(0, screen.pixel(11, 20));
    }

    @Test
    void colorsAbove127AreNotNegative() {
        int[] bytes = PATCH.clone();
        bytes[19] = 250; // the color of the first pixel
        Screen screen = new Screen();
        screen.drawPatch(11, 20, patch(bytes));
        assertEquals(250, screen.pixel(10, 20));
    }

    @Test
    void ignoresAPatchThatDoesNotFit() {
        Screen screen = new Screen();
        screen.drawPatch(0, 0, patch(PATCH)); // its first column would be at -1
        screen.drawPatch(Screen.WIDTH, 0, patch(PATCH));
        screen.drawPatch(1, Screen.HEIGHT - 2, patch(PATCH));
        assertTrue(isEmpty(screen));
    }

    @Test
    void rejectsADamagedPatch() {
        Screen screen = new Screen();
        int[] cut = Arrays.copyOf(PATCH, PATCH.length - 2); // without the end of its columns
        assertThrows(IllegalArgumentException.class, () -> screen.drawPatch(1, 0, patch(cut)));

        int[] tooLong = PATCH.clone();
        tooLong[16] = 200; // the first post starts below the screen
        assertThrows(IllegalArgumentException.class, () -> screen.drawPatch(1, 0, patch(tooLong)));
    }

    @Test
    void copiesItsPixelsRowByRow() {
        Screen screen = new Screen();
        screen.drawPatch(11, 20, patch(PATCH));
        byte[] pixels = new byte[Screen.WIDTH * Screen.HEIGHT];
        screen.copyTo(pixels);
        assertEquals(7, pixels[20 * Screen.WIDTH + 10]);
        assertEquals(8, pixels[22 * Screen.WIDTH + 10]);
    }

    @Test
    void copiesAnotherScreen() {
        Screen background = new Screen();
        background.drawPatch(11, 20, patch(PATCH));
        Screen screen = new Screen();
        screen.copyFrom(background);
        assertEquals(7, screen.pixel(10, 20));

        screen.drawPatch(101, 20, patch(PATCH));
        assertEquals(0, background.pixel(100, 20));
    }

    @Test
    void fillsAPieceOfAColumn() {
        Screen screen = new Screen();
        screen.fillColumn(7, 10, 12, 200);
        assertEquals(0, screen.pixel(7, 9));
        assertEquals(200, screen.pixel(7, 10));
        assertEquals(200, screen.pixel(7, 12));
        assertEquals(0, screen.pixel(7, 13));

        screen.fillColumn(7, 50, 49, 1); // nothing
        assertEquals(0, screen.pixel(7, 50));
    }
}
