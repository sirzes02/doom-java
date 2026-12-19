# DOOM Java port — Guidelines for coding agents

## How we work

- This is a study project: the developer types the code. Give code and commands in the chat and explain them; do not write or edit files under `src/` unless explicitly asked. Configuration and docs follow the same rule.
- Explain in Spanish. Code, comments, docs and commits are in English.
- One lesson per file or small group of files, in the order of `docs/ROADMAP.md`: show the relevant original code, explain what it does and why it was written that way, give the Java version, then its tests. Leave room for questions before the next lesson.
- Check lesson code before giving it: build it, test it and run Error Prone on a copy outside the project.
- Read-only inspection, builds and tests need no approval. Staging, committing and pushing do.
- When a lesson is done, propose marking it in `docs/ROADMAP.md`.

## The port

- The original is in `reference/DOOM/linuxdoom-1.10/` (not versioned; `scripts/setup.sh` downloads it). Read it, never edit it.
- Keep the game's behavior, modernize its form (docs/adr/0001): same integer arithmetic, same table values, same order of random numbers. Comparing with the original beats rewriting from memory.
- Every ported file starts with where it comes from, the original copyright and the license:

  ```java
  // Ported from linuxdoom-1.10/m_fixed.h and m_fixed.c
  // Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
  ```

- A deliberate difference from the original gets a comment saying what and why.
- The package and the new name of each original file are in `docs/ROADMAP.md`.
- WAD files are copyrighted: never commit them or put their contents in tests. Tests build small WADs in memory.

## Java style

- Spotless with palantir-java-format is the source of truth: 4 spaces, 120 columns (`./gradlew spotlessApply`). Code compiles without warnings with `-Xlint:all` and Error Prone. Fix warnings with the right types and explicit casts; never with `@SuppressWarnings` unless the reason is written next to it.
- PascalCase for types, camelCase for methods, fields and variables, UPPER_SNAKE_CASE for `static final` constants.
- Code lives in the package `doom.<folder>`; one top-level type per file, named after it.
- `final` classes with a private constructor for static helpers; `record` for plain data; `enum` instead of integer constants when the numbers are not part of the data; `switch` expressions and pattern matching where they read better.
- Java has no unsigned types: data read from a WAD uses `Byte.toUnsignedInt`, `Short.toUnsignedInt` and `>>>` where the original's type is unsigned. `int` overflow wraps, as the original expects: keep the arithmetic in `int` (or `long` where the original widens), never `double`.
- Fixed-point numbers stay plain `int`s; angles are `int`s read as unsigned.
- No mutable `static` state: the original's globals become fields of an object that is passed around.
- Only `doom.platform` uses AWT, Swing or Java Sound.

## Testing

- JUnit 6 in `src/test/java`, mirroring `src/main/java` (`doom/math/Fixed.java` → `doom/math/FixedTest.java`), tagged with the folder (`@Tag("math")`).
- `doom.platform` and `doom.Main` are checked by running the game and are left out of coverage.

## Build workflow

- New clone: `./scripts/setup.sh`. A new tool goes in the `Brewfile`; a new library or plugin in `gradle/libs.versions.toml`.
- Build: `./gradlew build` · Tests: `./gradlew test` (one class: `./gradlew test --tests doom.math.FixedTest`) · Run: `./gradlew run`.
- Format: `./gradlew spotlessApply` · Everything CI checks: `./gradlew check -PwarningsAsErrors` · Coverage report: `build/reports/jacoco/test/html/index.html`.
- An Error Prone check is disabled only in `build.gradle.kts`, with its reason; a single place only with `@SuppressWarnings("CheckName") // reason`.
- CI (`.github/workflows/tests.yml`): `lint` and `check`, with warnings as errors.
- Decisions that shape the project are in `docs/adr/`. A new one gets a new ADR; accepted ones are superseded, not rewritten.
