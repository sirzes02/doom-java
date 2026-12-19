import net.ltgt.gradle.errorprone.errorprone

plugins {
    application
    jacoco
    alias(libs.plugins.spotless)
    alias(libs.plugins.errorprone)
}

group = "doom"
version = "1.10"

repositories {
    mavenCentral()
}

dependencies {
    errorprone(libs.errorprone.core)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// The JDK that compiles, tests and runs the game, whatever JDK started Gradle (settings.gradle.kts downloads it if needed)
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get().toInt())
    }
}

application {
    mainClass = "doom.Main"
    applicationName = "doom"
}

// ./gradlew run starts in the project folder, so relative paths such as wads/doom1.wad work as they do in a terminal
tasks.named<JavaExec>("run") {
    workingDir = rootDir
}

// Warnings for the project's own code: every javac lint plus Error Prone (the clang-tidy of Java).
// -PwarningsAsErrors turns them into errors, as CI does; locally they are only reported, so a lesson can be half done.
val warningsAsErrors = providers.gradleProperty("warningsAsErrors").isPresent

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Xmaxwarns", "1000"))
    if (warningsAsErrors) {
        options.compilerArgs.add("-Werror")
    }
    options.errorprone {
        disableWarningsInGeneratedCode = true
    }
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
    finalizedBy(tasks.jacocoTestReport)
}

// Formatting: ./gradlew spotlessApply formats, ./gradlew spotlessCheck (part of `check`) only reports
spotless {
    java {
        target("src/**/*.java")
        // formatJavadoc: Javadoc is wrapped at 120 columns too, whatever wrapped it before (such as an editor at 80)
        palantirJavaFormat(libs.versions.palantirJavaFormat.get()).formatJavadoc(true)
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
    kotlinGradle {
        target("*.gradle.kts")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

// Coverage: the platform layer (window, keyboard, sound) and main are checked by running the game, not by tests
jacoco {
    toolVersion = libs.versions.jacoco.get()
}

val notCoveredByTests = listOf("doom/Main.class", "doom/platform/**")

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    classDirectories.setFrom(sourceSets.main.get().output.asFileTree.matching { exclude(notCoveredByTests) })
    reports {
        html.required = true
        xml.required = true
    }
}

// Fails below the minimum line coverage; override it with -PminLineCoverage=0.NN
tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.test)
    classDirectories.setFrom(sourceSets.main.get().output.asFileTree.matching { exclude(notCoveredByTests) })
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = providers.gradleProperty("minLineCoverage").orElse("0.80").get().toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}
