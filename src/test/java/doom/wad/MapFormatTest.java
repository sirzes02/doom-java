package doom.wad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.testsupport.WadBuilder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("wad")
class MapFormatTest {

    /** Little-endian bytes, as a lump of a WAD gives them. */
    private static ByteBuffer lump(int... bytes) {
        ByteBuffer data = ByteBuffer.allocate(bytes.length).order(ByteOrder.LITTLE_ENDIAN);
        for (int value : bytes) {
            data.put((byte) value);
        }
        return data.flip();
    }

    /** The shorts 0, 1, 2... so that the value of a field says where it is. */
    private static ByteBuffer countingShorts(int count) {
        ByteBuffer data = ByteBuffer.allocate(count * 2).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < count; i++) {
            data.putShort((short) i);
        }
        return data.flip();
    }

    /** A name as the WAD keeps it: 8 bytes, filled with zeros. */
    private static byte[] name(String text) {
        return Arrays.copyOf(text.getBytes(StandardCharsets.US_ASCII), 8);
    }

    @Test
    void findLumpCountsFromTheNameOfTheMap() {
        WadFile wad = new WadFile(new WadBuilder()
                .lump("E1M1", "")
                .lump("THINGS", "a")
                .lump("LINEDEFS", "bb")
                .lump("E1M2", "")
                .lump("THINGS", "ccc")
                .build());
        assertEquals(2, MapFormat.findLump(wad, "E1M1", MapLump.LINEDEFS).remaining());
        assertEquals(3, MapFormat.findLump(wad, "e1m2", MapLump.THINGS).remaining());
        assertThrows(IllegalArgumentException.class, () -> MapFormat.findLump(wad, "E1M3", MapLump.THINGS));
        assertThrows(IllegalArgumentException.class, () -> MapFormat.findLump(wad, "E1M2", MapLump.LINEDEFS));
    }

    @Test
    void readVertexesReadsPairsOfCoordinates() {
        List<MapVertex> vertexes = MapFormat.readVertexes(lump(0x40, 0x00, 0xfe, 0xff, 0x01, 0x00, 0x02, 0x00));
        assertEquals(List.of(new MapVertex(64, -2), new MapVertex(1, 2)), vertexes);
    }

    @Test
    void readLineDefsReadsEveryFieldOfALine() {
        List<MapLineDef> lines = MapFormat.readLineDefs(lump(
                0x01, 0x00, // start
                0x02, 0x00, // end
                0x04, 0x00, // flags
                0x0b, 0x00, // special
                0x07, 0x00, // tag
                0x05, 0x00, // front side
                0xff, 0xff)); // back side
        assertEquals(List.of(new MapLineDef(1, 2, 4, 11, 7, 5, -1)), lines);
        assertTrue(lines.get(0).isTwoSided());
    }

    @Test
    void anIncompleteRecordAtTheEndIsIgnored() {
        assertEquals(List.of(new MapVertex(1, 2)), MapFormat.readVertexes(lump(1, 0, 2, 0, 3)));
    }

    @Test
    void readThingsReadsEveryFieldOfAThing() {
        assertEquals(
                List.of(new MapThing(0, 1, 2, 3, 4), new MapThing(5, 6, 7, 8, 9)),
                MapFormat.readThings(countingShorts(10)));
    }

    @Test
    void readSegsReadsEveryFieldOfASeg() {
        assertEquals(
                List.of(new MapSeg(0, 1, 2, 3, 4, 5), new MapSeg(6, 7, 8, 9, 10, 11)),
                MapFormat.readSegs(countingShorts(12)));
    }

    @Test
    void readSubSectorsReadsHowManySegsAndTheFirstOne() {
        assertEquals(
                List.of(new MapSubSector(0, 1), new MapSubSector(2, 3)), MapFormat.readSubSectors(countingShorts(4)));
    }

    @Test
    void readNodesReadsEveryFieldOfANode() {
        List<MapNode> nodes = MapFormat.readNodes(countingShorts(28));
        assertEquals(new MapNode(0, 1, 2, 3, new MapBox(4, 5, 6, 7), new MapBox(8, 9, 10, 11), 12, 13), nodes.get(0));
        assertEquals(14, nodes.get(1).x());
    }

    @Test
    void theChildrenOfANodeHaveNoSign() {
        ByteBuffer data = countingShorts(14);
        data.putShort(24, (short) 0x8001);
        assertEquals(0x8001, MapFormat.readNodes(data).get(0).rightChild());
    }

    @Test
    void readSideDefsReadsNumbersAndNames() {
        ByteBuffer data = ByteBuffer.allocate(30).order(ByteOrder.LITTLE_ENDIAN);
        data.putShort((short) 16).putShort((short) -8);
        data.put(name("-")).put(name("STEP1")).put(name("STARTAN3"));
        data.putShort((short) 1);

        assertEquals(List.of(new MapSideDef(16, -8, "-", "STEP1", "STARTAN3", 1)), MapFormat.readSideDefs(data.flip()));
    }

    @Test
    void readSectorsReadsNumbersAndNames() {
        ByteBuffer data = ByteBuffer.allocate(26).order(ByteOrder.LITTLE_ENDIAN);
        data.putShort((short) 8).putShort((short) 72);
        data.put(name("NUKAGE1")).put(name("F_SKY1"));
        data.putShort((short) 255).putShort((short) 7).putShort((short) 5);

        assertEquals(List.of(new MapSector(8, 72, "NUKAGE1", "F_SKY1", 255, 7, 5)), MapFormat.readSectors(data.flip()));
    }
}
