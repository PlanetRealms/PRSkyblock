plugins {
    `java-library`
    `maven-publish`
    id("io.freefair.lombok") version "8.14"
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.17"
    id("com.gradleup.shadow") version "9.0.0-rc1"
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
}

dependencies {
    paperweight.paperDevBundle(paperVersion)

    compileOnly("com.infernalsuite.asp:api:4.0.0-SNAPSHOT")
    implementation("com.infernalsuite.asp:mongo-loader:4.0.0-SNAPSHOT")

    compileOnly("gg.mylittleplanet:MLPToolkit:0.3-SNAPSHOT:all")
    implementation("gg.mylittleplanet:MLPEvents:0.1-SNAPSHOT")

    api("dev.morphia.morphia:morphia-core:2.5.0")

    compileOnly(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))

    implementation("org.reflections:reflections:0.10.2")

    implementation("dev.samstevens.totp:totp:1.7.1") {
        exclude(group = "com.beust", module = "jcommander")
    }
    // Add safe alternatives for QR code generation
    implementation("com.google.zxing:core:3.5.1")
    implementation("com.google.zxing:javase:3.5.1")
    implementation("commons-codec:commons-codec:1.15")

    // don't update cuz 1.7.2 imports spigot API as well
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1")
    compileOnly("me.clip:placeholderapi:2.11.6")
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.13")
    compileOnly("com.comphenix.protocol:ProtocolLib:5.3.0")
}

tasks {
    shadowJar {
        relocate("org.reflections", "gg.mylittleplanet.reflections")
        relocate("dev.morphia", "gg.mylittleplanet.morphia")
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
