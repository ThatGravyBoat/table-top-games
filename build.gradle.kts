import org.jetbrains.gradle.ext.runConfigurations
import org.jetbrains.gradle.ext.settings

plugins {
    id("java")
    id("org.jetbrains.gradle.plugin.idea-ext") version "1.3"
}

group = "tech.thatgravyboat"
version = "1.0.0"

val os = System.getProperty("os.name").lowercase()
val hytalePath = when {
    "linux" in os -> "${System.getenv("HOME")}/.var/app/com.hypixel.HytaleLauncher/data/Hytale/install/release/package/game/latest"
    "windows" in os -> "${System.getenv("APPDATA")}/Hytale/install/release/package/game/latest"
    else -> throw GradleException("Unsupported OS: $os")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
    withSourcesJar()
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(files("${hytalePath}/Server/HytaleServer.jar"))
    implementation(files("${hytalePath}/Assets.zip"))
}

idea.project.settings {
    runConfigurations {
        create<org.jetbrains.gradle.ext.Application>("RunServer") {
            mainClass = "com.hypixel.hytale.Main"
            moduleName = project.idea.module.name + ".main"
            programParameters = "--allow-op --assets=$hytalePath/Assets.zip --mods=${file("src/main/").absolutePath}"
            workingDirectory = file("$projectDir/run").absolutePath
        }
    }
}