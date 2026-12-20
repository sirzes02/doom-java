package doom.app;

import doom.video.Palette;
import doom.video.Screen;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * The screen as a PPM image: a short text header and 3 bytes per pixel, red, green and blue. Not in the original: it
 * lets us see the screen before there is a window. macOS Preview opens it.
 */
public final class ScreenPpm {

    private ScreenPpm() {}

    public static byte[] write(Screen screen, Palette palette) {
        ByteArrayOutputStream image = new ByteArrayOutputStream();
        image.writeBytes(("P6\n" + Screen.WIDTH + " " + Screen.HEIGHT + "\n255\n").getBytes(StandardCharsets.US_ASCII));

        for (int y = 0; y < Screen.HEIGHT; y++) {
            for (int x = 0; x < Screen.WIDTH; x++) {
                int rgb = palette.rgb(screen.pixel(x, y));
                image.write(rgb >> 16);
                image.write(rgb >> 8);
                image.write(rgb);
            }
        }

        return image.toByteArray();
    }
}
