// Ported from linuxdoom-1.10/r_data.c (R_InitFlats, R_FlatNumForName)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.wad.Lump;
import doom.wad.WadFile;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** All the flats of a WAD: the lumps between F_START and F_END. */
public final class Flats {

    private final Map<String, Flat> flats = new HashMap<>();

    /** IllegalArgumentException if one of the two marks is missing. */
    public Flats(WadFile wad) {
        int start = wad.find("F_START").orElseThrow(() -> new IllegalArgumentException("the WAD has no F_START"));
        int end = wad.find("F_END").orElseThrow(() -> new IllegalArgumentException("the WAD has no F_END"));
        List<Lump> lumps = wad.lumps();

        for (int i = start + 1; i < end; i++) {
            Lump lump = lumps.get(i);

            // There are other marks in between, such as F1_START, with nothing in them
            if (lump.size() == Flat.SIZE * Flat.SIZE) {
                byte[] pixels = new byte[Flat.SIZE * Flat.SIZE];
                wad.data(lump).get(0, pixels);
                // If a name is repeated, the last one counts, as in W_CheckNumForName
                flats.put(lump.name().toUpperCase(Locale.ROOT), new Flat(pixels));
            }
        }
    }

    /** R_FlatNumForName. IllegalArgumentException if there is none with that name, in upper or lower case. */
    public Flat find(String name) {
        Flat flat = flats.get(name.toUpperCase(Locale.ROOT));

        if (flat == null) {
            throw new IllegalArgumentException("flat not found: " + name);
        }

        return flat;
    }
}
