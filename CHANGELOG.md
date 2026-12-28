# Changelog

## 1.1.3

- Both standing and seated totems use the ordinary Minecraft skin of the named player when a CPM model is unavailable.
- Preserve classic/slim arms and existing pose, size and placement.
- Use Steve or Alex only when the player's skin is unavailable.
- Resolve ordinary skins for players outside the world on Minecraft 1.20.1.
- Keep separate floor-frame alignment for standing and seated vanilla fallback models.
- Refreshed the Minecraft 1.20.1 build tooling without changing its Java 17 runtime target.
- Verified all 11 supported Minecraft/loader combinations in local worlds (12 integration cases each).

## 1.1.2

- Align first- and third-person totem orientation, scale, and hand placement with Fabric 26.1.2 on Minecraft 1.20.1 (Fabric and Forge) and 1.21.1 (Fabric and NeoForge).
- Match the reference wall-frame scale and keep floor-frame totems upright and resting on the frame as it rotates.
- Minecraft 1.21.11, 26.1.2, 26.2, and 26.3 keep their existing builds.

## 1.1.1

- Minecraft 1.20.1 (Fabric and Forge) and 1.21.1 (Fabric and NeoForge): align standing and seated totems with the player’s hands in third person. First-person and item-frame placement are unchanged.

## 1.1.0

- Third-person totems are visible by default. **Show Totems in Third Person** in Mod Menu can hide them in players' hands without affecting first-person, inventory, dropped items, or frames.
- The seated totem tag is now `PlayerName | cpm2`. The old `PlayerName | cpm | k` remains recognized so existing items keep working.
- A seated totem for a player without a loaded CPM model uses Steve or Alex, with the same seated pose and display transforms. The standing `| cpm` tag keeps its previous fallback.
- Updated Fabric builds for Minecraft 1.20.1, 1.21.1, 1.21.11, 26.1.2, 26.2, and 26.3.
- Added a Forge build for 1.20.1 and NeoForge builds for 1.21.1, 26.1.2, 26.2, and 26.3. Their settings open through **Mods → Config**.

## 1.0

- Initial release: standing and seated CPM totems and editor presets, an animation toggle, and a fix for invisible third-person totems when CPM is installed.
