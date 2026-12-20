repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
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
    compileOnly("org.sucraft.suki:suki-server:26.4-R0.1-SNAPSHOT")
    // Own libraries
    compileOnly("nl.martijnmuijsers.utils:MartijnsGeneralUtils:0.0.2-SNAPSHOT")
    compileOnly("nl.martijnmuijsers.utils:MartijnsMinecraftUtils:0.0.2-SNAPSHOT")
    compileOnly("nl.martijnmuijsers.utils:MartijnsSerializeIntoSQL:0.0.2-SNAPSHOT")
    // Own plugins
    compileOnly("org.sucraft.sushi:Sushi:0.1-SNAPSHOT")
    compileOnly("org.sucraft.suteki:Suteki:0.3-SNAPSHOT")
    compileOnly("org.sucraft.martijnseconomy:MartijnsEconomy:x.3.0-SNAPSHOT")
    compileOnly("org.sucraft.martijnshomes:MartijnsHomes:x.3.0-SNAPSHOT")
    compileOnly("org.sucraft.martijnswarps:MartijnsWarps:x.3.0-SNAPSHOT")
    compileOnly("com.griefcraft:lwc:2.5.0-SuCraft")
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
