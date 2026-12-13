# CPM for My Totem Dolls

Turn your Custom Player Models character into a tiny Totem of Undying. This add-on connects Custom Player Models with My Totem Doll so you can use a player's custom model as a standing or seated totem. The doll keeps its custom look in your hands, in your inventory, on the ground, and in item frames.

![Both CPM totem poses in first person, with animations in hands, in frames, and on the ground](docs/demo.gif)

## How to make a CPM totem

Rename a Totem of Undying in an anvil. Replace `PlayerName` with the name of the player whose CPM model you want to use.

| Name | Pose |
| --- | --- |
| `PlayerName \| cpm` | Standing |
| `PlayerName \| cpm \| k` | Seated |

If the CPM model isn't available, the totem uses the regular My Totem Doll appearance. Capes are hidden on CPM totems.

![Renaming a totem in an anvil](docs/anvil.png)

## Make your own poses and animations

In the CPM editor, open **Animations**, click **+**, and choose **Standing Totem** or **Seated Totem**. Use one frame for a still pose or several frames for a looping animation, then export your model as usual. Each preset applies only to its matching totem and doesn't change how your character moves.

If your model has no custom preset for that totem, it uses the default standing or seated pose.

<p>
  <img src="docs/standing-pose.png" width="48%" alt="A custom pose on the standing totem">
  <img src="docs/standing-editor.png" width="48%" alt="Editing the standing totem pose in CPM">
</p>

## Settings

Open the add-on's settings in **Mod Menu** to turn off **Animate CPM totems**. Custom poses still work, but stay on their first frame.

![Animate CPM totems option in Mod Menu](docs/mod-menu.png)

## Installation

Version 1.0 is a **client-side Fabric add-on for Minecraft Java 26.1.2**. Install [Fabric Loader](https://fabricmc.net/use/installer/), [Fabric API](https://modrinth.com/mod/fabric-api), [Custom Player Models 0.6.28a](https://modrinth.com/mod/custom-player-models/version/hcNBLX12), and [My Totem Doll 2.6.0](https://modrinth.com/mod/my_totem_doll/version/pkh96Lin), then add this mod to your `mods` folder. Mod Menu is optional. No server installation is needed.

## Gallery

![Standing and seated totems held by their player, dropped on the ground, and displayed in item frames](docs/totems-in-game.png)

<p>
  <img src="docs/totems-model-2.png" width="48%" alt="Both totems in use with another CPM model">
  <img src="docs/totems-model-3.png" width="48%" alt="Both totems in use with a third CPM model">
  <img src="docs/pig-totems.png" width="48%" alt="A pig model next to its standing and seated totems">
</p>

[MIT License](LICENSE)
