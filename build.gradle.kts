import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.api.tasks.testing.Test

plugins {
    id("java")
}

group = "com.github.beemerwt"
version = "1.0-SNAPSHOT"

allprojects {
    repositories {
        mavenLocal()
        mavenCentral()

        maven {
            name = "papermc"
            url = uri("https://repo.papermc.io/repository/maven-public/")
        }

        maven("https://repo.opencollab.dev/main/")
    }
}

subprojects {
    // Only apply when the module uses the Java plugin
    plugins.withId("java") {
        the<JavaPluginExtension>().toolchain.languageVersion.set(JavaLanguageVersion.of(21))

        tasks.withType<JavaCompile> {
            options.encoding = "UTF-8"
            // Ensures target bytecode matches your toolchain level
            options.release.set(21)
            options.compilerArgs.addAll(listOf("-parameters"))
        }

        tasks.withType<Javadoc> {
            options.encoding = "UTF-8"
        }

        tasks.withType<Test> {
            useJUnitPlatform()
        }
    }
}