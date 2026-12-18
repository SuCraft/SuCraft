repositories {
    // SuCraft start - Skip private repository
    // maven("https://nexus.sirblobman.xyz/private/") {
    //     credentials {
    //         username = rootProject.ext.get("mavenUsername") as String
    //         password = rootProject.ext.get("mavenPassword") as String
    //     }
    // }
    // SuCraft end - Skip private repository
    maven("https://repo.papermc.io/repository/maven-public/") // SuCraft - Use our own Bukkit API
}

dependencies {
    compileOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT") // SuCraft - Use our own Bukkit API
    compileOnly("org.apache.commons:commons-lang3:3.22.0") // SuCraft - Use updated Apache dependency
}
