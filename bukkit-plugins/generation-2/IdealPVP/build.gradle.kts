repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://maven.enginehub.org/repo/")
}

plugins {
    id("java-library")
}

dependencies {
    // Suki
    compileOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT")
    // External plugins
    compileOnly("com.sk89q.worldedit:worldedit-core:7.4.7-SNAPSHOT")
    compileOnly("com.sk89q.worldedit:worldedit-bukkit:7.4.7-SNAPSHOT")
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.22")
}

tasks {
    processResources {
        val props = mapOf(
            "version" to version,
            "description" to project.description,
            "apiVersion" to "\"${project.providers.gradleProperty("apiVersion").get()}\"",
        )
        filesMatching("plugin.yml") {
            expand(props)
        }
    }
}
