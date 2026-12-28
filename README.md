<img align="right" src="src/main/resources/assets/totem_cpm_compat/icon.png" width="64" alt="CPM for My Totem Dolls mod icon">

# CPM for My Totem Dolls

Turn your Custom Player Models character into a tiny Totem of Undying. This add-on connects Custom Player Models with My Totem Doll so you can use a player's custom model as a standing or seated totem. The doll keeps its custom look in your hands, in your inventory, on the ground, and in item frames. It also fixes a compatibility issue that made My Totem Doll totems invisible in players’ hands in third person when CPM was installed.

![Both CPM totem poses in first person, with animations in hands, in frames, and on the ground](docs/demo.gif)

## New in 1.1.3

Both standing and seated CPM totems now use the named player's ordinary Minecraft skin when no CPM model is available. The pose, size, display transforms and classic/slim arm width are preserved. Steve or Alex is shown only while the skin is unavailable.

## New in 1.1.2

- Aligned first- and third-person totem placement, wall-frame scale, and floor-frame rotation and contact on Minecraft 1.20.1 (Fabric and Forge) and 1.21.1 (Fabric and NeoForge) with the Fabric 26.1.2 reference.
- Minecraft 1.21.11 and 26.x builds were checked against the same reference and do not need a replacement.

## New in 1.1.1

- Fixed third-person grip alignment for both totem poses on Minecraft 1.20.1 (Fabric and Forge) and 1.21.1 (Fabric and NeoForge). First-person and item-frame placement are unchanged.

## New in 1.1.0

Seated totems now use `| cpm2` and can use Steve or Alex without a CPM model. Third-person visibility can now be turned off in the add-on’s settings. See the [changelog](CHANGELOG.md).

## How to make a CPM totem

Rename a Totem of Undying in an anvil. Replace `PlayerName` with the name of the player whose CPM model you want to use.

| Name | Pose |
| --- | --- |
| `PlayerName \| cpm` | Standing |
| `PlayerName \| cpm2` | Seated |

Already renamed totems with the old seated tag still work. If the player has no CPM model, both tags use the player's regular Minecraft skin, with their matching classic or slim model. If the skin is unavailable, the totem uses Steve or Alex; CPM models take precedence once they become available. Capes are hidden on CPM totems.

![Renaming a totem in an anvil](docs/anvil.png)

## Make your own poses and animations

In the CPM editor, open **Animations**, click **+**, and choose **Standing Totem** or **Seated Totem**. Use one frame for a still pose or several frames for a looping animation, then export your model as usual. Each preset applies only to its matching totem and doesn't change how your character moves.

If your model has no custom preset for that totem, it uses the default standing or seated pose.

<p>
  <img src="docs/standing-pose.png" width="48%" alt="A custom pose on the standing totem">
  <img src="docs/standing-editor.png" width="48%" alt="Editing the standing totem pose in CPM">
</p>

## Settings

Open the add-on's settings from **Mod Menu** on Fabric, or select the add-on in **Mods → Config** on Forge or NeoForge. Two options are available:

- **Animate CPM totems**: turn this off to freeze custom poses on their first frame.
- **Show Totems in Third Person**: on by default. Turn it off to hide My Totem Doll totems in players' hands in third person without hiding them in first person or other displays.

## Installation

This is a **client-side add-on**. Choose the JAR for your Minecraft version and loader. Put it in your client's `mods` folder along with the matching builds of Customizable Player Models and My Totem Doll. Do not mix dependency JARs from different loaders. No server installation is needed.

### Fabric

Install [Fabric Loader](https://fabricmc.net/use/installer/) and [Fabric API](https://modrinth.com/mod/fabric-api) for your Minecraft version. Mod Menu is optional and gives you access to both display settings.

| Minecraft | Customizable Player Models (Fabric) | My Totem Doll (Fabric) |
| --- | --- | --- |
| 1.20.1 | [0.6.28a for 1.20–1.20.1](https://modrinth.com/mod/custom-player-models/version/NtsrhQer) | [2.6.0+1.20.1+fabric](https://modrinth.com/mod/my_totem_doll/version/Go5Qi7Oy) |
| 1.21.1 | [0.6.28a for 1.21–1.21.1](https://modrinth.com/mod/custom-player-models/version/GYTnib08) | [2.6.0+1.21.1+fabric](https://modrinth.com/mod/my_totem_doll/version/TvRGMtQ2) |
| 1.21.11 | [0.6.28a for 1.21.11](https://modrinth.com/mod/custom-player-models/version/XDLYtg3Y) | [2.3.3+1.21.11](https://modrinth.com/mod/my_totem_doll/version/VX3p0HFg) |
| 26.1.2 | [0.6.28a for 26.1](https://modrinth.com/mod/custom-player-models/version/hcNBLX12) | [2.6.0+26.1+fabric](https://modrinth.com/mod/my_totem_doll/version/pkh96Lin) |
| 26.2 | [0.6.28a for 26.2](https://modrinth.com/mod/custom-player-models/version/hZYpHt23) | [2.6.0+26.2+fabric](https://modrinth.com/mod/my_totem_doll/version/nufSSvwt) |
| 26.3 | [0.6.28a for 26.3](https://modrinth.com/mod/custom-player-models/version/FpVAliIY) | [2.7.1+26.3+fabric](https://modrinth.com/mod/my_totem_doll/version/i13EztLH) |

### Forge and NeoForge

Fabric API and Mod Menu are not needed for these builds. The versions below are the combinations used for testing.

| Minecraft | Loader | Customizable Player Models | My Totem Doll |
| --- | --- | --- | --- |
| 1.20.1 | Forge 47.4.28 | [0.6.28a](https://modrinth.com/mod/custom-player-models/version/2TmXwX5W) | [2.6.0](https://modrinth.com/mod/my_totem_doll/version/EldynNUm) |
| 1.21.1 | NeoForge 21.1.268 | [0.6.28a](https://modrinth.com/mod/custom-player-models/version/MgXxTnW7) | [2.6.0](https://modrinth.com/mod/my_totem_doll/version/7OBALdOg) |
| 26.1.2 | NeoForge 26.1.2.130 | [0.6.28a](https://modrinth.com/mod/custom-player-models/version/58bhJ7uw) | [2.6.0](https://modrinth.com/mod/my_totem_doll/version/p0q025Cu) |
| 26.2 | NeoForge 26.2.0.95 | [0.6.28a](https://modrinth.com/mod/custom-player-models/version/22aKPaX8) | [2.6.0](https://modrinth.com/mod/my_totem_doll/version/9l62H4R9) |
| 26.3 | NeoForge 26.3.0.119 | [0.6.28a](https://modrinth.com/mod/custom-player-models/version/HGI6FzDH) | [2.7.1](https://modrinth.com/mod/my_totem_doll/version/4uzkbJW0) |

**Forge 1.20.1:** Forge 47.4.28 can log an `ItemStack` coremod error at startup with My Totem Doll 2.6.0. We reproduced it with CPM and My Totem Doll alone, without this add-on. The tested totem features still worked.

## Gallery

![Standing and seated totems held by their player, dropped on the ground, and displayed in item frames](docs/totems-in-game.png)

<p>
  <img src="docs/totems-model-3.png" width="48%" alt="Both totems in use with a third CPM model">
  <img src="docs/pig-totems.png" width="48%" alt="A pig model next to its standing and seated totems">
</p>

## In-game verification

Version 1.1.3 was verified in local Minecraft worlds on every supported version and loader. The integration harness exercises actual named totems in first and third person, public classic and slim skins, missing profiles, the legacy seated name, the CPM model path, and animation selection and freezing. See the [test plan and results](qa/skin-fallback/README.md).

## Building from source

The root project targets Fabric on Minecraft 26.1.2. The other Fabric builds are separate Gradle projects: [1.20.1](ports/1.20.1), [1.21.1](ports/1.21.1), [1.21.11](ports/1.21.11), [26.2](ports/26.2), and [26.3](ports/26.3). Run `./gradlew build` (or `gradlew.bat build` on Windows) from the matching directory. The older ports target Java 17 (1.20.1) or Java 21 (1.21.1 and 1.21.11); the 26.x projects target Java 25. For the Fabric 1.20.1 Gradle build, use JDK 21 to run Gradle and install a JDK 17 toolchain for the Java 17 game target.

The non-Fabric builds also have separate projects: [Forge 1.20.1](ports/forge-1.20.1), NeoForge [1.21.1](ports/neoforge-1.21.1), [26.1.2](ports/neoforge-26.1.2), [26.2](ports/neoforge-26.2), and [26.3](ports/neoforge-26.3). See their project files for the exact toolchain and dependencies.

[MIT License](LICENSE)
