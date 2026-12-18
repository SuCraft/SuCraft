java {
    // SuCraft start - Use modern Java
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
    // SuCraft end - Use modern Java
}

repositories {
    // SuCraft start - Use our own Bukkit API
    // maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    // maven("https://oss.sonatype.org/content/repositories/snapshots/")
    maven("https://repo.papermc.io/repository/maven-public/")
    // SuCraft end - Use our own Bukkit API
}

dependencies {
    compileOnly(project(":abstract"))
    compileOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT") // SuCraft - Use our own Bukkit API
}
