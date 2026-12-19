# DOOM in Java

A port of id Software's [DOOM source code](https://github.com/id-Software/DOOM) (linuxdoom 1.10, C) to modern Java 25,
written file by file to study how the game works.

What is done and what comes next: [docs/ROADMAP.md](docs/ROADMAP.md).

## Getting started

Needs macOS with [Homebrew](https://brew.sh).

```sh
./scripts/setup.sh    # JDK 25, original source, git hooks, build and tests
./gradlew run
```

## Layout

| Folder           | What it holds                                                   |
| ---------------- | --------------------------------------------------------------- |
| `src/main/java`  | The port, one package per subsystem (`doom.math`, `doom.wad`…)  |
| `src/test/java`  | JUnit tests, mirroring `src/main/java`                          |
| `reference/DOOM` | The original C source, to read (not versioned)                  |
| `wads/`          | Your own game data, such as `doom1.wad` (not versioned)         |
| `docs/`          | Roadmap and design decisions ([docs/adr/](docs/adr/README.md))  |

How to work on it: [CONTRIBUTING.md](CONTRIBUTING.md).

## License

GNU GPL v2, like the original source ([LICENSE](LICENSE)). DOOM is copyright (C) 1993-1996 id Software, Inc. The game
data (WAD files) is not covered by it and is not included.
