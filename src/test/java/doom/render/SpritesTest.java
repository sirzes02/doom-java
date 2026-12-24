package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import doom.math.Angle;
import doom.math.Fixed;
import doom.play.MapObject;
import doom.play.ObjectKind;
import doom.play.Sector;
import doom.testsupport.TextureWad;
import doom.video.Screen;
import doom.wad.WadFile;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class SpritesTest {

    /** Lights from 0 to 255: light 255 is level 15, which never gets darker. */
    private static final Sector SECTOR = new Sector(0, Fixed.fromInt(128), "FLOOR", "CEILING", 255, 0, 0);

    /**
     * A picture of 8 columns and 16 rows, with the thing in the middle of its bottom edge. Each pixel is {@code color}
     * more the number of its column.
     */
    private static byte[] picture(int color) {
        String[] columns = new String[8];

        for (int x = 0; x < columns.length; x++) {
            columns[x] = String.valueOf((char) (color + x)).repeat(16);
        }

        return TextureWad.sprite(4, 16, columns);
    }

    /**
     * Those of a barrel, a lamp and a pillar are the same from everywhere, and the imp has a side for each direction.
     */
    private static Graphics graphics() {
        return Graphics.read(new WadFile(TextureWad.wad(
                List.of(),
                List.of(),
                Map.of(),
                Map.of(
                        "BAR1A0", picture(10),
                        "COLUA0", picture(50),
                        "ELECA0", picture(255),
                        "TROOA1", picture(100),
                        "TROOA2A8", picture(110),
                        "TROOA3A7", picture(120),
                        "TROOA4A6", picture(130),
                        "TROOA5", picture(140)))));
    }

    /** A thing standing on the floor, looking at an angle. */
    private static MapObject thing(ObjectKind kind, int x, int y, int angle, Sector sector) {
        return new MapObject(kind, Fixed.fromInt(x), Fixed.fromInt(y), 0, angle, sector);
    }

    /** What is seen from (0, 0) with the eyes at 16, looking east, of these things. */
    private static Screen look(Sector sector, MapObject... things) {
        View view = new View();
        view.setCamera(new Camera(0, 0, Fixed.fromInt(16), 0));
        Screen screen = new Screen();
        Sprites sprites = new Sprites(view, graphics(), screen);
        sprites.clear();
        sprites.addSector(sector, List.of(things));
        sprites.draw(List.of());
        return screen;
    }

    private static boolean isEmpty(Screen screen) {
        for (int y = 0; y < View.HEIGHT; y++) {
            for (int x = 0; x < View.WIDTH; x++) {
                if (screen.pixel(x, y) != 0) {
                    return false;
                }
            }
        }

        return true;
    }

    @Test
    void drawsAThingStandingOnTheFloor() {
        // At 64 units, 160 / 64 = 2.5 pixels each: 8 columns are 20, from 150 to 169, and 16 rows are 40. Its top is at
        // the eyes, at row 100. But the cosine of 0 in the table is a bit less than 1: the thing is a bit nearer, its
        // scale a bit more than 2.5, and its bottom edge passes the center of row 140
        Screen screen = look(SECTOR, thing(ObjectKind.BARREL, 64, 0, 0, SECTOR));
        assertEquals(10, screen.pixel(150, 100));
        assertEquals(17, screen.pixel(169, 139));
        // 10 columns of the screen are 4 of the picture, but 1 / 2.5 is rounded down: still the column 3
        assertEquals(13, screen.pixel(160, 120));
        assertEquals(0, screen.pixel(149, 120));
        assertEquals(0, screen.pixel(170, 120));
        assertEquals(0, screen.pixel(160, 99));
        assertEquals(13, screen.pixel(160, 140));
        assertEquals(0, screen.pixel(160, 141));
    }

    @Test
    void showsTheSideThatFacesTheCamera() {
        // Looking west, at the camera: its front
        assertEquals(
                100,
                look(SECTOR, thing(ObjectKind.TROOP, 64, 0, Angle.ANG180, SECTOR))
                        .pixel(150, 100));
        // Looking north, its right side; looking south, its left side, which is the right one flipped
        assertEquals(
                120,
                look(SECTOR, thing(ObjectKind.TROOP, 64, 0, Angle.ANG90, SECTOR))
                        .pixel(150, 100));
        Screen south = look(SECTOR, thing(ObjectKind.TROOP, 64, 0, Angle.ANG270, SECTOR));
        assertEquals(127, south.pixel(150, 100));
        assertEquals(120, south.pixel(169, 100));
    }

    @Test
    void drawsTheNearerOverTheFarther() {
        // The farther one, at 128, takes 10 columns from 155 and 20 rows. The nearer one goes first in the sector, so
        // without sorting it would be drawn first and covered
        Screen screen =
                look(SECTOR, thing(ObjectKind.MISC31, 128, 0, 0, SECTOR), thing(ObjectKind.BARREL, 64, 0, 0, SECTOR));
        assertEquals(13, screen.pixel(160, 110));
    }

    @Test
    void drawsNothingBehindTooNearOrFarToASide() {
        assertEquals(true, isEmpty(look(SECTOR, thing(ObjectKind.BARREL, -64, 0, 0, SECTOR))));
        assertEquals(true, isEmpty(look(SECTOR, thing(ObjectKind.BARREL, 2, 0, 0, SECTOR))));
        assertEquals(true, isEmpty(look(SECTOR, thing(ObjectKind.BARREL, 64, 300, 0, SECTOR))));
        // Of another sector, even if it is equal
        Sector other = new Sector(0, Fixed.fromInt(128), "FLOOR", "CEILING", 255, 0, 0);
        assertEquals(true, isEmpty(look(SECTOR, thing(ObjectKind.BARREL, 64, 0, 0, other))));
    }

    @Test
    void isDarkerWithLessLightAndFartherAway() {
        // Light 96 is level 6, from map 36: at 64 units the scale has 40 steps, 20 maps lighter, and at 128 only 10
        Sector dark = new Sector(0, Fixed.fromInt(128), "FLOOR", "CEILING", 96, 0, 0);
        assertEquals(16, look(dark, thing(ObjectKind.MISC48, 64, 0, 0, dark)).pixel(150, 100));
        assertEquals(26, look(dark, thing(ObjectKind.MISC48, 128, 0, 0, dark)).pixel(155, 100));
    }

    @Test
    void doesNotDrawTheThingsThatAreNotInTheirSector() {
        // The place where a teleport leads
        assertEquals(true, isEmpty(look(SECTOR, thing(ObjectKind.TELEPORTMAN, 64, 0, Angle.ANG180, SECTOR))));
    }
}
