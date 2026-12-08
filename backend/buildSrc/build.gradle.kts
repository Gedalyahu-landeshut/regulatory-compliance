plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
}

dependencies {
    implementation(libs.springboot.plugin)
    implementation(libs.sonarqube.plugin)
    implementation(libs.testlogger.plugin)
    implementation(libs.spotless.plugin)
    implementation(libs.jackson.databind)
    implementation(libs.lombok.plugin)
    implementation("org.flywaydb:flyway-gradle-plugin:11.15.0")
    // Flyway 11+ requires database-specific plugins on buildscript classpath
    implementation("org.flywaydb:flyway-database-postgresql:11.15.0")
}
