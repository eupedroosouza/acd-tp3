plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
    id("org.beryx.jlink") version "4.2.0"
    id("org.gradlex.extra-java-module-info") version "1.8"

}

group = "io.gitub.eupedroosouza"
description = "musik"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.mpatric:mp3agic:0.9.1")
    implementation("org.kordamp.ikonli:ikonli-javafx:12.4.0")
    implementation("org.kordamp.ikonli:ikonli-fontawesome5-pack:12.4.0")
}


application {
    mainClass = "io.github.eupedroosouza.musik.MusikApplication"
    mainModule = "io.github.eupedroosouza.musik"
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

javafx {
    version = "27"
    modules = listOf("javafx.controls", "javafx.media")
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
        noConsole = true
    }
}

extraJavaModuleInfo {
    automaticModule("com.mpatric:mp3agic", "mp3agic")
}

tasks {
    withType<JavaCompile>() {
        options.encoding = "UTF-8"
    }
}