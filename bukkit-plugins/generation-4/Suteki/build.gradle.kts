import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

// Build configuration

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
    maven("https://libraries.minecraft.net")
    maven("https://maven.enginehub.org/repo/")
}

plugins {
    kotlin("jvm") version "2.5.0"
    id("java")
    id("com.gradleup.shadow") version "9.4.1"
}

dependencies {
    // Kotlin
    implementation(kotlin("stdlib"))
    implementation("org.jetbrains.kotlin:kotlin-reflect:2.5.0")
    implementation("org.jooq:joor:0.9.17")
    // Tests
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    // Suki
    compileOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT")
    compileOnly("org.sucraft.suki:suki-server:26.4-R0.1-SNAPSHOT")
    testRuntimeOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT")
    testRuntimeOnly("org.sucraft.suki:suki-server:26.4-R0.1-SNAPSHOT")
    // Utility libraries
    implementation("org.json:json:20261213")
    compileOnly("com.mojang:datafixerupper:10.0.21")
    compileOnly("com.mojang:authlib:13.0.85")
    compileOnly("io.netty:netty-all:4.2.19.Final")
    implementation("org.apache.commons:commons-csv:1.14.1")
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:1.11.0")
    implementation("com.github.shynixn.mccoroutine:mccoroutine-bukkit-api:2.23.0")
    implementation("com.github.shynixn.mccoroutine:mccoroutine-bukkit-core:2.23.0")
    // Commands
    compileOnly("dev.jorel:commandapi-paper-core:12.1.0")
    compileOnly("com.sk89q.worldedit:worldedit-core:7.4.7-SNAPSHOT")
    compileOnly("com.sk89q.worldedit:worldedit-bukkit:7.4.7-SNAPSHOT")
    // compileOnly("com.fastasyncworldedit:FastAsyncWorldEdit-Core:2.16.3")
    // compileOnly("com.fastasyncworldedit:FastAsyncWorldEdit-Bukkit:2.16.3") { isTransitive = false }
    // Permissions
    compileOnly("com.platymuus:bukkit-permissions:2.5-SuCraft")
    // WorldEdit
    // WorldGuard
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.22")
}

tasks.withType<KotlinCompile> {
    compilerOptions.jvmTarget = JvmTarget.JVM_25
}

// Test

tasks.getByName<Test>("test") {
    useJUnitPlatform()
}

// Bukkit plugin

tasks {
    processResources {
        val props = mapOf(
            "version" to version,
            "description" to project.description,
            "apiVersion" to "\"${project.providers.gradleProperty("apiVersion").get()}\"",
        )
        filesMatching("paper-plugin.yml") {
            expand(props)
        }
    }
}
