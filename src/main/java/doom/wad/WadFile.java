// Ported from linuxdoom-1.10/w_wad.h and w_wad.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;

/**
 * A WAD file, whole in memory: the game's data, split into lumps that are found by name.
 *
 * <p>The original read each lump from disk when it was needed and freed it when memory ran out (z_zone.c). The largest
 * WADs of the time are small today, and the garbage collector frees what nobody uses.
 */
public final class WadFile {

    /** wadinfo_t: 4 letters, the number of lumps and the position of the directory. */
    private static final int HEADER_SIZE = 12;

    /** filelump_t: position, size and name. */
    private static final int ENTRY_SIZE = 16;

    private static final int NAME_SIZE = 8;

    private final ByteBuffer bytes;
    private final List<Lump> lumps;

    /** Reads a WAD from disk; IOException if the file cannot be read, IllegalArgumentException if it is no WAD. */
    public static WadFile open(Path path) throws IOException {
        return new WadFile(Files.readAllBytes(path));
    }

    /** Reads a WAD from its bytes, without copying them. IllegalArgumentException if it is no WAD or is damaged. */
    public WadFile(byte[] file) {
        // Read-only, so no one can change the data through data(); then little-endian, as WADs are stored (m_swap.h).
        // In this order: asReadOnlyBuffer(), like slice(), gives a new buffer that is big-endian again.
        bytes = ByteBuffer.wrap(file).asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);

        if (file.length < HEADER_SIZE) {
            throw new IllegalArgumentException("not a WAD: too short");
        }

        String identification = readName(0, 4);

        if (!identification.equals("IWAD") && !identification.equals("PWAD")) {
            throw new IllegalArgumentException("not a WAD: it does not start with IWAD or PWAD");
        }

        int count = bytes.getInt(4);
        int directory = bytes.getInt(8);

        if (!isInside(directory, (long) count * ENTRY_SIZE)) {
            throw new IllegalArgumentException("damaged WAD: the directory is outside the file");
        }

        List<Lump> found = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            int entry = directory + i * ENTRY_SIZE;
            Lump lump = new Lump(readName(entry + 8, NAME_SIZE), bytes.getInt(entry), bytes.getInt(entry + 4));

            if (!isInside(lump.position(), lump.size())) {
                throw new IllegalArgumentException("damaged WAD: lump " + lump.name() + " is outside the file");
            }

            found.add(lump);
        }

        lumps = List.copyOf(found);
    }

    /** The directory, in the order of the file. */
    public List<Lump> lumps() {
        return lumps;
    }

    /** The index of the last lump with that name, in upper or lower case (W_CheckNumForName). */
    public OptionalInt find(String name) {
        // Names are stored in upper case, and only 8 characters count
        String wanted = name.substring(0, Math.min(name.length(), NAME_SIZE)).toUpperCase(Locale.ROOT);

        // Backwards: when a name is repeated, the last one wins, so a PWAD can replace what the IWAD has
        for (int i = lumps.size() - 1; i >= 0; i--) {
            if (lumps.get(i).name().equals(wanted)) {
                return OptionalInt.of(i);
            }
        }

        return OptionalInt.empty();
    }

    /** The contents of the last lump with that name (W_CacheLumpName). IllegalArgumentException if there is none. */
    public ByteBuffer data(String name) {
        int index = find(name).orElseThrow(() -> new IllegalArgumentException("lump not found: " + name));
        return data(lumps.get(index));
    }

    /** The contents of a lump (W_CacheLumpNum): a read-only, little-endian view of the file, not a copy. */
    public ByteBuffer data(Lump lump) {
        // slice() always starts in big-endian order, whatever the original buffer had
        return bytes.slice(lump.position(), lump.size()).order(ByteOrder.LITTLE_ENDIAN);
    }

    /** Text of up to {@code size} ASCII characters; a shorter one is filled with zeros. */
    private String readName(int offset, int size) {
        StringBuilder text = new StringBuilder(size);

        for (int i = offset; i < offset + size; i++) {
            byte letter = bytes.get(i);

            if (letter == 0) {
                break;
            }

            text.append((char) letter);
        }

        return text.toString();
    }

    /** True if {@code size} bytes from {@code position} are inside the file. In long, so the sum cannot overflow. */
    private boolean isInside(long position, long size) {
        return position >= 0 && size >= 0 && position + size <= bytes.capacity();
    }
}
