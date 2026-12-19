# Tools to build and test the project: `brew bundle` (or ./scripts/setup.sh) installs them.
# CI does not use this file: it installs the same JDK with actions/setup-java (.github/workflows/tests.yml).
# Everything else (JUnit, Spotless, Error Prone, JaCoCo) is downloaded by Gradle, with the versions in
# gradle/libs.versions.toml. Windows, input and sound use the JDK's own AWT and Java Sound: nothing to add for them.
brew "openjdk@25" # the LTS the project compiles for; keep it the same as `java` in gradle/libs.versions.toml
