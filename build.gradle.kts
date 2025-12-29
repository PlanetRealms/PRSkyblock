plugins {
    `java-library`
    `maven-publish`
    id("io.freefair.lombok") version "8.14"
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.17"
    id("com.gradleup.shadow") version "9.1.0"
}

group = "gg.mylittleplanet"
version = "1.0.0-SNAPSHOT"
description = "Core plugin for MLP"
val javaVersion = 21
val apiVersion = "1.21"
val paperVersion = "1.21.4-R0.1-SNAPSHOT"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
}

repositories {
    mavenLocal()
    mavenCentral()
    // AdvancedSlimePaper
    maven("https://repo.infernalsuite.com/repository/maven-snapshots/")
    // fo fix the Flow-NBT errors when building for AdvancedSlimePaper
    maven("https://repo.rapture.pw/repository/maven-releases/")

    maven("https://jitpack.io")
    maven("https://maven.enginehub.org/repo/")
    maven("https://mvn.lumine.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    maven("https://repo.dmulloy2.net/repository/public/")
    // vault unlocked
    maven("https://repo.codemc.org/repository/maven-public")
    maven("https://repo.codemc.org/repository/maven-releases")
    maven("https://mvn.lumine.io/repository/maven-public/")
    // husksync
    maven("https://repo.william278.net/releases")
}

dependencies {
    paperweight.paperDevBundle(paperVersion)

    compileOnly("com.infernalsuite.asp:api:4.0.0-SNAPSHOT")
    implementation("com.infernalsuite.asp:mongo-loader:4.0.0-SNAPSHOT") {
        exclude(group = "org.mongodb", module = "mongodb-driver-sync")
        exclude(group = "org.mongodb", module = "mongodb-driver-core")
        exclude(group = "org.bson", module = "bson")
    }

    compileOnly("gg.mylittleplanet:MLPToolkit:0.3-SNAPSHOT:all")
    implementation("gg.mylittleplanet:MLPEvents:0.1-SNAPSHOT")

    compileOnly(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))

    implementation("org.reflections:reflections:0.10.2")
    // implementation("com.github.unldenis.holoeasy:holoeasy-core:5.0.0-rc.1")
    // use fork instead for the meantime until the PR is merged
    implementation("com.github.ThomasWega.holoeasy:holoeasy-core:master-SNAPSHOT")

    compileOnly("me.clip:placeholderapi:2.11.6")
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.13")
    compileOnly("com.comphenix.protocol:ProtocolLib:5.3.0")
    compileOnly("net.milkbowl.vault:VaultUnlockedAPI:2.15")
   // compileOnly("com.github.retrooper:packetevents-spigot:2.9.3")
    compileOnly("com.ticxo.modelengine:ModelEngine:R4.0.8")

    compileOnly("net.william278.husksync:husksync-bukkit:3.8.7+1.21.4")

    compileOnly("gg.mylittleplanet:MLPChat:1.0-SNAPSHOT")
}

tasks {
    shadowJar {
        relocate("org.reflections", "gg.mylittleplanet.skyblock.reflections")
    }

    assemble {
        dependsOn(reobfJar)
    }

    build {
        dependsOn(shadowJar)
    }

    compileJava {
        options.encoding = Charsets.UTF_8.name()

        options.release.set(javaVersion)
    }
    javadoc {
        options.encoding = Charsets.UTF_8.name()
    }
    processResources {
        filteringCharset = Charsets.UTF_8.name()
        val props = mapOf(
                "name" to project.name,
                "version" to project.version,
                "description" to project.description,
                "apiVersion" to apiVersion
        )
        inputs.properties(props)
        filesMatching("plugin.yml") {
            expand(props)
        }
    }
}

tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf("-Xdiags:verbose", "-Xlint:deprecation", "-Xlint:unchecked"))
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}
