// Ported from linuxdoom-1.10/tables.h and tables.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.math;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * The trigonometry of the game, read from lookup tables: sine, cosine, tangent and arc tangent.
 *
 * <p>The tables are copied from tables.c into text files next to this class (scripts/generate-tables.sh), and read once
 * when the class is first used. Every value is fixed point, except the angles of tantoangle.
 */
public class Tables {

    /** SLOPERANGE: the steps between a flat line and one at 45 degrees. */
    private static final int SLOPE_RANGE = 2048;

    /** DBITS: from the 65536 steps of fixed point to the 2048 of the table. */
    private static final int DBITS = Fixed.FRAC_BITS - 11;

    /** finesine: a turn and a quarter, so cosine can read a quarter turn ahead without going past the end. */
    private static final int[] FINE_SINE = load("finesine.txt", 5 * Angle.FINE_ANGLES / 4);

    /** finetangent: half a turn, from -90 to 90 degrees. */
    private static final int[] FINE_TANGET = load("finetangent.txt", Angle.FINE_ANGLES / 2);

    /** tantoangle: the angle of each slope from 0 to 1, in steps of 1/2048. The +1 is for 45 degrees exactly. */
    private static final int[] TAN_TO_ANGLE = load("tantoangle.txt", SLOPE_RANGE + 1);

    private Tables() {}

    /** finesine. */
    public static int sine(int angle) {
        return FINE_SINE[Angle.toFine(angle)];
    }

    /** finecosine: a cosine is a sine 90 degrees ahead. */
    public static int cosine(int angle) {
        return FINE_SINE[Angle.toFine(angle) + Angle.FINE_ANGLES / 4];
    }

    /** finetangent. Only for angles from -90 to 90 degrees, 90 not included: the table has no more. */
    public static int tangent(int angle) {
        // The table starts at -90 degrees
        return FINE_TANGET[Angle.toFine(angle + Angle.ANG90)];
    }

    /**
     * tantoangle and SlopeDiv: the angle, from 0 to 45 degrees, of a line that goes {@code rise} up and {@code run} to
     * the right. Needs 0 <= rise <= run; the caller turns the other directions into this one.
     */
    public static int slopeToAngle(int rise, int run) {
        return TAN_TO_ANGLE[slopeDiv(rise, run)];
    }

    /**
     * tantoangle read with a slope already divided, from 0 to 1 in fixed point, as R_PointToDist does. FixedDiv and
     * SlopeDiv do not always round the same, so this is not {@link #slopeToAngle}.
     */
    public static int arcTangent(int slope) {
        return TAN_TO_ANGLE[slope >> DBITS];
    }

    /** SlopeDiv: num / den in steps of 1/2048, both unsigned. The shifts keep it in 32 bits and lose some precision. */
    static int slopeDiv(int num, int den) {
        if (Integer.compareUnsigned(den, 512) < 0) {
            return SLOPE_RANGE;
        }

        int answer = Integer.divideUnsigned(num << 3, den >>> 8);

        return Integer.compareUnsigned(answer, SLOPE_RANGE) <= 0 ? answer : SLOPE_RANGE;
    }

    /** Reads a table: numbers separated by commas and line breaks, with comment lines that start with #. */
    private static int[] load(String name, int size) {
        try (InputStream in = Tables.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalStateException(name + " not found: run scripts/generate-tables.sh");
            }

            int[] table = new String(in.readAllBytes(), StandardCharsets.US_ASCII)
                    .lines()
                    .filter(line -> !line.startsWith("#"))
                    .flatMap(line -> Arrays.stream(line.split(",")))
                    .map(String::strip)
                    .filter(number -> !number.isEmpty())
                    .mapToInt(Integer::parseInt)
                    .toArray();

            if (table.length != size) {
                throw new IllegalStateException(name + " has " + table.length + " numbers instead of " + size);
            }

            return table;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
