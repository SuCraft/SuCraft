repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

plugins {
    id("java-library")
}

dependencies {
    // Suki
    compileOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT")
    // Own libraries
    compileOnly("nl.martijnmuijsers.utils:MartijnsMinecraftUtils:0.0.2-SNAPSHOT")
    // Own plugins
    compileOnly("org.sucraft.suteki:Suteki:0.3-SNAPSHOT")
    compileOnly("nl.martijnmuijsers.utils:MartijnsUtilsWrapper:x.3.0-SNAPSHOT")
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
