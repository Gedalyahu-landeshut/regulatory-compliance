plugins {
    id("org.sonarqube")
    id("net.researchgate.release") version "3.+"
}

sonar {
    properties {
        property("sonar.projectKey", "regplatform-backend")
        property("sonar.projectName", "regplatform-backend")
        property("sonar.qualitygate.wait", true)
        property("sonar.plugins.downloadOnlyRequired", true)

        // Exclusions
        property("sonar.exclusions", "**/build/**,**/generated/**,**/target/**,**/*Test.java,**/*Tests.java")
        property("sonar.coverage.exclusions", "**/*Config.java,**/*Configuration.java,**/*Application.java,**/dto/**,**/entity/**,**/model/**")

        // Code Quality
        property("sonar.java.coveragePlugin", "jacoco")
        property("sonar.coverage.jacoco.xmlReportPaths", "build/reports/jacoco/test/jacocoTestReport.xml")

        // Quality Gates Thresholds
        property("sonar.qualitygate.timeout", "300")
    }
}

subprojects {
    sonar {
        properties {
            // Only set sources if src/main exists
            val srcMain = file("src/main")
            if (srcMain.exists() && srcMain.isDirectory) {
                property("sonar.sources", "src/main")
                property("sonar.java.binaries", "build/classes/java/main")
            }
        }
    }
}

release {
    git {
        requireBranch = """main|release/\d+\.\d+"""
    }
}
