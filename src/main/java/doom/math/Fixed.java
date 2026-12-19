// Ported from linuxdoom-1.10/m_fixed.h and m_fixed.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.math;

/**
 * Fixed-point numbers with 16 bits for the integer part and 16 for the fraction (16.16), stored in a plain {@code int}.
 *
 * <p>Java has no value types yet, so a {@code Fixed} object would be allocated on the heap for every result. The game
 * does millions of these operations per second: they stay {@code int}s, and this class only holds the operations.
 */
public final class Fixed {

    /** FRACBITS: bits of the fraction. */
    public static final int FRAC_BITS = 16;

    /** FRACUNIT: the number 1.0. */
    public static final int FRAC_UNIT = 1 << FRAC_BITS;

    private Fixed() {}

    /** The number {@code value}: fromInt(3) is 3.0. */
    public static int fromInt(int value) {
        return value * FRAC_UNIT;
    }

    /** The integer part, rounded down: 1.5 -> 1, -1.5 -> -2. */
    public static int toInt(int fixed) {
        return fixed >> FRAC_BITS;
    }

    /** FixedMul. */
    public static int mul(int a, int b) {
        return (int) (((long) a * b) >> FRAC_BITS);
    }

    /** FixedDiv: a result that does not fit, division by zero included, becomes the largest or smallest int. */
    public static int div(int a, int b) {
        // The original's overflow check: true when the result would be 2^14 or more,
        // and when dividing by zero.
        // Math.abs of a long, because the int version leaves Integer.MIN_VALUE
        // negative.
        if ((Math.abs((long) a) >> 14) >= Math.abs((long) b)) {
            return (a ^ b) < 0 ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        }

        // FixedDiv2 divides with double; with 64-bit integers the result is the same
        return (int) (((long) a << FRAC_BITS) / b);
    }
}
