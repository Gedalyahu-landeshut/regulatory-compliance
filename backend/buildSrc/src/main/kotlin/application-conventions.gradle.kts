import org.springframework.boot.gradle.tasks.run.BootRun

plugins {
    id("common-conventions")
    id("org.springframework.boot")
    id("org.flywaydb.flyway")
}

// Create flywayMigration configuration for Flyway tasks
val flywayMigration: Configuration by configurations.creating

dependencies {
    developmentOnly(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))

    // Flyway Gradle plugin migration dependencies
    flywayMigration("org.postgresql:postgresql:42.7.5")
    flywayMigration("org.flywaydb:flyway-core:11.15.0")
    flywayMigration("org.flywaydb:flyway-database-postgresql:11.15.0")
}

// Custom test tasks by type using JUnit 5 tags
tasks.register<Test>("testUnit") {
    description = "Run unit tests (excludes integration tests)"
    group = "verification"
    useJUnitPlatform {
        excludeTags("integration")
    }
    include("**/*Test.class")
    exclude("**/*IT.class")
}

tasks.register<Test>("testIntegration") {
    description = "Run all integration tests"
    group = "verification"
    useJUnitPlatform {
        includeTags("integration")
    }
    include("**/*IT.class")
}

tasks.register<Test>("testIntegrationH2") {
    description = "Run H2 integration tests"
    group = "verification"
    useJUnitPlatform {
        includeTags("h2")
    }
    include("**/*IT.class")
}

tasks.register<Test>("testIntegrationPostgres") {
    description = "Run PostgreSQL integration tests"
    group = "verification"
    useJUnitPlatform {
        includeTags("postgres")
    }
    include("**/*IT.class")
}

tasks.register<Test>("testIntegrationKeycloak") {
    description = "Run Keycloak integration tests"
    group = "verification"
    useJUnitPlatform {
        includeTags("keycloak")
    }
    include("**/*IT.class")
}

// Configure Flyway plugin
flyway {
    url = System.getenv("SPRING_DATASOURCE_URL") ?: "jdbc:postgresql://localhost:5432/regplatform"
    user = System.getenv("SPRING_DATASOURCE_USERNAME") ?: "postgres"
    password = System.getenv("SPRING_DATASOURCE_PASSWORD") ?: "postgres"
    driver = "org.postgresql.Driver"
    locations = arrayOf("filesystem:src/main/resources/db/migration")
    schemas = arrayOf("public")
    table = "flyway_schema_history"
    baselineOnMigrate = true
    configurations = arrayOf("runtimeClasspath", "flywayMigration")
}

