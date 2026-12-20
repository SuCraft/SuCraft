rootProject.name = "sucraft-monorepo"

includeBuild("../minecraft-server-software") {
    dependencySubstitution {
        substitute(module("org.sucraft.suki:suki-api"))
            .using(project(":suki-api"))
        substitute(module("org.sucraft.suki:suki-server"))
            .using(project(":suki-server"))
    }
}

includeBuild("forked/Colored-Signs") { name = "Colored-Signs"}
includeBuild("forked/CoreProtect") { name = "CoreProtect"}
includeBuild("forked/LWCX") { name = "LWCX"}
includeBuild("forked/PermissionsBukkit") { name = "permissions-bukkit"}
includeBuild("generation-1/CreativeFlySuCraft") { name = "CreativeFlySuCraft" }
includeBuild("generation-1/PetProtect") { name = "PetProtect" }
includeBuild("generation-2/DonatorManagement") { name = "DonatorManagement" }
includeBuild("generation-2/IdealDeath") { name = "IdealDeath" }
includeBuild("generation-2/IdealLogbook") { name = "IdealLogbook" }
includeBuild("generation-2/IdealMobMoney") { name = "IdealMobMoney" }
includeBuild("generation-2/IdealMobSpawners") { name = "IdealMobSpawners" }
includeBuild("generation-2/IdealPlayerInfo") { name = "IdealPlayerInfo" }
includeBuild("generation-2/IdealPVP") { name = "IdealPVP" }
includeBuild("generation-2/IdealServerInfo") { name = "IdealServerInfo" }
includeBuild("generation-2/IdealVanish") { name = "IdealVanish" }
includeBuild("generation-3/MartijnsAchievements") { name = "MartijnsAchievements" }
includeBuild("generation-3/MartijnsChat") { name = "MartijnsChat" }
includeBuild("generation-3/MartijnsEconomy") { name = "MartijnsEconomy" }
includeBuild("generation-3/MartijnsHealing") { name = "MartijnsHealing" }
includeBuild("generation-3/MartijnsHomes") { name = "MartijnsHomes" }
includeBuild("generation-3/MartijnsNoSnowOrIceFormation") { name = "MartijnsNoSnowOrIceFormation" }
includeBuild("generation-3/MartijnsPortals") { name = "MartijnsPortals" }
includeBuild("generation-3/MartijnsProtectNonBlockThings") { name = "MartijnsProtectNonBlockThings" }
includeBuild("generation-3/MartijnsQueries") { name = "MartijnsQueries" }
includeBuild("generation-3/MartijnsRewardTokens") { name = "MartijnsRewardTokens" }
includeBuild("generation-3/MartijnsShops") { name = "MartijnsShops" }
includeBuild("generation-3/MartijnsTeleport") { name = "MartijnsTeleport" }
includeBuild("generation-3/MartijnsTimeAndWeather") { name = "MartijnsTimeAndWeather" }
includeBuild("generation-3/MartijnsTrust") { name = "MartijnsTrust" }
includeBuild("generation-3/MartijnsUtils/GeneralUtils") { name = "MartijnsGeneralUtils" }
includeBuild("generation-3/MartijnsUtils/MinecraftUtils") { name = "MartijnsMinecraftUtils" }
includeBuild("generation-3/MartijnsUtils/RegularBackups") { name = "MartijnsRegularBackups" }
includeBuild("generation-3/MartijnsUtils/SerializeIntoSQL") { name = "MartijnsSerializeIntoSQL" }
includeBuild("generation-3/MartijnsUtils/WrapperPlugin") { name = "MartijnsUtilsWrapper" }
includeBuild("generation-3/MartijnsVotes") { name = "MartijnsVotes" }
includeBuild("generation-3/MartijnsWarps") { name = "MartijnsWarps" }
includeBuild("generation-3/PlaytimeCount") { name = "PlaytimeCount" }
includeBuild("generation-4/Suteki") { name = "Suteki" }
includeBuild("generation-5/Sushi") { name = "Sushi" }
