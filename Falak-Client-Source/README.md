# Falak Client (Minecraft 1.21.11, Fabric)

## 1. Get the .jar (free, in your browser)
1. Unzip this folder.
2. On github.com, sign in and create a new repository.
3. Click "uploading an existing file" and drag in everything INSIDE the folder. Commit.
4. Open the Actions tab and wait for "Build" to get a green tick (a few minutes).
   If there is no "Build" there, use Add file > Create new file, name it
   `.github/workflows/build.yml`, paste the contents of that file, and commit.
5. Open the finished run and download `FalakClient-jar` under Artifacts. Unzip it.
   You want `FalakClient-1.0.0.jar`.

If the build shows a red cross, copy the error lines and send them to Claude.

## 2. Install
1. Install Fabric Loader for 1.21.11 from fabricmc.net/use
2. Download Fabric API for 1.21.11 (Modrinth).
3. Put Fabric API and FalakClient-1.0.0.jar in your `.minecraft/mods` folder.
4. Launch the Fabric 1.21.11 profile.

## Use
- Right Shift opens and closes the menu.
- Spotify: open the Spotify desktop app. Buttons send your computer's media keys on
  Windows, so they control whichever player is active. Linux needs `playerctl`.
- FPS Booster lowers video settings and restores them when turned off.
  For a bigger boost, also add the Sodium mod.
- Falak Night pack is built in (Options > Resource Packs).
