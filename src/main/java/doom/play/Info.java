// Ported from linuxdoom-1.10/info.c (states and mobjinfo) and p_mobj.c (the search of P_SpawnMapThing)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.sound.SoundId;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The animations and the kinds of things of the game.
 *
 * <p>The tables are copied from info.c into text files next to this class (scripts/generate-info.sh), and read once
 * when the class is first used.
 */
public final class Info {

    /** FF_FULLBRIGHT: the bit of a frame that is seen with all the light. */
    private static final int FULL_BRIGHT = 0x8000;

    /** In mobjinfo, a state or a sound that is not there is sometimes a plain 0, and no flags always are. */
    private static final String NOTHING = "0";

    private static final Map<StateId, State> STATES = loadStates();
    private static final Map<ObjectKind, ObjectInfo> KINDS = loadKinds();

    private Info() {}

    /** states[id]. */
    public static State state(StateId id) {
        return STATES.get(id);
    }

    /** mobjinfo[kind]. */
    public static ObjectInfo of(ObjectKind kind) {
        return KINDS.get(kind);
    }

    /** The kind of thing with a number in the maps. Empty if there is none. */
    public static Optional<ObjectKind> kindOf(int mapNumber) {
        // Those that are not in the maps have a -1
        if (mapNumber < 0) {
            return Optional.empty();
        }

        // The first one, in the order of mobjinfo
        return Arrays.stream(ObjectKind.values())
                .filter(kind -> of(kind).mapNumber() == mapNumber)
                .findFirst();
    }

    private static Map<StateId, State> loadStates() {
        Map<StateId, State> states = new EnumMap<>(StateId.class);

        for (Iterator<String> row : rows("states.txt", StateId.values().length)) {
            StateId id = StateId.valueOf(row.next());
            String sprite = row.next();
            int frame = Integer.parseInt(row.next());
            states.put(
                    id,
                    new State(
                            sprite,
                            frame & ~FULL_BRIGHT,
                            (frame & FULL_BRIGHT) != 0,
                            Integer.parseInt(row.next()),
                            Action.valueOf(row.next()),
                            StateId.valueOf(row.next())));
        }

        return states;
    }

    private static Map<ObjectKind, ObjectInfo> loadKinds() {
        Map<ObjectKind, ObjectInfo> kinds = new EnumMap<>(ObjectKind.class);

        for (Iterator<String> row : rows("kinds.txt", ObjectKind.values().length)) {
            // Java evaluates the arguments from left to right: each one takes the next column
            kinds.put(
                    ObjectKind.valueOf(row.next()),
                    new ObjectInfo(
                            Integer.parseInt(row.next()),
                            stateId(row.next()),
                            Integer.parseInt(row.next()),
                            stateId(row.next()),
                            soundId(row.next()),
                            Integer.parseInt(row.next()),
                            soundId(row.next()),
                            stateId(row.next()),
                            Integer.parseInt(row.next()),
                            soundId(row.next()),
                            stateId(row.next()),
                            stateId(row.next()),
                            stateId(row.next()),
                            stateId(row.next()),
                            soundId(row.next()),
                            Integer.parseInt(row.next()),
                            Integer.parseInt(row.next()),
                            Integer.parseInt(row.next()),
                            Integer.parseInt(row.next()),
                            Integer.parseInt(row.next()),
                            soundId(row.next()),
                            flags(row.next()),
                            stateId(row.next())));
        }

        return kinds;
    }

    private static StateId stateId(String name) {
        return name.equals(NOTHING) ? StateId.NULL : StateId.valueOf(name);
    }

    private static SoundId soundId(String name) {
        return name.equals(NOTHING) ? SoundId.NONE : SoundId.valueOf(name);
    }

    /** Names joined with |, as in C. */
    private static Set<ObjectFlag> flags(String names) {
        if (names.equals(NOTHING)) {
            return Set.of();
        }

        return Arrays.stream(names.split("\\|")).map(ObjectFlag::valueOf).collect(Collectors.toSet());
    }

    /** The columns of each row of a table, without the comments that start with #. */
    private static List<Iterator<String>> rows(String name, int size) {
        try (InputStream in = Info.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalStateException(name + " not found: run scripts/generate-info.sh");
            }

            List<Iterator<String>> rows = new String(in.readAllBytes(), StandardCharsets.US_ASCII)
                    .lines()
                    .filter(line -> !line.startsWith("#"))
                    .map(line -> Arrays.stream(line.split(" ")).iterator())
                    .toList();

            if (rows.size() != size) {
                throw new IllegalStateException(name + " has " + rows.size() + " rows instead of " + size);
            }

            return rows;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
