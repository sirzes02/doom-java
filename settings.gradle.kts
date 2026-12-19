plugins {
    // Downloads the JDK of the toolchain (build.gradle.kts) when this machine does not have it, as on a new CI runner
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "doom"
