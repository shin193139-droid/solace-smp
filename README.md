# Solace SMP — Minecraft Java Edition 26.3 (Fabric)

This repository builds an early playable foundation for Solace SMP. It is **not** the complete civilization simulation in the master design document.

## Target toolchain

- Minecraft Java Edition: **26.3**
- Java: **25**
- Fabric Loader: **0.20.1**
- Fabric API: **0.170.0+26.3**
- Fabric Loom: **1.17**
- Gradle: **9.6.0**

## Implemented in this milestone

- Server-side persistent player death records in the world's `solace.properties`.
- A player with a recorded death is disconnected when attempting to rejoin.
- Automatic `Nether Wanderer` and `End Wanderer` titles.
- `/journey` command displays the player's recorded titles.
- GitHub Actions builds and uploads the mod JAR.

## Not implemented yet

Kingdom/world generation, castles and cities, NPC societies and AI, government and laws, economy, diplomacy, wars, custom Journey Book GUI, maps, skins, and the full title/achievement system remain future milestones.

## Build on GitHub

1. Create a repository named `solace-smp`.
2. Upload **the contents of this folder** to the repository root. Include the hidden `.github` folder.
3. Open the repository's **Actions** tab.
4. Select **Build Solace SMP (Minecraft 26.3)** and choose **Run workflow**, or push a commit.
5. Wait for the workflow to finish. Download the `solace-smp-26.3-fabric` artifact from the successful run.

The workflow checks that the JAR contains Fabric metadata and the compiled mod entrypoint. A successful compile is not a substitute for an in-game test.

## Install

- Use a Minecraft 26.3 Fabric profile.
- Install Fabric API **0.170.0+26.3** in the same instance.
- Put the downloaded Solace JAR in that instance's `mods` folder.
- Launch the Fabric profile and enter a world.
- Run `/journey` in chat to view titles.

**Important:** Back up worlds before testing. The persistent death-record feature is a permadeath-style rule; use a disposable test world first. To clear a recorded death, stop the world/server and remove that player's `<uuid>.dead=true` property from `solace.properties`.

## Testing status

The project is configured for the Minecraft 26.3 / Java 25 toolchain, but this environment does not have Java 25 or Gradle installed, so the JAR has **not** been compiled or launched here. GitHub Actions is set up to perform the actual build. Do not treat the mod as verified until that workflow succeeds and it is tested in Minecraft.
