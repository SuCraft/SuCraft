repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

plugins {
    id("java-library")
    id("com.gradleup.shadow") version "9.4.1"
}

dependencies {
    // Suki
    compileOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT")
    // Own libraries
    implementation("nl.martijnmuijsers.utils:MartijnsGeneralUtils:0.0.2-SNAPSHOT")
    implementation("nl.martijnmuijsers.utils:MartijnsMinecraftUtils:0.0.2-SNAPSHOT")
    implementation("nl.martijnmuijsers.utils:MartijnsRegularBackups:0.0.2-SNAPSHOT")
    implementation("nl.martijnmuijsers.utils:MartijnsSerializeIntoSQL:0.0.2-SNAPSHOT")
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
