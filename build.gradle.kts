plugins {
    kotlin("jvm") version "2.0.21"
    id("com.typewritermc.module-plugin") version "1.1.3"
}

group = "com.aesede"
version = "1.0.0"

typewriter {
    namespace = "aesede"

    extension {
        name = "ModelNPC"
        shortDescription = "ModelEngine NPCs for Typewriter"
        description = "Create NPC definitions and instances backed by ModelEngine models. " +
                "Model NPCs are managed exactly like the standard Typewriter entities: they support " +
                "entity data, activities, interactions, dialogues and model animations, with " +
                "per-player visibility and placeholder-aware nametags."
        // Typewriter only loads extensions whose engineVersion matches the engine
        // EXACTLY. This extension targets the official 0.8.0 release.
        engineVersion = "0.8.0"

        paper {
            dependency("ModelEngine")
        }
    }
}

repositories {
    mavenCentral()
    maven("https://maven.typewritermc.com/releases")
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-public/")
    maven("https://mvn.lumine.io/repository/maven-public/")
}

// EntityLib's maven (maven.evokegames.gg) is offline, which breaks resolving the
// engine's transitive `me.tofaa.entitylib:spigot` dependency. The Typewriter engine
// already bundles EntityLib at runtime, so we exclude the dead module and compile
// against the copy inside a local Typewriter jar instead.
// Override with: ./gradlew build -PtypewriterJar="path/to/Typewriter-0.8.0.jar"
configurations.all {
    exclude(group = "me.tofaa.entitylib", module = "spigot")
}

val typewriterJar = providers.gradleProperty("typewriterJar")
    .getOrElse("C:/Minecraft Recursos/ServidorDeJob/plugins/Typewriter-0.8.0.jar")

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    compileOnly("com.ticxo.modelengine:ModelEngine:R4.0.9")
    compileOnly("com.typewritermc:EntityExtension:0.8.0")
    compileOnly(files(typewriterJar))
}

kotlin {
    jvmToolchain(21)
}
