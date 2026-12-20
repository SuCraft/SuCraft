import java.io.InputStream
import java.net.URI
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.nio.file.attribute.PosixFilePermission
import java.security.MessageDigest
import java.util.Scanner
import kotlin.io.path.createParentDirectories
import kotlin.io.path.exists
import kotlin.io.path.fileSize
import kotlin.io.path.getLastModifiedTime
import kotlin.io.path.inputStream
import kotlin.io.path.pathString
import kotlin.io.path.readBytes
import kotlin.io.path.relativeTo
import kotlin.io.path.writeBytes

fun InputStream.redirectTo(consumer: (String) -> Unit) {
    Thread {
        Scanner(this@redirectTo).apply {
            while (hasNextLine()) consumer(nextLine())
        }
    }.start()
}

fun Process.redirectInfoToGradleOutput() = apply {
    inputStream.redirectTo(logger::lifecycle)
}

fun Process.redirectErrorToGradleOutput() = apply {
    errorStream.redirectTo(logger::warn)
}

fun Process.redirectOutputToGradleOutput() = apply {
    redirectInfoToGradleOutput()
    redirectErrorToGradleOutput()
}

val isWindows = System.getProperty("os.name").lowercase().contains("win")

fun sha256(data: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256")
    digest.update(data)
    return digest.digest().joinToString("") { "%02x".format(it) }
}

fun sha256(file: java.nio.file.Path) =
    sha256(file.inputStream().readAllBytes())

fun gitDiff(file1: java.nio.file.Path, file2: java.nio.file.Path): String {
    val process = ProcessBuilder(
        "git", "diff", "--no-index", "--",
        file1.toAbsolutePath().toString(),
        file2.toAbsolutePath().toString()
    ).start().redirectErrorToGradleOutput()
    val output = process.inputStream.bufferedReader().readText().trim()
    val exitCode = process.waitFor()
    if (exitCode <= 1) return output
    throw IllegalStateException("Git diff failed")
}

val lastUpdateGitRefFile: File = layout.projectDirectory.file(".gradle/caches/scaffolding/last_git_ref.txt").asFile

fun getCurrentGitRef(): String {
    val process = ProcessBuilder(
        "git", "rev-parse", "--short", "HEAD"
    ).directory(layout.projectDirectory.asFile.parentFile).start()
    val output = process.inputStream.bufferedReader().readText().trim()
    val exitCode = process.waitFor()
    if (exitCode == 0) return output
    throw IllegalStateException("Could not determine current git ref")
}

fun needsNewUpdateDueToGitRefChange() =
    !lastUpdateGitRefFile.exists() || lastUpdateGitRefFile.readText().trim() != getCurrentGitRef()

fun replaceLastUpdateGitRef() {
    lastUpdateGitRefFile.parentFile.mkdirs()
    lastUpdateGitRefFile.writeText(getCurrentGitRef())
}

val runDirectory: File = project.layout.projectDirectory.file("../run").asFile

abstract class FileToUpdate(
    val targetPath: String,
    val intendedSha256Hash: String? = null,
    val alwaysUpdate: Boolean = false
) {

    fun targetFile(): java.nio.file.Path = runDirectory.resolve(targetPath).toPath()

    open fun needToUpdate() =
        alwaysUpdate || !targetFile().exists()

    abstract fun update()

}

open class FileToUpdateFromSourceFile(
    targetPath: String,
    val sourcePath: String,
    intendedSha256Hash: String? = null,
    alwaysUpdate: Boolean = false
) : FileToUpdate(targetPath, intendedSha256Hash, alwaysUpdate) {

    fun sourceFile(): java.nio.file.Path = project.layout.projectDirectory.file(sourcePath).asFile.toPath()

    open fun createSourceFile() {}

    override fun update() {
        createSourceFile()
        Files.copy(
            sourceFile(),
            targetFile(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.COPY_ATTRIBUTES
        )
    }

}

class FileToUpdateFromIncludedSourceFile(
    targetPath: String,
    sourcePath: String,
    alwaysCopy: Boolean = false
) : FileToUpdateFromSourceFile(targetPath, sourcePath, null, alwaysCopy) {

    override fun needToUpdate(): Boolean {
        if (super.needToUpdate()) return true
        val targetFile = targetFile()
        val sourceFile = sourceFile()
        if (sourceFile.fileSize() != targetFile.fileSize()) return true
        if (sourceFile.getLastModifiedTime() != targetFile.getLastModifiedTime()) return true
        return needsNewUpdateDueToGitRefChange()
    }

}

abstract class FileToUpdateByExecuting(
    targetPath: String,
    sourcePathFromProjectRoot: String,
    alwaysExecute: Boolean = false
) : FileToUpdateFromSourceFile(targetPath, "../$sourcePathFromProjectRoot", null, alwaysExecute) {

    override fun needToUpdate(): Boolean {
        if (super.needToUpdate()) return true
        val sourceFile = sourceFile()
        if (!sourceFile.exists()) return true
        val targetFile = targetFile()
        if (sourceFile.fileSize() != targetFile.fileSize()) return true
        if (sourceFile.getLastModifiedTime() != targetFile.getLastModifiedTime()) return true
        return needsNewUpdateDueToGitRefChange()
    }

}

class FileToUpdateByGradleTask(
    targetPath: String,
    sourcePathFromProjectRoot: String,
    val gradleTask: String,
    alwaysUpdate: Boolean = false
) : FileToUpdateByExecuting(targetPath, sourcePathFromProjectRoot, alwaysUpdate) {

    override fun createSourceFile() {
        logger.lifecycle("Performing Gradle task: $gradleTask")
        (if (isWindows) ProcessBuilder("cmd.exe", "/c", "gradlew.bat", gradleTask) else ProcessBuilder(
            "./gradlew",
            gradleTask
        ))
            .directory(project.layout.projectDirectory.asFile.parentFile)
            .start()
            .redirectOutputToGradleOutput()
            .waitFor()
            .let { if (it != 0) throw IllegalStateException("Gradle task \"$gradleTask\" was not successful") }
    }

}

class FileToUpdateByMavenPackage(
    targetPath: String,
    sourcePathFromProjectRoot: String,
    val mavenDirectory: String,
    alwaysUpdate: Boolean = false
) : FileToUpdateByExecuting(targetPath, sourcePathFromProjectRoot, alwaysUpdate) {

    override fun createSourceFile() {
        logger.lifecycle("Performing Maven package: $mavenDirectory")
        (if (isWindows) ProcessBuilder("cmd.exe", "/c", "mvn.cmd", "package") else ProcessBuilder("mvn", "package"))
            .directory(project.layout.projectDirectory.asFile.parentFile.resolve(mavenDirectory))
            .start()
            .redirectOutputToGradleOutput()
            .waitFor()
            .let { if (it != 0) throw IllegalStateException("Maven package task \"$mavenDirectory\" was not successful") }
    }

}

class FileToUpdateByDownloading(
    targetPath: String,
    val sourceURL: String,
    intendedSha256Hash: String? = null,
    alwaysUpdate: Boolean = false
) : FileToUpdate(targetPath, intendedSha256Hash, alwaysUpdate) {

    override fun needToUpdate(): Boolean {
        if (super.needToUpdate()) return true
        if (sha256(targetFile()) != intendedSha256Hash) return true
        return false
    }

    override fun update() {
        logger.lifecycle("Downloading: $sourceURL")
        val contents = URI.create(sourceURL).toURL().openStream().readAllBytes()
        if (intendedSha256Hash != null && sha256(contents) != intendedSha256Hash) {
            throw IllegalStateException("Downloaded file hash does not match expected for target file: $targetPath")
        }
        targetFile().writeBytes(contents)
    }

}

val targetFiles = arrayListOf(
    FileToUpdateByGradleTask(
        "minecraft-server/server.jar",
        "minecraft-server-software/suki-server/build/libs/suki-bundler-26.4-R0.1-SNAPSHOT.jar",
        ":minecraft-server-software:suki-server:createBundlerJar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/ColoredSigns.jar",
        "bukkit-plugins/forked/Colored-Signs/plugin/build/libs/ColoredSigns-6.3.1-SuCraft.jar",
        ":plugins:Colored-Signs:plugin:shadowJar"
    ),
    FileToUpdateByMavenPackage(
        "minecraft-server/plugins/CoreProtect.jar",
        "bukkit-plugins/forked/CoreProtect/target/CoreProtect-25.0-SuCraft.jar",
        "bukkit-plugins/forked/CoreProtect"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/LWCX.jar",
        "bukkit-plugins/forked/LWCX/build/libs/LWC-Paper-2.5.0-SuCraft.jar",
        ":plugins:LWCX:shadowJar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/PermissionsBukkit.jar",
        "bukkit-plugins/forked/PermissionsBukkit/build/libs/bukkit-permissions-2.5-SuCraft.jar",
        ":plugins:permissions-bukkit:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/CreativeFlySuCraft.jar",
        "bukkit-plugins/generation-1/CreativeFlySuCraft/build/libs/CreativeFlySuCraft-2.0-SNAPSHOT.jar",
        ":plugins:CreativeFlySuCraft:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/PetProtect.jar",
        "bukkit-plugins/generation-1/PetProtect/build/libs/PetProtect-x.4.0-SNAPSHOT.jar",
        ":plugins:PetProtect:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/DonatorManagement.jar",
        "bukkit-plugins/generation-2/DonatorManagement/build/libs/DonatorManagement-x.3.0-SNAPSHOT.jar",
        ":plugins:DonatorManagement:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/IdealDeath.jar",
        "bukkit-plugins/generation-2/IdealDeath/build/libs/IdealDeath-x.3.0-SNAPSHOT.jar",
        ":plugins:IdealDeath:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/IdealLogbook.jar",
        "bukkit-plugins/generation-2/IdealLogbook/build/libs/IdealLogbook-x.2.0-SNAPSHOT.jar",
        ":plugins:IdealLogbook:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/IdealMobMoney.jar",
        "bukkit-plugins/generation-2/IdealMobMoney/build/libs/IdealMobMoney-x.3.0-SNAPSHOT.jar",
        ":plugins:IdealMobMoney:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/IdealMobSpawners.jar",
        "bukkit-plugins/generation-2/IdealMobSpawners/build/libs/IdealMobSpawners-x.6.0-SNAPSHOT.jar",
        ":plugins:IdealMobSpawners:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/IdealPlayerInfo.jar",
        "bukkit-plugins/generation-2/IdealPlayerInfo/build/libs/IdealPlayerInfo-x.3.0-SNAPSHOT.jar",
        ":plugins:IdealPlayerInfo:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/IdealPVP.jar",
        "bukkit-plugins/generation-2/IdealPVP/build/libs/IdealPVP-x.2.0-SNAPSHOT.jar",
        ":plugins:IdealPVP:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/IdealServerInfo.jar",
        "bukkit-plugins/generation-2/IdealServerInfo/build/libs/IdealServerInfo-x.2.0-SNAPSHOT.jar",
        ":plugins:IdealServerInfo:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/IdealVanish.jar",
        "bukkit-plugins/generation-2/IdealVanish/build/libs/IdealVanish-x.2.0-SNAPSHOT.jar",
        ":plugins:IdealVanish:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsAchievements.jar",
        "bukkit-plugins/generation-3/MartijnsAchievements/build/libs/MartijnsAchievements-x.4.0-SNAPSHOT.jar",
        ":plugins:MartijnsAchievements:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsChat.jar",
        "bukkit-plugins/generation-3/MartijnsChat/build/libs/MartijnsChat-x.3.0-SNAPSHOT.jar",
        ":plugins:MartijnsChat:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsEconomy.jar",
        "bukkit-plugins/generation-3/MartijnsEconomy/build/libs/MartijnsEconomy-x.3.0-SNAPSHOT.jar",
        ":plugins:MartijnsEconomy:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsHealing.jar",
        "bukkit-plugins/generation-3/MartijnsHealing/build/libs/MartijnsHealing-x.3.0-SNAPSHOT.jar",
        ":plugins:MartijnsHealing:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsHomes.jar",
        "bukkit-plugins/generation-3/MartijnsHomes/build/libs/MartijnsHomes-x.3.0-SNAPSHOT.jar",
        ":plugins:MartijnsHomes:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsNoSnowOrIceFormation.jar",
        "bukkit-plugins/generation-3/MartijnsNoSnowOrIceFormation/build/libs/MartijnsNoSnowOrIceFormation-x.3.0-SNAPSHOT.jar",
        ":plugins:MartijnsNoSnowOrIceFormation:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsPortals.jar",
        "bukkit-plugins/generation-3/MartijnsPortals/build/libs/MartijnsPortals-x.5.0-SNAPSHOT.jar",
        ":plugins:MartijnsPortals:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsProtectNonBlockThings.jar",
        "bukkit-plugins/generation-3/MartijnsProtectNonBlockThings/build/libs/MartijnsProtectNonBlockThings-x.2.0-SNAPSHOT.jar",
        ":plugins:MartijnsProtectNonBlockThings:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsQueries.jar",
        "bukkit-plugins/generation-3/MartijnsQueries/build/libs/MartijnsQueries-x.1.0-SNAPSHOT.jar",
        ":plugins:MartijnsQueries:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsRewardTokens.jar",
        "bukkit-plugins/generation-3/MartijnsRewardTokens/build/libs/MartijnsRewardTokens-x.3.0-SNAPSHOT.jar",
        ":plugins:MartijnsRewardTokens:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsShops.jar",
        "bukkit-plugins/generation-3/MartijnsShops/build/libs/MartijnsShops-x.3.0-SNAPSHOT.jar",
        ":plugins:MartijnsShops:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsTeleport.jar",
        "bukkit-plugins/generation-3/MartijnsTeleport/build/libs/MartijnsTeleport-x.3.0-SNAPSHOT.jar",
        ":plugins:MartijnsTeleport:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsTimeAndWeather.jar",
        "bukkit-plugins/generation-3/MartijnsTimeAndWeather/build/libs/MartijnsTimeAndWeather-x.2.0-SNAPSHOT.jar",
        ":plugins:MartijnsTimeAndWeather:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsTrust.jar",
        "bukkit-plugins/generation-3/MartijnsTrust/build/libs/MartijnsTrust-x.2.0-SNAPSHOT.jar",
        ":plugins:MartijnsTrust:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsUtils.jar",
        "bukkit-plugins/generation-3/MartijnsUtils/WrapperPlugin/build/libs/MartijnsUtilsWrapper-x.3.0-SNAPSHOT-all.jar",
        ":plugins:MartijnsutilsWrapper:shadowJar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsVotes.jar",
        "bukkit-plugins/generation-3/MartijnsVotes/build/libs/MartijnsVotes-x.2.0-SNAPSHOT.jar",
        ":plugins:MartijnsVotes:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/MartijnsWarps.jar",
        "bukkit-plugins/generation-3/MartijnsWarps/build/libs/MartijnsWarps-x.3.0-SNAPSHOT.jar",
        ":plugins:MartijnsWarps:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/PlaytimeCount.jar",
        "bukkit-plugins/generation-3/PlaytimeCount/build/libs/PlaytimeCount-x.2.0-SNAPSHOT.jar",
        ":plugins:PlaytimeCount:jar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/Suteki.jar",
        "bukkit-plugins/generation-4/Suteki/build/libs/Suteki-0.3-SNAPSHOT-all.jar",
        ":plugins:Suteki:shadowJar"
    ),
    FileToUpdateByGradleTask(
        "minecraft-server/plugins/Sushi.jar",
        "bukkit-plugins/generation-5/Sushi/build/libs/Sushi-0.1-SNAPSHOT-all.jar",
        ":plugins:Sushi:shadowJar"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/ColorText.jar",
        // Check updates at: https://github.com/Dimianas/ColorText/releases
        "https://github.com/Dimianas/ColorText/releases/download/1.0/ColorText-1.0.jar",
        "0aeaebc97e798e36a77b79b9528cf459fa1b6c0b65820e97439ca3d8402cec32"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/CommandAPI.jar",
        // Check updates at: https://github.com/CommandAPI/CommandAPI/releases
        "https://github.com/CommandAPI/CommandAPI/releases/download/12.1.0/CommandAPI-12.1.0-Paper.jar",
        "ab48e55fd06264dd239cf015b501936cb50eb6c38d967fbffca6c91a48064049"
    ),
    // FileToUpdateByDownloading(
    //     "minecraft-server/plugins/EasyArmorStands.jar",
    //     // Check updates at: https://modrinth.com/plugin/easyarmorstands/versions
    //     "https://cdn.modrinth.com/data/8DDI76SG/versions/YIdwIece/EasyArmorStands-3.3.2.jar?mr_download_reason=standalone",
    //     // ""
    // ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/ImageFrame.jar",
        // Check updates at: https://hangar.papermc.io/LOOHP/ImageFrame/versions
        "https://hangarcdn.papermc.io/plugins/LOOHP/ImageFrame/versions/2026.1.6/PAPER/ImageFrame-2026.1.6.0.jar",
        "16f34cca7dbe363f6bc264af641b5ec945a8a475c3e8d61db8ae2173d3a34d4f"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/InventoryRollbackPlus.jar",
        // Check updates at: https://modrinth.com/plugin/inventoryrollbackplus/versions
        "https://cdn.modrinth.com/data/XWKWAzd8/versions/XwGZ4WVN/InventoryRollbackPlus-1.8.6.jar?mr_download_reason=standalone",
        "3b31bb96ec8721920949b0f3dd438406bbb4df3b481031be9ff63c529c1d0f71"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/Multiverse-Core.jar",
        // Check updates at: https://github.com/Multiverse/Multiverse-Core/releases
        "https://github.com/Multiverse/Multiverse-Core/releases/download/5.9.0-pre/multiverse-core-5.9.0-pre.jar",
        "74db1f786c6e67abb858dc5cabcac501fcdbd2ce717455f3693f3befc521952b"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/Multiverse-NetherPortals.jar",
        // Check updates at: https://github.com/Multiverse/Multiverse-NetherPortals/releases
        "https://github.com/Multiverse/Multiverse-NetherPortals/releases/download/5.1.0/multiverse-netherportals-5.1.0.jar",
        "a4b3750970b5b710aa942baaff07a8fcef56802cf286b9dcda7e69dd904492cc"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/Multiverse-Portals.jar",
        // Check updates at: https://github.com/Multiverse/Multiverse-Portals/releases
        "https://github.com/Multiverse/Multiverse-Portals/releases/download/5.3.0/multiverse-portals-5.3.0.jar",
        "345f0f296bb54e1fd98494260f93fb1ab97ba92f8ad7f6bfba129ea90021ea8d"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/nuvotifier.jar",
        // Check updates at: https://github.com/NuVotifier/NuVotifier/releases
        "https://github.com/NuVotifier/NuVotifier/releases/download/v2.7.3/nuvotifier.jar",
        "5fe5457e9ba7989dc9446f522a690e4e877236ba2fc5e90ed66fad33d3c69f39"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/OldGenerator.jar",
        // Check updates at: https://hangar.papermc.io/Spottedleaf/OldGenerator/versions
        "https://hangarcdn.papermc.io/plugins/Spottedleaf/OldGenerator/versions/1.2.0/PAPER/oldgenerator-1.2.0.jar",
        "2ec8936c4e8ae515be3a193fe55db654f3c6f4bc40f434df515bd499e069365a"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/PacketWrapper.jar",
        // Check updates at: https://github.com/lukalt/PacketWrapper/releases
        "https://github.com/lukalt/PacketWrapper/releases/download/2.2.1-1.20/PacketWrapper.jar",
        "4117b30241c18e5dcf577fccecc45d702c3f790a46225a05286245c50edf18d4"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/PlaceholderAPI.jar",
        // Check updates at: https://github.com/PlaceholderAPI/PlaceholderAPI/releases
        "https://github.com/PlaceholderAPI/PlaceholderAPI/releases/download/2.12.3/PlaceholderAPI-2.12.3.jar",
        "fde03259f5af6938f3c33eeb4d814000a1adabf1d2304ce14970be81f609a437"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/ProtocolLib.jar",
        // Check updates at: https://ci.dmulloy2.net/job/ProtocolLib/
        "https://ci.dmulloy2.net/job/ProtocolLib/779/artifact/build/libs/ProtocolLib.jar",
        "aa35fdddb288c0d76838605e5af8d5f86fd90af85c4835212158ef0c0ce8ce5c"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/SeeU.jar",
        // Check updates at: https://modrinth.com/plugin/seeu/versions
        "https://cdn.modrinth.com/data/coyNPDey/versions/dFjv1rbl/seeu-paper-26.3-0.9.6.jar?mr_download_reason=standalone",
        "a407da6c10d63de851f11e04257e69dc05fbfb4398ca1dcf18d72d9888221907"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/SkinsRestorer.jar",
        // Check updates at: https://github.com/SkinsRestorer/SkinsRestorer/releases
        "https://github.com/SkinsRestorer/SkinsRestorer/releases/download/15.12.7/SkinsRestorer.jar",
        "d0e39d8bb2032e53a23ef9c9fc19bc2b8d0c08a130e28a77a9754089b4a1ccc3"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/UltimateAdvancementAPI.jar",
        // Check updates at: https://hangar.papermc.io/DevHeim/UltimateAdvancementAPI/versions
        "https://hangarcdn.papermc.io/plugins/DevHeim/UltimateAdvancementAPI/versions/3.0.0-beta-4/PAPER/UltimateAdvancementAPI-Plugin-3.0.0-beta-4.jar",
        "8be40e20c41a057d3d71f037474e6d829a4935d422756d63d9f16a584b5cd2fe"
    ),
    // FileToUpdateByDownloading(
    //     "minecraft-server/plugins/Voxy.jar",
    //     // Check updates at: https://modrinth.com/plugin/voxy-server-side/versions
    //     "https://cdn.modrinth.com/data/84zcagOb/versions/bjO69Vv4/voxy-server-side-paper.jar?mr_download_reason=standalone&mr_game_version=26.3&mr_loader=paper",
    //     "57b5869f351c2e21b5c2e0556588b0c754de6afd76afad6e718591285c387b10"
    // ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/WorldEdit.jar",
        // Check updates at: https://hangar.papermc.io/EngineHub/WorldEdit/versions
        "https://hangarcdn.papermc.io/plugins/EngineHub/WorldEdit/versions/7.4.7-beta-01/PAPER/worldedit-bukkit-7.4.7-beta-01.jar",
        "2c93b35abf43251dc82f07cdf22fc1c9496498228359a31267b797970ad0883e"
    ),
    FileToUpdateByDownloading(
        "minecraft-server/plugins/WorldGuard.jar",
        // Check updates at: https://modrinth.com/plugin/worldguard/versions
        "https://cdn.modrinth.com/data/DKY9btbd/versions/dsmlZDF4/worldguard-bukkit-7.0.22.jar?mr_download_reason=standalone",
        "63cd44720f57312dc23bdeddab8996c4a9453f977ed7fece546fedb916e42291"
    )
)
val baseFilesFolderName = "files"
val secretFilesFolderName = "secret-files"
for (secret in arrayOf(false, true)) {
    val filesFolderName = if (secret) secretFilesFolderName else baseFilesFolderName
    val filesFolder = project.layout.projectDirectory.file(filesFolderName).asFile
    filesFolder.walkTopDown().toList().filter { it.isFile }.forEach { file ->
        val relativePath = file.relativeTo(filesFolder).path
        if (secret || !project.layout.projectDirectory.file("${secretFilesFolderName}/${relativePath}").asFile.exists()) {
            targetFiles += FileToUpdateFromIncludedSourceFile(relativePath, "$filesFolderName/$relativePath")
        }
    }
}

fun ByteArray.isValidUtf8() = try {
    StandardCharsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT)
        .decode(ByteBuffer.wrap(this))
    true
} catch (_: Exception) {
    false
}

fun normalizeFileContentsForDirectChangeComparison(file: java.nio.file.Path): ByteArray {
    val contents = file.readBytes()
    if (!contents.isValidUtf8()) return contents // For binary files
    var contentsAsString = String(contents)
        .replace("\r", "") // Remove all carriage returns
    // Replace whitespace before end of line
    while (true) {
        val newContentsAsString = contentsAsString.replace("[\r\t\n ]+\n".toRegex(), "\n")
        if (newContentsAsString == contentsAsString) {
            break
        }
        contentsAsString = newContentsAsString
    }
    return contentsAsString.toByteArray()
}

tasks.register("printDirectFileChanges") {
    group = "scaffolding"
    doFirst {
        targetFiles.mapNotNull { it as? FileToUpdateFromIncludedSourceFile }.forEach {
            if (!it.targetFile().exists()) {
                println("Deleted file: ${it.targetPath}")
                println()
            } else if (
                sha256(normalizeFileContentsForDirectChangeComparison(it.sourceFile())) !=
                sha256(normalizeFileContentsForDirectChangeComparison(it.targetFile()))
            ) {
                println("Changed file: ${it.targetPath}")
                println(gitDiff(it.sourceFile(), it.targetFile()))
                println()
            }
        }
    }
}

tasks.register("printFileHashes") {
    group = "scaffolding"
    doFirst {
        for (targetFile in targetFiles) {
            if (targetFile !is FileToUpdateFromIncludedSourceFile) {
                val actualHash = sha256(targetFile.targetFile())
                val intendedHash = targetFile.intendedSha256Hash
                if (actualHash != intendedHash) {
                    logger.lifecycle(
                        "${targetFile::class.simpleName} / ${
                            targetFile.targetFile().relativeTo(runDirectory.toPath()).pathString
                        } -> $actualHash"
                    )
                }
            }
        }
    }
}

tasks.register("update") {
    group = "scaffolding"
    doFirst {
        targetFiles.stream()/*.parallel()*/.forEach { targetFile ->
            if (targetFile.needToUpdate()) {
                logger.lifecycle("Updating file: ${targetFile.targetFile().pathString}")
                targetFile.targetFile().createParentDirectories()
                targetFile.update()
                if (targetFile.targetFile().pathString.endsWith(".sh") || targetFile.targetFile().fileName.equals("server.jar")) {
                    // Make executable
                    if (!isWindows) {
                        logger.lifecycle("Making executable: ${targetFile.targetFile().pathString}")
                        val permissions = Files.getPosixFilePermissions(targetFile.targetFile()).toMutableSet()
                        permissions.add(PosixFilePermission.OWNER_EXECUTE)
                        permissions.add(PosixFilePermission.OTHERS_EXECUTE)
                        Files.setPosixFilePermissions(targetFile.targetFile(), permissions)
                    }
                }
            } else {
                logger.lifecycle("Skipping (already up-to-date): ${targetFile.targetFile().pathString}")
            }
        }
        replaceLastUpdateGitRef()
    }
}

tasks.register("clean") {
    group = "build"
    doFirst {
        lastUpdateGitRefFile.delete()
    }
}

tasks.register<Exec>("updateAndRun") {
    group = "scaffolding"
    dependsOn("update")
    workingDir = project.layout.projectDirectory.dir("../run/minecraft-server").asFile
    if (isWindows) {
        commandLine("cmd.exe", "/c", "start_without_screen.sh")
    } else {
        commandLine("./start_without_screen.sh")

    }
    standardInput = System.`in`
}
