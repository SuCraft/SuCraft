# SuCraft

This repository contains the full SuCraft source code.

All features are listed [here](docs/Features.md).

## Structure

There are several directories, with their own purpose:

- `scaffolding`\
  Scripts to set up, update and start the full server infrastructure from scratch,
  which includes all configuration files (such as for plugins).
- `bukkit-plugins`\
  The code for the Bukkit plugins used on the server.
- `minecraft-server-software`\
  The customized Minecraft server software.
- `docs`\
  Documentation about the project.
- `development`\
  Files that are not used on the server, but that were used in development,
  such as draft textures or scripts used to generate files for the server.

## Setting up

You can use Windows, Linux (including WSL) or macOS.\
WSL is recommended over Windows, because Windows has issues with long paths.
If you use WSL, follow the instructions for Linux below.

1. Install Java JDK 25\
   (*must be JDK*, and versions other than 25 may not work)
   * Windows: in Windows Terminal or PowerShell run\
     `winget install EclipseAdoptium.Temurin.25.JDK`
   * Linux (Debian):\
     `sudo apt install -y openjdk-25-jdk`
   * macOS:\
     `brew install openjdk@25`\
\
   To verify Java 25 is installed, run\
   `java -version`\
   It should show something a bit like this:
     ```
     openjdk 25 2025-09-16
     OpenJDK Runtime Environment (build 25+36-3489)
     OpenJDK 64-Bit Server VM (build 25+36-3489, mixed mode, sharing)
     ```
1. Install Git
   * Windows: [Download](https://gitforwindows.org/)\
     _Note_: you should also have Git Bash. The download link above includes it.
   * Linux (Debian):\
     `sudo apt install git`
   * macOS:\
     `brew install git`\
     \
   To verify Git is installed, run\
   `git -v`\
   It should show something a bit like this:
     ```
     git version 2.54.0
     ```
1. Install Maven
   * Windows: in Windows Terminal or PowerShell run:
     ```powershell
     Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
     ```
     then enter Y and press enter, and then run
     ```powershell
     irm get.scoop.sh | iex
     ```
     and then run
     ```powershell
     scoop install main/maven
     ```
   * Linux (Debian):\
     `sudo apt install maven`
   * macOS:\
     `brew install maven`\
\
   To verify Maven is installed, run\
   `mvn -v`\
   It should show something a bit like this:
     ```
     Apache Maven 3.10.0 (c43a36b8d67be7e0805a411bc0898af1a51f5472)
     Maven home: C:\Program Files\Apache\Maven\apache-maven-3.10.0
     Java version: 25.0.4.1, vendor: Oracle Corporation
     Default locale: en_US, platform encoding: UTF-8
     OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
     ```
1. Install **[IntelliJ IDEA](https://www.jetbrains.com/idea/download)**
1. Clone the source code:
   * In IntelliJ, click **File** > **New** > **Project from Version Control...**
   * In the **URL**, enter `https://github.com/SuCraft/Sucraft.git`
   * In the **Directory**, choose a folder to clone the code to\
     For example, on Linux or macOS, this can be `~/sucraft`\
     For Windows users only:
     * Windows runs into issues with long paths.\
       So, you must enable long paths, or prevent long paths.
       * To enable long paths:\
         Open PowerShell with administrator priviliges, and run:
         ```powershell
         New-ItemProperty -Path "HKLM:\SYSTEM\CurrentControlSet\Control\FileSystem" -Name "LongPathsEnabled" -Value 1 -PropertyType DWORD -Force
         ```
         You may need to restart Windows for the change to have effect.\
         Afterward, you can choose any directory you like to clone to,
         for example `C:/Users/Martijn/Documents/SuCraft`.\
         If you still run into problems (typically, a task will fail and you will see a `git commit` error somewhere),
         delete the cloned repository and then follow the alternative solution to prevent long paths below.
       * Alternatively, to prevent long paths:
         * Clone the repository into a very short path (like `C:/su`)
         * Create sylinks for the `repo` and `upstreams` directories (see the 2 steps below).\
           For both directories, example commands are provided.
           > *Background info*:
           >
           > You can create a symlink from `a` to `b`
           > by starting a `cmd` command prompt with admin permissions and executing
           > ```
           > mkdir <parent of a>
           > ```
           > ```
           > mkdir b
           > ```
           > ```
           > mklink /D a b
           > ```
           > where `a` and `b` should use backslashes (`\`) instead of forward slashes (`/`)).
           1. Create a symlink from `<repo root>/minecraft-server-software/./gradle/caches/repo`\
              to a very short path, like `C:/su-r`\
              \
              For example, if you cloned the repository to `C:/su`, you need to run\
              (in a `cmd` command prompt with admin permissions):
              ```
              mkdir C:\su\minecraft-server-software\.gradle\caches
              ```
              ```
              mkdir C:\su-r
              ```
              ```
              mklink /D C:\su\minecraft-server-software\.gradle\caches\repo C:\su-r
              ```
           1. Create a symlink from `<repo root>/minecraft-server-software/./gradle/caches/upstreams`\
              to a very short path, like `C:/su-u`\
              For example, if you cloned the repository to `C:/su`, you need to run:
              ```
              mkdir C:\su\minecraft-server-software\.gradle\caches\paperweight
              ```
              ```
              mkdir C:\su-u
              ```
              ```
              mklink /D C:\su\minecraft-server-software\.gradle\caches\paperweight\upstreams C:\su-u
              ```
   * Click **Clone**
   * When a popup appears, click **Trust Project**
1. Wait for the project to be imported.\
   Importing is indicated by a loading bar in the bottom-right of the screen.\
   If you get an error about a missing `JAVA_HOME` variable,
   you can usually safely ignore it.
1. The project should now be imported.\
   Java setting are normally automatically applied,
   but if you've worked with IntelliJ before, they might be wrong.\
   To make sure everything is correct, check the following:
   * Go to **File** (or **IntelliJ IDEA** on macOS) > **Settings** > **Build, Execution, Deployment** > **Build Tools**
   * In **Build Tools**, navigate to **Maven** > **Runner** and make sure that **JRE** is set to a Java 25 installation
   * In **Build Tools**, navigate to **Gradle** and make sure that **Gradle JVM** is set to a Java 25 installation
   * Go to **File** > **Project Structure...**
   * In **Project**, set the language level to exactly **25**
   * In **SDKs**, confirm that there is at least a Java 25 installation
     (there may also be other Java installations, which is okay)
1. In a terminal (for example, in IntelliJ, click the terminal icon in the bottom-left), run:\
   `cd bukkit-plugins/forked/CoreProtect`\
   and then run\
   `mvn install`
1. Open the Gradle window by clicking the Gradle icon on the right side of IntelliJ.\
   It is the icon of the small elephant.
1. Press the 🔄 button in the Gradle window (**Sync All Gradle Projects**)
   and wait for the process to complete
1. In the Gradle window, open **Suki** > **Tasks** > **patching**
   and double-click **applyAllPatches**\
   A terminal window will open in the bottom.\
   Wait until it completes (this may take 10+ minutes).
1. In the Gradle window, open **scaffolding** > **Tasks** > **scaffolding**
   and double-click **updateAndRun**\
   Wait for the server to start (this may take 10+ minutes).\
   On Windows, the server console will open in a new window.\
   On Linux and macOS, the server console will open in the bottom terminal window inside IntelliJ.\
   The server is ready when you see one of the last lines in the server console saying something like
   ```
   Done (59.437s)! For help, type "help"
   ```
1. You can now connect to the server with any Minecraft client!\
   The ip is: `localhost`\
   Joining with the [Spoutcraft](https://modrinth.com/mod/spout-client) client mod installed
   lets you use all custom blocks and items.
1. To stop the server, type `stop` into the terminal window
   (the same window that shows the server logs) and press &lt;Enter&gt; on your keyboard.
   When you see `Awaiting termination of I/O pool for up to 60s...`, wait a few seconds
   and press &lt;Enter&gt; on your keyboard again.\
   *Alternatively*, to terminate the server unsafely,
   click the red square button in the top-left of the terminal window.

[//]: # (## How to modify)

[//]: # (Coming soon.)

[//]: # (`scaffolding` creates the entire server structure inside the `run` folder.)

[//]: # (After making changes &#40;to a plugin or something else&#41;, you can re-run `:scaffolding:update`)

[//]: # (to update the `run` folder with your new changes.)

[//]: # ()
[//]: # (Then, to start everything, run the script located at `run/start_all.sh`.)

[//]: # ()
[//]: # (By default, this script assumes you have Linux with a GNOME terminal, macOS, or Windows with Git Bash installed.)


