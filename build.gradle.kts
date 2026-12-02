plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
    id("org.beryx.jlink") version "4.2.0"

}

group = "io.gitub.eupedroosouza"
description = "musik"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {

}


application {
    mainClass = "io.github.eupedroosouza.musik.Main"
    mainModule = "io.github.eupedroosouza.musik"
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

javafx {
    version = "27"
    modules = listOf("javafx.controls")
}

jlink {
    options = listOf(
        "--strip-debug",
        "--compress=zip-6",
        "--no-header-files",
        "--no-man-pages"
    )
    launcher {
        name = "musik"
    }
}

tasks {
    withType<JavaCompile>() {
        options.encoding = "UTF-8"
    }
}