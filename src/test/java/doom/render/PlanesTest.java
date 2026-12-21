package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import doom.math.Angle;
import doom.math.Fixed;
import doom.play.Sector;
import doom.testsupport.TextureWad;
import doom.video.Screen;
import doom.wad.WadFile;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class PlanesTest {

    /**
     * Two flats where each pixel is the number of its column or of its row, one of color 255 that the lights turn into
     * the number of their map, and a sky where each pixel is the sum of its column and its row.
     */
    private static Graphics graphics() {
        String[] sky = new String[64];

        for (int x = 0; x < sky.length; x++) {
            StringBuilder column = new StringBuilder();

            for (int y = 0; y < Texture.ROWS; y++) {
                column.append((char) (x + y));
            }

            sky[x] = column.toString();
        }

        byte[] columns = new byte[Flat.SIZE * Flat.SIZE];
        byte[] rows = new byte[Flat.SIZE * Flat.SIZE];

        for (int i = 0; i < columns.length; i++) {
            columns[i] = (byte) (i % Flat.SIZE);
            rows[i] = (byte) (i / Flat.SIZE);
        }

        return Graphics.read(new WadFile(TextureWad.wad(
                List.of(TextureWad.patch(sky)),
                List.of(
                        TextureWad.texture("FIRST", 64, 128, TextureWad.place(0, 0, 0)),
                        TextureWad.texture("SKY1", 64, 128, TextureWad.place(0, 0, 0))),
                Map.of("COLUMNS", columns, "ROWS", rows, "LIGHT", TextureWad.plainFlat(255)))));
    }

    /** A camera at x = 32.5 and y = 30.5 with the eyes at 40, its planes and the screen where they are drawn. */
    private static final class Scene {

        final View view = new View();
        final Screen screen = new Screen();
        final Planes planes = new Planes(view, graphics(), screen);

        Scene(int angle) {
            view.setCamera(new Camera(0x208000, 0x1e8000, Fixed.fromInt(40), angle));
            planes.clear();
        }

        /** Draws a floor at height 0 under row 110, in all the columns. */
        Screen floor(String picture, int light) {
            Plane plane = planes.check(planes.find(0, picture, light), 0, View.WIDTH - 1);

            for (int x = 0; x < View.WIDTH; x++) {
                plane.setRows(x, 110, View.HEIGHT - 1);
            }

            planes.draw();
            return screen;
        }
    }

    @Test
    void putsTogetherWhatIsEqual() {
        Planes planes = new Scene(0).planes;
        Plane floor = planes.find(0, "ROWS", 160);
        assertSame(floor, planes.find(0, "ROWS", 160));
        assertNotSame(floor, planes.find(Fixed.fromInt(8), "ROWS", 160));
        assertNotSame(floor, planes.find(0, "COLUMNS", 160));
        assertNotSame(floor, planes.find(0, "ROWS", 176));
        // All the skies are one
        assertSame(planes.find(0, Sector.SKY_FLAT, 0), planes.find(Fixed.fromInt(8), Sector.SKY_FLAT, 160));
    }

    @Test
    void makesAnotherOneIfTheColumnsHaveRows() {
        Planes planes = new Scene(0).planes;
        Plane floor = planes.find(0, "ROWS", 160);
        assertSame(floor, planes.check(floor, 10, 20));
        floor.setRows(15, 100, 99); // nothing
        assertSame(floor, planes.check(floor, 15, 30));
        floor.setRows(15, 100, 110);
        assertSame(floor, planes.check(floor, 16, 40));
        assertNotSame(floor, planes.check(floor, 5, 15));
    }

    @Test
    void putsEachPointOfAFloorInItsPlace() {
        // Row 140 is 40.5 pixels under the center: a floor 40 under the eyes is seen there at 40 * 160 / 40.5 = 158
        Screen east = new Scene(0).floor("COLUMNS", 255);
        assertEquals(62, east.pixel(160, 140)); // x = 32.5 + 158 = 190.5, and it is repeated every 64
        assertEquals(0, east.pixel(160, 109)); // there is no floor here

        // y = 30.5, and the rows of the flat go to the south: -30.5 + 64 = 33.5. The angle where the row starts is
        // rounded, and here that moves it a bit more than half a unit
        Screen rows = new Scene(0).floor("ROWS", 255);
        assertEquals(32, rows.pixel(160, 140));
        assertEquals(8, rows.pixel(200, 140)); // 40 pixels to the right, 39.5 units to the south

        Screen north = new Scene(Angle.ANG90).floor("ROWS", 255);
        assertEquals(3, north.pixel(160, 140)); // y = 30.5 + 158 = 188.5: -188.5 + 192
    }

    @Test
    void isDarkerFartherAway() {
        // Light 192 is level 12, which starts at map 12. The step of 158 units ends at 160, where a wall has scale 1:
        // 16 steps of scale, 8 maps lighter
        Screen screen = new Scene(0).floor("LIGHT", 192);
        assertEquals(4, screen.pixel(160, 140));
        assertEquals(10, screen.pixel(160, 110)); // at 610 units
    }

    @Test
    void drawsOnlyThePixelsOfThePlane() {
        // A ceiling with the shape of a diamond, its center at (60, 40). With light 0 it is map 31: never color 0
        Scene scene = new Scene(0);
        Plane plane = scene.planes.check(scene.planes.find(Fixed.fromInt(100), "LIGHT", 0), 50, 70);

        for (int i = 0; i <= 10; i++) {
            plane.setRows(50 + i, 40 - i, 40 + i);
            plane.setRows(70 - i, 40 - i, 40 + i);
        }

        scene.planes.draw();

        for (int y = 0; y < View.HEIGHT; y++) {
            for (int x = 0; x < View.WIDTH; x++) {
                boolean inside = Math.abs(x - 60) + Math.abs(y - 40) <= 10;
                assertEquals(inside, scene.screen.pixel(x, y) != 0, "at " + x + ", " + y);
            }
        }
    }

    @Test
    void drawsASkyThatOnlyMovesWhenTurning() {
        // Column 160 looks straight ahead. A turn has 1024 columns of the sky, so 5 << 22 moves it 5
        for (int turn : new int[] {0, 5}) {
            Scene scene = new Scene(turn << 22);
            Plane sky = scene.planes.check(scene.planes.find(Fixed.fromInt(100), Sector.SKY_FLAT, 0), 160, 161);
            sky.setRows(160, 0, 99);
            scene.planes.draw();
            assertEquals(50 + turn, scene.screen.pixel(160, 50)); // its column, and row 50: always the same size
            assertEquals(0, scene.screen.pixel(161, 50));
        }
    }
}
