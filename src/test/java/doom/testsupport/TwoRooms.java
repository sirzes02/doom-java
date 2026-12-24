package doom.testsupport;

import doom.render.Graphics;
import doom.render.Textures;
import doom.wad.WadFile;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * A WAD with the map E1M1: two rooms of 64x64 side by side, joined by a step of 8. Only with the walls the tests need.
 * Each method changes something of it, and {@link #build()} makes the WAD.
 *
 * <pre>
 *   1---2---4     line 0 goes from 0 to 1, line 1 from 2 to 3 (the step) and line 2 from 4 to 5
 *   | 0 | 1 |     the numbers inside are the sectors, and also the subsectors
 *   0---3---5
 * </pre>
 */
public final class TwoRooms {

    private String wall = "STARTAN3";
    private int wallTextureOffset;
    private int wallRowOffset;
    private int wallFlags;
    private int wallSpecial;
    private String stepUpper = "-";
    private String stepLower = "STEP1";
    private int stepFlags;
    private int firstCeilingHeight = 128;
    private String firstCeiling = "CEIL3_5";
    private int secondFloor = 8;
    private int secondCeiling = 72;
    private int firstLight = 160;
    private String farWall = "BROWN1";
    private int secondLight = 255;
    private String stepMiddle = "-";
    private final List<int[]> extraThings = new ArrayList<>();
    private int secondSpecial = 7;

    public static byte[] wad() {
        return new TwoRooms().build();
    }

    /** The same, with nothing in the lump called {@code emptied}. */
    public static byte[] wad(String emptied) {
        return new TwoRooms().build(emptied);
    }

    /** The textures of the map, as in {@link #graphics()}. */
    public static Textures textures() {
        return new Textures(new WadFile(graphicsWad()));
    }

    /**
     * The textures of the map, each of a single color so that tests know which one is drawn: STARTAN3 is 10, STEP1 20,
     * BROWN1 30 and DOOR 40. In COLUMNS each pixel is the number of its column, and in ROWS, 72 tall, of its row. LIGHT
     * is of color 255, which the lights of TextureWad.colorMap() turn into the number of their map. FIRST is never
     * drawn, like the first texture of any WAD. SKY1 is 50, and the flats FLOOR4_8 60, CEIL3_5 70 and FLAT14 80.
     * GRATING, 32 tall, has 8 rows of color 90, a hole of 16 and 8 rows of color 91.
     */
    public static Graphics graphics() {
        return Graphics.read(new WadFile(graphicsWad()));
    }

    private static byte[] graphicsWad() {
        String[] columns = new String[64];

        for (int i = 0; i < columns.length; i++) {
            columns[i] = String.valueOf((char) i).repeat(128);
        }

        StringBuilder rows = new StringBuilder();

        for (int i = 0; i < 128; i++) {
            rows.append((char) i);
        }

        String[] rowColumns = new String[64];
        Arrays.fill(rowColumns, rows.toString());

        // 8 rows of color 90, a hole of 16 and 8 rows of color 91
        String[] grating = new String[64];
        Arrays.fill(grating, "Z".repeat(8) + ".".repeat(16) + "[".repeat(8));

        return TextureWad.wad(
                List.of(
                        plain(10),
                        plain(20),
                        plain(30),
                        plain(40),
                        TextureWad.patch(columns),
                        TextureWad.patch(rowColumns),
                        plain(255),
                        plain(50),
                        TextureWad.patchWithHoles('.', grating)),
                List.of(
                        TextureWad.texture("FIRST", 64, 128, TextureWad.place(0, 0, 0)),
                        TextureWad.texture("STARTAN3", 64, 128, TextureWad.place(0, 0, 0)),
                        TextureWad.texture("STEP1", 64, 128, TextureWad.place(1, 0, 0)),
                        TextureWad.texture("BROWN1", 64, 128, TextureWad.place(2, 0, 0)),
                        TextureWad.texture("DOOR", 64, 128, TextureWad.place(3, 0, 0)),
                        TextureWad.texture("COLUMNS", 64, 128, TextureWad.place(4, 0, 0)),
                        TextureWad.texture("ROWS", 64, 72, TextureWad.place(5, 0, 0)),
                        TextureWad.texture("LIGHT", 64, 128, TextureWad.place(6, 0, 0)),
                        TextureWad.texture("SKY1", 64, 128, TextureWad.place(7, 0, 0)),
                        TextureWad.texture("GRATING", 64, 32, TextureWad.place(8, 0, 0))),
                Map.of(
                        "FLOOR4_8",
                        TextureWad.plainFlat(60),
                        "CEIL3_5",
                        TextureWad.plainFlat(70),
                        "FLAT14",
                        TextureWad.plainFlat(80)),
                Map.of("BAR1A0", barrel(), "PLAYA0", barrel()));
    }

    /** A sprite of 16x32 of color 100, with the thing in the middle of its bottom edge. */
    private static byte[] barrel() {
        String[] columns = new String[16];
        Arrays.fill(columns, "d".repeat(32));
        return TextureWad.sprite(8, 32, columns);
    }

    /** A patch of 64x128 of a single color. */
    private static byte[] plain(int color) {
        String[] columns = new String[64];
        Arrays.fill(columns, String.valueOf((char) color).repeat(128));
        return TextureWad.patch(columns);
    }

    /** The texture of the first room's west wall. */
    public TwoRooms wall(String texture) {
        wall = texture;
        return this;
    }

    /** How far its texture is moved to the left and up, in map units. */
    public TwoRooms wallOffsets(int textureOffset, int rowOffset) {
        wallTextureOffset = textureOffset;
        wallRowOffset = rowOffset;
        return this;
    }

    /** More flags for the line of that wall, such as MapLineDef.LOWER_UNPEGGED. */
    public TwoRooms wallFlags(int flags) {
        wallFlags = flags;
        return this;
    }

    /** What the line of that wall does: 48 makes it scroll. */
    public TwoRooms wallSpecial(int special) {
        wallSpecial = special;
        return this;
    }

    /** The texture over the step, seen from the first room. With none, "-", nothing is drawn there. */
    public TwoRooms stepUpper(String texture) {
        stepUpper = texture;
        return this;
    }

    /** The texture of the step, seen from the first room. */
    public TwoRooms stepLower(String texture) {
        stepLower = texture;
        return this;
    }

    /** The texture in the middle of the step, seen from the first room: a grating, for example. */
    public TwoRooms stepMiddle(String texture) {
        stepMiddle = texture;
        return this;
    }

    /** More flags for the line of the step, which is always two sided. */
    public TwoRooms stepFlags(int flags) {
        stepFlags = flags;
        return this;
    }

    /** How high the first room's ceiling is, in map units. */
    public TwoRooms firstCeilingHeight(int height) {
        firstCeilingHeight = height;
        return this;
    }

    /** The flat of the first room's ceiling: F_SKY1 puts it outdoors. */
    public TwoRooms firstCeiling(String flat) {
        firstCeiling = flat;
        return this;
    }

    /** How high the second room's floor is, in map units. */
    public TwoRooms secondFloor(int height) {
        secondFloor = height;
        return this;
    }

    /** How high the second room's ceiling is, in map units: 0 closes it like a door. */
    public TwoRooms secondCeiling(int height) {
        secondCeiling = height;
        return this;
    }

    /** The light of the first room, from 0 to 255. */
    public TwoRooms firstLight(int light) {
        firstLight = light;
        return this;
    }

    /** The texture of the second room's east wall. */
    public TwoRooms farWall(String texture) {
        farWall = texture;
        return this;
    }

    /** The light of the second room, from 0 to 255. */
    public TwoRooms secondLight(int light) {
        secondLight = light;
        return this;
    }

    /** What the second room does: blink, hurt... */
    public TwoRooms secondSpecial(int special) {
        secondSpecial = special;
        return this;
    }

    public byte[] build() {
        return build("");
    }

    /** The same, with nothing in the lump called {@code emptied}. */
    public byte[] build(String emptied) {
        Bytes things = new Bytes().shorts(32, 16, 90, 1, 7);

        for (int[] thing : extraThings) {
            things.shorts(thing);
        }

        Bytes lines = new Bytes()
                .shorts(0, 1, 1 | wallFlags, wallSpecial, 0, 0, -1) // the wall of the first room
                .shorts(2, 3, 4 | stepFlags, 0, 0, 1, 2) // the step, with two sides
                .shorts(4, 5, 1, 11, 5, 3, -1); // the wall of the second room, which ends the level
        Bytes sides = new Bytes()
                .shorts(wallTextureOffset, wallRowOffset)
                .name("-")
                .name("-")
                .name(wall)
                .shorts(0) // the first room
                .shorts(0, 0)
                .name(stepUpper)
                .name(stepLower)
                .name(stepMiddle)
                .shorts(0) // the step
                .shorts(0, 0)
                .name("-")
                .name("-")
                .name("-")
                .shorts(1) // the step, from behind
                .shorts(16, -8)
                .name("-")
                .name("-")
                .name(farWall)
                .shorts(1); // the second room
        Bytes vertexes = new Bytes().shorts(0, 0, 0, 64, 64, 64, 64, 0, 128, 64, 128, 0);
        Bytes segs = new Bytes()
                .shorts(0, 1, 0x4000, 0, 0, 0)
                .shorts(2, 3, -0x4000, 1, 0, 0)
                .shorts(3, 2, 0x4000, 1, 1, 0)
                .shorts(4, 5, -0x4000, 2, 0, 0);
        Bytes subSectors = new Bytes().shorts(2, 0, 2, 2);
        // Along x = 64, towards the north: subsector 1 on its right and 0 on its left
        Bytes nodes = new Bytes().shorts(64, 0, 0, 64, 64, 0, 64, 128, 64, 0, 0, 64, 0x8001, 0x8000);
        Bytes sectors = new Bytes()
                .shorts(0, firstCeilingHeight)
                .name("FLOOR4_8")
                .name(firstCeiling)
                .shorts(firstLight, 0, 0)
                .shorts(secondFloor, secondCeiling)
                .name("FLAT14")
                .name("F_SKY1")
                .shorts(secondLight, secondSpecial, 5);

        // From (-8, -8), 2 columns and 1 row. Each list starts with a 0 and ends with a -1
        Bytes blockMap =
                new Bytes().shorts(-8, -8, 2, 1, 6, 10).shorts(0, 0, 1, -1).shorts(0, 2, -1);
        WadBuilder wad = new WadBuilder().lump("E1M1", "");
        add(wad, emptied, "THINGS", things);
        add(wad, emptied, "LINEDEFS", lines);
        add(wad, emptied, "SIDEDEFS", sides);
        add(wad, emptied, "VERTEXES", vertexes);
        add(wad, emptied, "SEGS", segs);
        add(wad, emptied, "SSECTORS", subSectors);
        add(wad, emptied, "NODES", nodes);
        add(wad, emptied, "SECTORS", sectors);
        add(wad, emptied, "REJECT", new Bytes());
        add(wad, emptied, "BLOCKMAP", blockMap);
        return wad.build();
    }

    private static void add(WadBuilder wad, String emptied, String name, Bytes contents) {
        wad.lump(name, name.equals(emptied) ? new byte[0] : contents.toByteArray());
    }

    /** One more thing on the map, as in THINGS: where it is, where it looks, what it is and its options. */
    public TwoRooms thing(int x, int y, int angle, int type, int options) {
        extraThings.add(new int[] {x, y, angle, type, options});
        return this;
    }

    /** The contents of a lump: little-endian shorts and names of 8 characters, one after the other. */
    private static final class Bytes {

        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        Bytes shorts(int... values) {
            for (int value : values) {
                bytes.write(value);
                bytes.write(value >> 8);
            }
            return this;
        }

        Bytes name(String text) {
            byte[] letters = text.getBytes(StandardCharsets.US_ASCII);
            bytes.write(letters, 0, letters.length);
            for (int i = letters.length; i < 8; i++) {
                bytes.write(0);
            }
            return this;
        }

        byte[] toByteArray() {
            return bytes.toByteArray();
        }
    }
}
