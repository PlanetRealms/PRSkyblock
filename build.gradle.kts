plugins {
    `java-library`
    `maven-publish`
    id("io.freefair.lombok") version "9.5.0"
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.21"
    id("com.gradleup.shadow") version "9.6.0"
}

group = "com.planetrealms"
version = "0.1-SNAPSHOT"
description = "Core plugin for PR"
val javaVersion = 25
val apiVersion = "1.21"
val paperVersion = "1.21.11-R0.1-SNAPSHOT"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
}

repositories {
    mavenLocal()
    mavenCentral()
    // AdvancedSlimePaper
    maven("https://repo.infernalsuite.com/repository/maven-snapshots/")

    maven("https://jitpack.io")
    maven("https://maven.enginehub.org/repo/")
    maven("https://mvn.lumine.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    maven("https://repo.dmulloy2.net/repository/public/")
    // vault unlocked
    maven("https://repo.codemc.org/repository/maven-public")
    maven("https://repo.codemc.org/repository/maven-releases")
    // husksync
    maven("https://repo.william278.net/releases")
}

dependencies {
    // FIXME REMOVE ONCE PAPER FIXES THEIR SHIT
    // Source: https://mvnrepository.com/artifact/net.kyori/adventure-text-serializer-ansi
    implementation("net.kyori:adventure-text-serializer-ansi:4.26.1")
    
    paperweight.paperDevBundle(paperVersion)

    compileOnly("com.infernalsuite.asp:api:4.1.0-SNAPSHOT")
    implementation("com.infernalsuite.asp:mongo-loader:4.1.0-SNAPSHOT") {
        exclude(group = "org.mongodb", module = "mongodb-driver-sync")
        exclude(group = "org.mongodb", module = "mongodb-driver-core")
        exclude(group = "org.bson", module = "bson")
    }

    compileOnly("com.planetrealms:PRToolkit-all:0.3-SNAPSHOT")

    compileOnly(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))

    // implementation("com.github.unldenis.holoeasy:holoeasy-core:5.0.0-rc.1")
    // use fork instead for the meantime until the PR is merged
    implementation("com.github.ThomasWega.holoeasy:holoeasy-core:master-SNAPSHOT")

    compileOnly("me.clip:placeholderapi:2.12.3")
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.17")
    compileOnly("com.comphenix.protocol:ProtocolLib:5.4.0-SNAPSHOT")
    compileOnly("net.milkbowl.vault:VaultUnlockedAPI:2.20")
    compileOnly("com.ticxo.modelengine:ModelEngine:R4.1.0")
    compileOnly("com.github.ThomasWega:BlockTracker:775e8d3ab2")

    compileOnly("net.william278.husksync:husksync-bukkit:3.8.7+1.21.8")
}

tasks {
    shadowJar {
        archiveClassifier.set("all")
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
        create<MavenPublication>("shadow") {
            from(components["shadow"])
            groupId = group.toString()
            // Doing this to fix my local issue where IDE doesn't resolve it correctly in other projects
            artifactId = rootProject.name + "-all"
            version = version.toString()
        }
    }
}


tasks.test {
    useJUnitPlatform()
}


// Leaderboard benchmarks are kept outside the production jar and regular test task.
val jmhSourceSet = sourceSets.create("jmh") {
    java.srcDir("src/jmh/java")
    compileClasspath += sourceSets.main.get().output + sourceSets.main.get().compileClasspath
    runtimeClasspath += output + compileClasspath + sourceSets.main.get().runtimeClasspath
}

dependencies {
    add(jmhSourceSet.implementationConfigurationName, "org.openjdk.jmh:jmh-core:1.37")
    add(jmhSourceSet.annotationProcessorConfigurationName, "org.openjdk.jmh:jmh-generator-annprocess:1.37")
    add(jmhSourceSet.implementationConfigurationName, "org.mongodb:mongodb-driver-sync:5.5.1")
}

tasks.register<JavaExec>("benchmarkLeaderboards") {
    group = "verification"
    description = "Benchmark leaderboard sorting and snapshot construction with JMH"
    dependsOn(jmhSourceSet.classesTaskName)
    classpath = jmhSourceSet.runtimeClasspath
    mainClass.set("org.openjdk.jmh.Main")
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    })

    val options = providers.gradleProperty("benchmarkArgs").orNull
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?.split(Regex("\\s+"))
        ?: listOf("-wi", "2", "-i", "4", "-w", "2s", "-r", "3s", "-f", "1", "-prof", "gc")

    args("com.planetrealms.skyblock.benchmark.LeaderboardRankingBenchmark", *options.toTypedArray())
}

tasks.register<JavaExec>("benchmarkPlanetContributions") {
    group = "verification"
    description = "Benchmark per-planet member-contribution aggregation with JMH"
    dependsOn(jmhSourceSet.classesTaskName)
    classpath = jmhSourceSet.runtimeClasspath
    mainClass.set("org.openjdk.jmh.Main")
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    })

    args("com.planetrealms.skyblock.benchmark.PlanetContributionBenchmark",
        "-wi", "2", "-i", "4", "-w", "2s", "-r", "3s", "-f", "1", "-prof", "gc")
}

tasks.register<JavaExec>("probeLeaderboardMongo") {
    group = "verification"
    description = "Read-only MongoDB projection latency probe (requires PR_BENCH_MONGO_URI and PR_BENCH_MONGO_DATABASE)"
    dependsOn(jmhSourceSet.classesTaskName)
    classpath = jmhSourceSet.runtimeClasspath
    mainClass.set("com.planetrealms.skyblock.benchmark.LeaderboardMongoProbe")
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    })
}
