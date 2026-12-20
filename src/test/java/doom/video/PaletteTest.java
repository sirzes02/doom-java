package doom.video;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.ByteBuffer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("video")
class PaletteTest {

    @Test
    void readsTheColorsOfThePaletteAskedFor() {
        byte[] playpal = new byte[768 * 2];
        playpal[768 + 3] = 10; // second palette, color 1
        playpal[768 + 4] = 20;
        playpal[768 + 5] = (byte) 200;

        Palette palette = Palette.read(ByteBuffer.wrap(playpal), 1);
        assertEquals(0x000000, palette.rgb(0));
        assertEquals(0x0a14c8, palette.rgb(1));
    }

    @Test
    void rejectsAPaletteThatIsNotThere() {
        ByteBuffer playpal = ByteBuffer.wrap(new byte[768 * 2]);
        assertThrows(IllegalArgumentException.class, () -> Palette.read(playpal, 2));
        assertThrows(IllegalArgumentException.class, () -> Palette.read(playpal, -1));
    }

    @Test
    void givesACopyOfItsColors() {
        byte[] playpal = new byte[768];
        playpal[3] = 1; // color 1, red
        Palette palette = Palette.read(ByteBuffer.wrap(playpal), 0);

        int[] rgbs = palette.rgbs();
        assertEquals(256, rgbs.length);
        assertEquals(0x010000, rgbs[1]);

        rgbs[1] = 0;
        assertEquals(0x010000, palette.rgb(1));
    }
}
