plugins {
    id("java")
    id("com.github.johnrengelman.shadow") version "8.1.1"
    // `maven-publish` only if you also want to publish the plugin jar
}

dependencies {
    implementation(project(":API")) // includes API in provider jar
    compileOnly("org.geysermc.geyser:api:2.8.3-SNAPSHOT")
    compileOnly("io.papermc.paper:paper-api:1.21.8-R0.1-SNAPSHOT")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.shadowJar {
    archiveBaseName.set("GeyserResourceLib") // file name only; maven coords use artifactId below if you publish
    archiveClassifier.set("")
    // do NOT relocate the API package
}
