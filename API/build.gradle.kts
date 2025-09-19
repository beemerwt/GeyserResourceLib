plugins {
    `java-library`
    `maven-publish`
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21));
    withSourcesJar()
}

base { archivesName.set("geyser-resource-lib-api") } // artifactId

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            groupId = project.group.toString()
            artifactId = "geyser-resource-lib-api"
            version = project.version.toString()
        }
    }
}
