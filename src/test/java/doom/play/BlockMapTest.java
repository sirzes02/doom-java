package doom.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import doom.math.Fixed;
import doom.testsupport.TwoRooms;
import doom.wad.WadFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("play")
class BlockMapTest {

    private final Level level = MapLoader.load(new WadFile(TwoRooms.wad()), "E1M1");

    private BlockMap read(int... numbers) {
        ByteBuffer data = ByteBuffer.allocate(numbers.length * 2).order(ByteOrder.LITTLE_ENDIAN);

        for (int number : numbers) {
            data.putShort((short) number);
        }

        return new BlockMap(data, level.lines());
    }

    @Test
    void knowsTheBlockOfAPoint() {
        BlockMap blocks = level.blockMap(); // it starts at -8, so the second block starts at 120
        assertEquals(0, blocks.columnOf(Fixed.fromInt(119)));
        assertEquals(1, blocks.columnOf(Fixed.fromInt(120)));
        assertEquals(-1, blocks.columnOf(Fixed.fromInt(-9)));
        assertEquals(0, blocks.rowOf(0));
    }

    @Test
    void knowsTheLinesOfEachBlock() {
        BlockMap blocks = level.blockMap();
        List<Line> lines = level.lines();
        // The 0 at the start of each list is also the line 0
        assertEquals(List.of(lines.get(0), lines.get(0), lines.get(1)), blocks.linesAt(0, 0));
        assertEquals(List.of(lines.get(0), lines.get(2)), blocks.linesAt(1, 0));

        assertEquals(List.of(), blocks.linesAt(-1, 0));
        assertEquals(List.of(), blocks.linesAt(2, 0));
        assertEquals(List.of(), blocks.linesAt(0, -1));
        assertEquals(List.of(), blocks.linesAt(0, 1));
    }

    @Test
    void rejectsADamagedLump() {
        assertEquals(1, read(0, 0, 1, 1, 5, 0, -1).linesAt(0, 0).size());
        assertThrows(IllegalArgumentException.class, this::read);
        assertThrows(IllegalArgumentException.class, () -> read(0, 0, 1, 1, 5, 0)); // a list without an end
        assertThrows(IllegalArgumentException.class, () -> read(0, 0, 1, 1, 5, 0, 3, -1)); // there is no line 3
    }
}
