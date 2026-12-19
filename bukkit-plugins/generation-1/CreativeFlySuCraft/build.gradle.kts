repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

plugins {
    id("java-library")
}

dependencies {
    compileOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT")
    compileOnly("org.sucraft.ideallogbook:IdealLogbook:x.2.0-SNAPSHOT")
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
