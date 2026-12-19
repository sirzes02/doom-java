// Ported from linuxdoom-1.10/tables.h (angle_t and the angle constants)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.math;

/**
 * Angles as a fraction of a full turn in 32 bits (angle_t, "binary angle measurement"): 0 is east, {@link #ANG90} is
 * north. Going past a full turn overflows back to 0.
 *
 * <p>The original's angle_t is unsigned. Java has no unsigned int, but addition, subtraction and multiplication give
 * the same bits either way, so angles are plain {@code int}s. Only comparing, dividing and shifting right care about
 * the sign: those use {@link #compare}, {@link Integer#divideUnsigned} and {@code >>>}.
 */
public final class Angle {

    public static final int ANG45 = 0x20000000;
    public static final int ANG90 = 0x40000000;
    public static final int ANG180 = 0x80000000;
    public static final int ANG270 = 0xc0000000;

    /** FINEANGLES: the lookup tables split a turn into 8192 fine angles. */
    public static final int FINE_ANGLES = 8192;

    /** FINEMASK: keeps a fine angle inside one turn. */
    public static final int FINE_MASK = FINE_ANGLES - 1;

    /** ANGLETOFINESHIFT: a fine angle is the high 13 bits of an angle. */
    public static final int ANGLE_TO_FINE_SHIFT = 19;

    private Angle() {}

    /** The fine angle, from 0 to 8191. {@code >>>}, because the angle is unsigned. */
    public static int toFine(int angle) {
        return angle >>> ANGLE_TO_FINE_SHIFT;
    }

    /** The angle of a fine angle. */
    public static int fromFine(int fine) {
        return fine << ANGLE_TO_FINE_SHIFT;
    }

    /** Compares two angles as the unsigned numbers they are: below 0, 0 or above 0, as {@code a - b} would be. */
    public static int compare(int a, int b) {
        return Integer.compareUnsigned(a, b);
    }
}
