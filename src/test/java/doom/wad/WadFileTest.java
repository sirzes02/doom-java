package doom.wad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import doom.testsupport.WadBuilder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ReadOnlyBufferException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("wad")
class WadFileTest {

    @Test
    void readsTheDirectory() {
        WadFile wad = new WadFile(
                new WadBuilder().lump("E1M1", "").lump("VERTEXES", "abcd").build());
        assertEquals(List.of(new Lump("E1M1", 12, 0), new Lump("VERTEXES", 12, 4)), wad.lumps());
    }

    @Test
    void givesTheContentsOfALump() {
        WadFile wad = new WadFile(
                new WadBuilder().lump("FIRST", "ab").lump("SECOND", "cd").build());
        ByteBuffer data = wad.data(wad.lumps().get(1));
        assertEquals(2, data.remaining());
        assertEquals('c', data.get(0));
        assertEquals('d', data.get(1));
    }

    @Test
    void theContentsAreLittleEndianAndReadOnly() {
        WadFile wad = new WadFile(
                new WadBuilder().lump("NUMBER", new byte[] {0x34, 0x12}).build());
        ByteBuffer data = wad.data(wad.lumps().get(0));
        assertEquals(ByteOrder.LITTLE_ENDIAN, data.order());
        assertEquals(0x1234, data.getShort(0));
        assertThrows(ReadOnlyBufferException.class, () -> data.put(0, (byte) 0));
    }

    @Test
    void findsTheLastLumpWithANameInAnyCase() {
        WadFile wad = new WadFile(new WadBuilder()
                .lump("PLAYPAL", "old")
                .lump("DEMO1", "")
                .lump("PLAYPAL", "new")
                .build());
        assertEquals(OptionalInt.of(2), wad.find("playpal"));
        assertEquals(OptionalInt.of(1), wad.find("DEMO1"));
        assertEquals(OptionalInt.empty(), wad.find("DEMO"));
    }

    @Test
    void givesTheContentsOfALumpByName() {
        WadFile wad = new WadFile(
                new WadBuilder().lump("PLAYPAL", "old").lump("PLAYPAL", "new").build());
        assertEquals('n', wad.data("playpal").get(0));
        assertThrows(IllegalArgumentException.class, () -> wad.data("COLORMAP"));
    }

    @Test
    void onlyTheFirst8LettersOfANameCount() {
        WadFile wad = new WadFile(
                new WadBuilder().lump("SKY1", "").lump("VERTEXES", "").build());
        assertEquals(OptionalInt.of(1), wad.find("VERTEXESXYZ"));
    }

    @Test
    void rejectsFilesThatAreNotAWad() {
        assertThrows(IllegalArgumentException.class, () -> new WadFile(new byte[0]));

        byte[] bytes = new WadBuilder().build();
        bytes[0] = 'X';
        assertThrows(IllegalArgumentException.class, () -> new WadFile(bytes));

        assertThrows(NoSuchFileException.class, () -> WadFile.open(Path.of("does-not-exist.wad")));
    }

    @Test
    void rejectsADamagedWad() {
        byte[] bytes = new WadBuilder().lump("DEMO1", "abcd").build();

        byte[] cut = Arrays.copyOf(bytes, bytes.length - 1); // the directory does not fit
        assertThrows(IllegalArgumentException.class, () -> new WadFile(cut));

        bytes[20] = (byte) 0xff; // the size of DEMO1
        assertThrows(IllegalArgumentException.class, () -> new WadFile(bytes));
    }
}
