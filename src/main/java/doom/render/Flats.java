// Ported from linuxdoom-1.10/r_data.c (R_InitFlats, R_FlatNumForName) and p_spec.c (animdefs)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.wad.Lump;
import doom.wad.WadFile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** All the flats of a WAD: the lumps between F_START and F_END. */
public final class Flats {

    /** The flats that are animated, in Doom and in Doom II. */
    private static final List<Animations.Names> ANIMATIONS = List.of(
            new Animations.Names("NUKAGE1", "NUKAGE3"),
            new Animations.Names("FWATER1", "FWATER4"),
            new Animations.Names("SWATER1", "SWATER4"),
            new Animations.Names("LAVA1", "LAVA4"),
            new Animations.Names("BLOOD1", "BLOOD3"),
            new Animations.Names("RROCK05", "RROCK08"),
            new Animations.Names("SLIME01", "SLIME04"),
            new Animations.Names("SLIME05", "SLIME08"),
            new Animations.Names("SLIME09", "SLIME12"));

    private final List<Flat> flats = new ArrayList<>();
    private final Map<String, Integer> numbers = new HashMap<>();
    private final Animations animations;

    /** IllegalArgumentException if one of the two marks is missing, or part of an animation. */
    public Flats(WadFile wad) {
        int start = wad.find("F_START").orElseThrow(() -> new IllegalArgumentException("the WAD has no F_START"));
        int end = wad.find("F_END").orElseThrow(() -> new IllegalArgumentException("the WAD has no F_END"));
        List<Lump> lumps = wad.lumps();

        for (int i = start + 1; i < end; i++) {
            Lump lump = lumps.get(i);
            byte[] pixels = new byte[lump.size()];
            wad.data(lump).get(0, pixels);

            // There are other marks in between, such as F1_START, with nothing in them. They cannot be found, but they
            // take a number, as in the original
            if (pixels.length == Flat.SIZE * Flat.SIZE) {
                // If a name is repeated, the last one counts, as in W_CheckNumForName
                numbers.put(lump.name().toUpperCase(Locale.ROOT), flats.size());
            }

            flats.add(new Flat(pixels));
        }

        animations = new Animations(numbers, flats.size(), ANIMATIONS);
    }

    /** Moves the animations to a tic. */
    void update(int tic) {
        animations.update(tic);
    }

    /**
     * R_FlatNumForName: if it is animated, the one that is seen now. IllegalArgumentException if there is none with
     * that name, in upper or lower case.
     */
    public Flat find(String name) {
        Integer number = numbers.get(name.toUpperCase(Locale.ROOT));

        if (number == null) {
            throw new IllegalArgumentException("flat not found: " + name);
        }

        return flats.get(animations.current(number));
    }
}
