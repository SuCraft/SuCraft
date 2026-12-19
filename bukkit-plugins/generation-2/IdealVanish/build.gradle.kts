repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    mavenLocal()
}

plugins {
    id("java-library")
}

// Quickly publish CoreProtect to maven local during configuration
if (!project.layout.projectDirectory.file("../../forked/CoreProtect/target/CoreProtect-25.0-SuCraft.jar").asFile.exists()) {
    logger.lifecycle("Publishing CoreProtect to Maven local for IdealVanish")
    val isWindows = System.getProperty("os.name").lowercase().contains("win")
    (if (isWindows) ProcessBuilder("cmd.exe", "/c", "mvn.cmd", "install") else ProcessBuilder("mvn", "install"))
        .directory(project.layout.projectDirectory.dir("../../forked/CoreProtect").asFile)
        .start()
        .waitFor()
        .let { if (it != 0) throw IllegalStateException("Maven install task for CoreProtect was not successful") }
}

dependencies {
    // Suki
    compileOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT")
    // Own plugins
    compileOnly("org.sucraft.ideallogbook:IdealLogbook:x.2.0-SNAPSHOT")
    // External plugins
    compileOnly("net.coreprotect:CoreProtect:25.0-SuCraft")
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
