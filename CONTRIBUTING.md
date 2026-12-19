# Contributing

The coding rules are in [AGENTS.md](AGENTS.md) (they apply to people too) and the design decisions in
[docs/adr/](docs/adr/README.md).

## Setting up

`./scripts/setup.sh` installs JDK 25, downloads the original source, turns on the git hooks, builds and runs the
tests. It is safe to run again. Gradle itself comes with the wrapper (`./gradlew`): nothing to install.

VS Code suggests its extensions when you open the folder: **Language Support for Java** (completion and errors),
**Debugger for Java** (`F5` debugs the game), **Test Runner for Java** (run or debug one test from the editor),
**Gradle for Java**, **Run on Save** (formats each Java file with Spotless when you save it) and **EditorConfig**.
`Cmd+Shift+B` builds; *Tasks: Run Task* → *Format this file* formats without saving.

## Porting a file

1. Read the original in `reference/DOOM/linuxdoom-1.10/`.
2. Write the Java version in the package [docs/ROADMAP.md](docs/ROADMAP.md) gives, and its test in `src/test/java`.
3. Build and test:

   ```sh
   ./gradlew test
   ```

4. Mark it in the roadmap and commit.

## Before you push

CI runs the same check:

```sh
./gradlew check -PwarningsAsErrors    # format, javac lint + Error Prone, tests, coverage minimum (80% of lines)
```

`./gradlew spotlessApply` fixes the formatting; the pre-commit hook does it for the staged files.

## Commits

The commit-msg hook checks the Conventional Commits format, `type(scope): short description`, with the types `feat`,
`fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore` and `revert`. For example:
`feat(math): port fixed-point arithmetic`.
