package doom.testsupport;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Builds a small WAD in memory for the tests: the real ones are copyrighted and stay out of the repository. */
public final class WadBuilder {

    private final List<String> names = new ArrayList<>();
    private final List<byte[]> contents = new ArrayList<>();

    /** Adds a lump whose data is the text, one byte per character. */
    public WadBuilder lump(String name, String data) {
        return lump(name, data.getBytes(StandardCharsets.US_ASCII));
    }

    /** Adds a lump. */
    public WadBuilder lump(String name, byte[] data) {
        names.add(name);
        contents.add(data.clone());
        return this;
    }

    /** The bytes of an IWAD: header, the data of every lump, then the directory. */
    public byte[] build() {
        int dataSize = contents.stream().mapToInt(data -> data.length).sum();
        int directory = 12 + dataSize;
        ByteBuffer wad = ByteBuffer.allocate(directory + 16 * names.size()).order(ByteOrder.LITTLE_ENDIAN);

        wad.put("IWAD".getBytes(StandardCharsets.US_ASCII));
        wad.putInt(names.size());
        wad.putInt(directory);
        contents.forEach(wad::put);

        int position = 12;
        for (int i = 0; i < names.size(); i++) {
            byte[] name = new byte[8];
            byte[] letters = names.get(i).getBytes(StandardCharsets.US_ASCII);
            System.arraycopy(letters, 0, name, 0, letters.length);
            wad.putInt(position);
            wad.putInt(contents.get(i).length);
            wad.put(name);
            position += contents.get(i).length;
        }
        return wad.array();
    }
}
