repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

plugins {
    id("java-library")
}

dependencies {
    compileOnly("org.sucraft.suki:suki-api:26.4-R0.1-SNAPSHOT")
}

group = "com.platymuus"
version = "2.5-SuCraft"
