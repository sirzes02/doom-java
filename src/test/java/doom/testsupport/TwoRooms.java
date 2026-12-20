package doom.testsupport;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * A WAD with the map E1M1: two rooms of 64x64 side by side, joined by a step of 8. Only with the walls the tests need.
 *
 * <pre>
 *   1---2---4     line 0 goes from 0 to 1, line 1 from 2 to 3 (the step) and line 2 from 4 to 5
 *   | 0 | 1 |     the numbers inside are the sectors, and also the subsectors
 *   0---3---5
 * </pre>
 */
public final class TwoRooms {

    private String firstCeiling = "CEIL3_5";
    private String stepUpper = "-";
    private int secondCeiling = 72;

    public static byte[] wad() {
        return new TwoRooms().build();
    }

    /** The same, with nothing in the lump called {@code emptied}. */
    public static byte[] wad(String emptied) {
        return new TwoRooms().build(emptied);
    }

    /** The flat of the first room's ceiling: F_SKY1 puts it outdoors. */
    public TwoRooms firstCeiling(String flat) {
        firstCeiling = flat;
        return this;
    }

    /** The texture over the step, seen from the first room. With none, "-", nothing is drawn there. */
    public TwoRooms stepUpper(String texture) {
        stepUpper = texture;
        return this;
    }

    /** How high the second room's ceiling is, in map units: 0 closes it like a door. */
    public TwoRooms secondCeiling(int height) {
        secondCeiling = height;
        return this;
    }

    public byte[] build() {
        return build("");
    }

    /** The same, with nothing in the lump called {@code emptied}. */
    public byte[] build(String emptied) {
        Bytes things = new Bytes().shorts(32, 16, 90, 1, 7);
        Bytes lines = new Bytes()
                .shorts(0, 1, 1, 0, 0, 0, -1) // the wall of the first room
                .shorts(2, 3, 4, 0, 0, 1, 2) // the step, with two sides
                .shorts(4, 5, 1, 11, 5, 3, -1); // the wall of the second room, which ends the level
        Bytes sides = new Bytes()
                .shorts(0, 0)
                .name("-")
                .name("-")
                .name("STARTAN3")
                .shorts(0) // the first room
                .shorts(0, 0)
                .name(stepUpper)
                .name("STEP1")
                .name("-")
                .shorts(0) // the step
                .shorts(0, 0)
                .name("-")
                .name("-")
                .name("-")
                .shorts(1) // the step, from behind
                .shorts(16, -8)
                .name("-")
                .name("-")
                .name("BROWN1")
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
                .shorts(0, 128)
                .name("FLOOR4_8")
                .name(firstCeiling)
                .shorts(160, 0, 0)
                .shorts(8, secondCeiling)
                .name("NUKAGE1")
                .name("F_SKY1")
                .shorts(255, 7, 5);

        WadBuilder wad = new WadBuilder().lump("E1M1", "");
        add(wad, emptied, "THINGS", things);
        add(wad, emptied, "LINEDEFS", lines);
        add(wad, emptied, "SIDEDEFS", sides);
        add(wad, emptied, "VERTEXES", vertexes);
        add(wad, emptied, "SEGS", segs);
        add(wad, emptied, "SSECTORS", subSectors);
        add(wad, emptied, "NODES", nodes);
        add(wad, emptied, "SECTORS", sectors);
        return wad.build();
    }

    private static void add(WadBuilder wad, String emptied, String name, Bytes contents) {
        wad.lump(name, name.equals(emptied) ? new byte[0] : contents.toByteArray());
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
