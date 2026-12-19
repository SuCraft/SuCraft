repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://libraries.minecraft.net")
    maven("https://maven.enginehub.org/repo/")
    maven("https://repo.codemc.org/repository/maven-public/")
    maven("https://repo.onarandombox.com/content/groups/public/")
    mavenLocal()
}

plugins {
    id("java-library")
}

// Quickly publish CoreProtect to maven local during configuration
if (!project.layout.projectDirectory.file("../../../forked/CoreProtect/target/CoreProtect-25.0-SuCraft.jar").asFile.exists()) {
    logger.lifecycle("Publishing CoreProtect to Maven local for MartijnsMinecraftUtils")
    val isWindows = System.getProperty("os.name").lowercase().contains("win")
    (if (isWindows) ProcessBuilder("cmd.exe", "/c", "mvn.cmd", "install") else ProcessBuilder("mvn", "install"))
        .directory(project.layout.projectDirectory.dir("../../forked/CoreProtect").asFile)
        .start()
        .waitFor()
        .let { if (it != 0) throw IllegalStateException("Maven install task for CoreProtect was not successful") }
}

dependencies {
    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")
    testCompileOnly("org.projectlombok:lombok:1.18.48")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.48")
    // Own libraries
    compileOnly("nl.martijnmuijsers.utils:MartijnsGeneralUtils:0.0.2-SNAPSHOT")
    compileOnly("nl.martijnmuijsers.utils:MartijnsRegularBackups:0.0.2-SNAPSHOT")
    compileOnly("nl.martijnmuijsers.utils:MartijnsSerializeIntoSQL:0.0.2-SNAPSHOT")
    // Own plugins
    compileOnly("org.sucraft.suteki:Suteki:0.3-SNAPSHOT")
    // compileOnly("org.sucraft.suteki:Sushi:0.1-SNAPSHOT")
    compileOnly("net.coreprotect:CoreProtect:25.0-SuCraft")
    compileOnly("com.griefcraft:lwc:2.5.0-SuCraft")
    // Suki
    compileOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT")
    compileOnly("org.sucraft.suki:suki-server:26.4-R0.1-SNAPSHOT")
    // Utility libraries
    compileOnly("org.json:json:20261213")
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.5.0")
    compileOnly("com.mojang:datafixerupper:10.0.21")
    // External plugins
    compileOnly("com.sk89q.worldedit:worldedit-core:7.4.7-SNAPSHOT")
    compileOnly("com.sk89q.worldedit:worldedit-bukkit:7.4.7-SNAPSHOT")
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.22")
    compileOnly("net.skinsrestorer:skinsrestorer-api:15.12.6")
    compileOnly("org.mvplugins.multiverse.core:multiverse-core:5.9.0")
}
