#!/bin/bash
# Prepares a fresh clone for development, in one go:
#   1. installs the Brewfile's tools that are missing (never upgrades what is already installed)
#   2. finds JDK 25 and says how to make it the default in the shell
#   3. downloads id Software's original source to reference/DOOM, to read it next to the port
#   4. turns on the shared git hooks (scripts/hooks)
#   5. builds and tests with the Gradle wrapper (format, Error Prone, tests and coverage)
#   ./scripts/setup.sh
# Safe to run again at any time: every step skips what is already done.
set -euo pipefail
cd "$(dirname "$0")/.."

# The JDK the project compiles for: also in gradle/libs.versions.toml and the Brewfile
readonly JAVA_MAJOR="25"

# The original source at the commit the port is based on
readonly DOOM_REPOSITORY="https://github.com/id-Software/DOOM.git"
readonly DOOM_COMMIT="a77dfb96cb91780ca334d0d4cfd86957558007e0"

step() { echo ""; echo "▶ $1"; }
warn() { echo "⚠️  $1" >&2; }

step "Tools (Brewfile)"
if ! command -v brew > /dev/null; then
    echo "❌ Homebrew not found: install it from https://brew.sh and run this script again." >&2
    exit 1
fi
brew bundle install --file=Brewfile --no-upgrade

step "JDK $JAVA_MAJOR"
# openjdk@25 is keg-only: Homebrew does not put it on the PATH, so gradlew needs JAVA_HOME to find it
JDK_HOME="$(brew --prefix "openjdk@$JAVA_MAJOR")/libexec/openjdk.jdk/Contents/Home"
if [[ "${JAVA_HOME:-}" == "$JDK_HOME" ]]; then
    echo "JAVA_HOME already points to it."
else
    export JAVA_HOME="$JDK_HOME"
    warn "JAVA_HOME does not point to JDK $JAVA_MAJOR. Add this line to ~/.zshrc and open a new terminal:"
    echo "   export JAVA_HOME=\"\$(brew --prefix openjdk@$JAVA_MAJOR)/libexec/openjdk.jdk/Contents/Home\""
fi
"$JAVA_HOME/bin/java" -version 2>&1 | head -1

step "Original source (reference/DOOM)"
if [[ -d reference/DOOM ]]; then
    echo "Already downloaded."
else
    git clone --quiet "$DOOM_REPOSITORY" reference/DOOM
    git -C reference/DOOM checkout --quiet "$DOOM_COMMIT"
    echo "Downloaded at ${DOOM_COMMIT:0:7}."
fi

step "Git hooks"
if git rev-parse --git-dir > /dev/null 2>&1; then
    git config core.hooksPath scripts/hooks
    echo "pre-commit formats the staged Java files; commit-msg checks Conventional Commits."
else
    warn "not a git repository: hooks not enabled"
fi

step "Build and tests (./gradlew check)"
./gradlew check

echo ""
echo "✅ Ready. Next:"
echo "   ./gradlew run          run the port"
echo "   docs/ROADMAP.md        what is ported and what comes next"
echo "   CONTRIBUTING.md        how to format, analyze and commit"
