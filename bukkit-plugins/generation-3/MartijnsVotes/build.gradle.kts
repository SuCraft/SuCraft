repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
}

plugins {
    id("java-library")
}

dependencies {
    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")
    testCompileOnly("org.projectlombok:lombok:1.18.48")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.48")
    // Suki
    compileOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT")
    // Own libraries
    compileOnly("nl.martijnmuijsers.utils:MartijnsMinecraftUtils:0.0.2-SNAPSHOT")
    compileOnly("nl.martijnmuijsers.utils:MartijnsSerializeIntoSQL:0.0.2-SNAPSHOT")
    // Own plugins
    compileOnly("org.sucraft.martijnsrewardtokens:MartijnsRewardTokens:x.3.0-SNAPSHOT")
    // External plugins
    compileOnly("com.github.NuVotifier.NuVotifier:nuvotifier-bukkit:2.6.0")
    // Utility libraries
    compileOnly("org.json:json:20261213")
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
