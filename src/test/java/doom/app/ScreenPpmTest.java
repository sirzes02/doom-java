package doom.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import doom.video.Palette;
import doom.video.Screen;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("app")
class ScreenPpmTest {

    @Test
    void writesAHeaderAndTheColorOfEachPixel() {
        byte[] playpal = new byte[768];
        playpal[0] = 'R';
        playpal[1] = 'G';
        playpal[2] = 'B';
        byte[] image = ScreenPpm.write(new Screen(), Palette.read(ByteBuffer.wrap(playpal), 0));

        assertEquals("P6\n320 200\n255\nRGBRGB", new String(image, 0, 21, StandardCharsets.US_ASCII));
        assertEquals(15 + 320 * 200 * 3, image.length);
    }
}
