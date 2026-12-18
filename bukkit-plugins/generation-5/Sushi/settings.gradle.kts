pluginManagement {
    repositories {
        maven {
            name = "Paper"
            url = uri("https://repo.papermc.io/repository/maven-public/")
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "Sushi"

includeBuild("datagen")
