import org.sonarqube.gradle.SonarTask

plugins {
    java
    jacoco
    id("org.sonarqube")
    id("com.adarshr.test-logger")
    id("com.diffplug.spotless")
    id("io.freefair.lombok")
}

jacoco {
    toolVersion = "0.8.12"  // Specify the JaCoCo version here
}



repositories {
    mavenCentral()
    maven {
        url = uri("https://jitpack.io")
    }
}

dependencies {
    implementation("org.jetbrains:annotations:24.1.0")
    implementation(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    annotationProcessor(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))

    compileOnly("org.projectlombok:lombok:1.18.+")

    testImplementation(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

testing {
    suites {
        val test by getting(JvmTestSuite::class) {
            useJUnitJupiter("5.10.0")
        }
    }
}

testlogger {
    slowThreshold = 5000 // 5s
    showFullStackTraces = true
    showStandardStreams = false // to activate when the pipeline behavior is different from your local machine.
    //showExceptions = true
    //showCauses = true
    showPassed = false
}

tasks {
    withType<SonarTask> {
        dependsOn(assemble)
    }

    jacocoTestReport {
        dependsOn(test)
        reports {
            xml.required = true
        }
    }

    afterEvaluate {
        withType<Test>().configureEach {
            // Only apply JaCoCo to the main test task, not custom test tasks
            if (name == "test") {
                finalizedBy(jacocoTestReport)
            }
            useJUnitPlatform()

            // Gradle defaults the forked test JVM to 512m. The Spring TestContext cache
            // holds every distinct context for the whole run, so 512m no longer fits this
            // module's suite and the JVM dies with OutOfMemoryError mid-run.
            maxHeapSize = "1536m"

            jvmArgs(
                "-XX:MaxMetaspaceSize=768m",
                "-XX:+HeapDumpOnOutOfMemoryError",
                "-XX:HeapDumpPath=${layout.buildDirectory.get()}/heapdumps",
            )
        }
    }

}

spotless {
    java {
        // Use Eclipse formatter with spaces only (no tabs)
        eclipse().configFile(rootProject.file("spotless.xml"))
        
        removeUnusedImports()

        // Ensure no tabs are present - replace with 4 spaces
        custom("noTabs") {
            // Check that no tabs exist in the file
            if (it.contains("\t")) {
                it.replace("\t", "    ") // Replace any tabs with 4 spaces
            } else {
                it
            }
        }
        
        // Ensure consistent line endings
        endWithNewline()
    }
    kotlinGradle {
        target("*.gradle.kts") // default target for kotlinGradle
        ktfmt() // or ktfmt() or prettier()
    }
    format("yaml") {
        target("src/**/*.yaml", "src/**/*.yml")
        prettier("2.8.8").config(
            mapOf(
                "parser" to "yaml",
                "tabWidth" to 2,
                "printWidth" to 120,
                "proseWrap" to "preserve",
                "bracketSpacing" to true
            )
        )
    }
}
