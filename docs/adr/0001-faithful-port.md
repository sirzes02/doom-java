# 0001. Same behavior, modern Java

- Status: Accepted
- Date: 2026-12-19

## Context

The goal is to study DOOM by porting linuxdoom 1.10 from C to Java. A mechanical translation (global arrays, static
methods everywhere) teaches little Java; a free redesign stops being DOOM.

## Decision

We will rewrite it file by file in Java 25, keeping what the game computes (fixed-point arithmetic, lookup tables, the
random number table and the order it is read in) and modernizing how it is written (classes, records, enums, no
globals). The original source is downloaded to `reference/`, not versioned. Windowing, input and sound, which were X11
and Linux-specific, will use the JDK's AWT and Java Sound, so the game needs no native library.

## Consequences

- Each piece can be compared with the original, number by number.
- Little can be seen on screen until the WAD reader and the video code are ported; tests show progress before that.
- The port derives from GPL v2 code, so it is GPL v2 too.
- Java has no unsigned integers and no pointers. Unsigned values are read with `Byte.toUnsignedInt` and `>>>`; pointer
  arithmetic over buffers becomes an array plus an index. Each case is commented where it appears.
- `int` overflow wraps in Java, which is what the original expects of its 32-bit `int` (in C it is undefined), so the
  fixed-point and angle arithmetic carries over without changes.
