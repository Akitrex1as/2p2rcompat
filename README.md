# 2P2Rcompat

The mod that holds the [2P2R](https://github.com/Akitrex1as/2p2r-pack) modpack together (Minecraft 1.12.2, Cleanroom). It fixes faults in other mods, speeds up slow spots and adds things of its own: missiles with defences, jetpack physics, ruins on distant planets, snow on stairs.

## Build

You need [JDK 25](https://adoptium.net) and [Python 3.9+](https://www.python.org). Neither Minecraft nor the other mods are needed to build.

```
git clone https://github.com/Akitrex1as/2p2rcompat
cd 2p2rcompat
python build.py
```

The result is `dist/2P2Rcompat-1.0.0.jar`. The first run downloads libraries (about 50 MB).

## Where things are

All the code is in `src/p2rcompat`. Start with `P2RCompat.java`, which shows what is switched on and when. `ClientSetup.java` does the same for the client.

| What | Where |
|---|---|
| Missiles, radar, laser defence, radiation | `missile/` (all balance numbers are in `Rules.java`) |
| Explosions: calculated ahead, shock wave, effects | `blast/` |
| Jetpack and Orientation Module | `Jetpack*.java`, `Orientation*.java` |
| Burning gas and oil, gas escaping into space, melting ice | `Combustion`, `GasEscape`, `IceMelt` |
| Snow on stairs and plants, frost on windows | `Snow*.java`, `PlantSnow`, `FrostPixels` |
| Ruins on planets | `ruins/` |
| Tablet map and Galacticraft screens | `Atlas*.java`, `SatelliteMap`, `ScreenMarkers` |
| JEI shows only what you have discovered | `stage/DiscoveryPlugin.java` |
| Glowing blocks | `emissive/` |
| Shaders on other planets | `shader/` |
| Tree felling | `TreeFeller` |
| Server: autosaves, lag measurements | `AutoSaveSpread`, `LagSampler`, `Profiling` |
| Cleanroom updates for players | `LauncherUpdate`, `LauncherNotice` |
| Changes to Minecraft and other mods | `mixin/` (loaded after mods), `mixin/early/` (before them) |
| Texts in Ukrainian and English | `resources/assets/2p2rcompat/lang/` |

Every mixin is listed in `resources/mixins.2p2rcompat.json` or `mixins.2p2rcompat.early.json`. If it isn't there, it doesn't work.

## Shaders

With [Demonica](https://github.com/ndellagrotte/Demonica) and Complementary Reimagined r5.10.1, the mod gives Galacticraft's and GalaxySpace's worlds their own sky, light, clouds and fog. The shader pack itself is neither shipped nor changed: an adapted copy is made on the player's computer. Without Demonica this code does nothing. More in the pack's wiki: [Shaders](https://github.com/Akitrex1as/2p2r-pack/wiki/Shaders).

## Minecraft method names

Write the usual (MCP) names: `world.getBlockState(pos)`, `player.posX`. The game only knows the internal ones (`func_180495_p`), so `build.py` replaces them in the compiled classes (`reobf.py`). Logs and crash reports show the internal names; [Linkie](https://linkie.shedaniel.dev/mappings?namespace=mcp&version=1.12.2) tells you what they mean.

## How to help

Read [CONTRIBUTING.md](CONTRIBUTING.md); the [wiki](https://github.com/Akitrex1as/2p2rcompat/wiki) has step-by-step examples. Recipes, settings and the mod list are in the [pack's repository](https://github.com/Akitrex1as/2p2r-pack). Found a bug but don't write code? Open an [issue](https://github.com/Akitrex1as/2p2rcompat/issues), that helps too.

The code is under the [MIT](LICENSE) licence. Other people's textures and one shader have their own licences, described in [CREDITS.md](CREDITS.md). Much of the code was written with the help of AI (Claude).
