# 2P2Rcompat

Мод, який тримає збірку [2P2R](https://github.com/Akitrex1as/2p2r-pack) докупи (Minecraft 1.12.2, Cleanroom). Він виправляє збої чужих модів, пришвидшує важкі місця й додає своє: ракети з обороною, фізику джетпака, руїни на далеких планетах, сніг на сходах.

*English: the compatibility and gameplay mod of the 2P2R modpack. Code comments are in English; issues and pull requests in English are welcome.*

## Зібрати

Потрібні [JDK 25](https://adoptium.net) і [Python 3.9+](https://www.python.org). Ні Minecraft, ні інші моди для збирання не потрібні.

```
git clone https://github.com/Akitrex1as/2p2rcompat
cd 2p2rcompat
python build.py
```

Готовий файл буде в `dist/2P2Rcompat-1.0.0.jar`. Під час першого запуску завантажаться бібліотеки (близько 50 МБ).

## Де що лежить

Увесь код – у `src/p2rcompat`. Починай з `P2RCompat.java`: там видно, що й коли вмикається. Клієнтську частину вмикає `ClientSetup.java`.

| Що | Де |
|---|---|
| Ракети, радар, лазерна оборона, радіація | `missile/` (усі числа балансу – у `Rules.java`) |
| Вибухи: розрахунок наперед, хвиля, ефекти | `blast/` |
| Джетпак і модуль орієнтації | `Jetpack*.java`, `Orientation*.java` |
| Горіння газу й нафти, вихід газу в космос, танення льоду | `Combustion`, `GasEscape`, `IceMelt` |
| Сніг на сходах, рослинах і у вікнах | `Snow*.java`, `PlantSnow`, `FrostPixels` |
| Руїни на планетах | `ruins/` |
| Планшет-карта та екрани Galacticraft | `Atlas*.java`, `SatelliteMap`, `ScreenMarkers` |
| JEI показує лише знайдене | `stage/DiscoveryPlugin.java` |
| Блоки, що світяться | `emissive/` |
| Рубання дерев | `TreeFeller` |
| Сервер: автозбереження, заміри лагів | `AutoSaveSpread`, `LagSampler`, `Profiling` |
| Оновлення Cleanroom у гравців | `LauncherUpdate`, `LauncherNotice` |
| Зміни в Minecraft і чужих модах | `mixin/` (завантажуються після модів), `mixin/early/` (до них) |
| Тексти українською та англійською | `resources/assets/2p2rcompat/lang/` |

Кожен міксин вписаний у `resources/mixins.2p2rcompat.json` або `mixins.2p2rcompat.early.json`. Якщо його там нема, він не працює.

## Імена методів Minecraft

У коді пиши звичні імена (MCP): `world.getBlockState(pos)`, `player.posX`. Гра знає лише службові (`func_180495_p`), тому `build.py` сам замінює їх у готових класах (`reobf.py`). У журналах і звітах про збій трапляються саме службові: що вони означають, підкаже [Linkie](https://linkie.shedaniel.dev/mappings?namespace=mcp&version=1.12.2).

## Як допомогти

Прочитай [CONTRIBUTING.md](CONTRIBUTING.md), а покрокові приклади є у [вікі](https://github.com/Akitrex1as/2p2rcompat/wiki). Рецепти, налаштування й список модів – у [репозиторії збірки](https://github.com/Akitrex1as/2p2r-pack). Знайшов помилку, але не пишеш код – створи [issue](https://github.com/Akitrex1as/2p2rcompat/issues), це теж допомога.

Ліцензія коду – [MIT](LICENSE). Чужі текстури й шейдер мають свої ліцензії, вони описані в [CREDITS.md](CREDITS.md). Значну частину коду написано за допомогою ШІ (Claude).
