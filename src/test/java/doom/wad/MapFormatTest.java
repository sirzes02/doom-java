package doom.wad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.testsupport.WadBuilder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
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
}
