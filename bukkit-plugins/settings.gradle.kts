rootProject.name = "sucraft-monorepo"

includeBuild("../minecraft-server-software") {
    dependencySubstitution {
        substitute(module("org.sucraft.suki:suki-api"))
            .using(project(":suki-api"))
        substitute(module("org.sucraft.suki:suki-server"))
            .using(project(":suki-server"))
    }
}

includeBuild("forked/CoreProtect") { name = "CoreProtect"}
includeBuild("forked/PermissionsBukkit") { name = "permissions-bukkit"}
includeBuild("generation-4/Suteki") { name = "Suteki" }
includeBuild("generation-5/Sushi") { name = "Sushi" }
