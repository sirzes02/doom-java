// Ported from linuxdoom-1.10/m_argv.h and m_argv.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.app;

import java.util.List;
import java.util.Optional;

/**
 * The command line, such as {@code doom -skill 4 -nomonsters}. Names match in upper or lower case.
 *
 * <p>Unlike C's argv, Java's {@code args} does not start with the program's name, so the first value can match.
 *
 * @param values the arguments, as {@code main} receives them
 */
public record Arguments(List<String> values) {

    /** Keeps its own copy, which cannot change: a record should be immutable. */
    public Arguments {
        values = List.copyOf(values);
    }

    /** The arguments of {@code main}. */
    public static Arguments of(String... args) {
        return new Arguments(List.of(args));
    }

    /** True if the argument is there (M_CheckParm). */
    public boolean has(String name) {
        return indexOf(name) >= 0;
    }

    /** The argument after {@code name}: "4" for "-skill". Empty if {@code name} is missing or is the last one. */
    public Optional<String> valueAfter(String name) {
        int index = indexOf(name);

        if (index < 0 || index + 1 >= values.size()) {
            return Optional.empty();
        }

        return Optional.of(values.get(index + 1));
    }

    /** Where the argument is, or -1 (the original answers 0, which is argv's program name). */
    private int indexOf(String name) {
        for (int i = 0; i < values.size(); i++) {
            // strcasecmp
            if (values.get(i).equalsIgnoreCase(name)) {
                return i;
            }
        }

        return -1;
    }
}
