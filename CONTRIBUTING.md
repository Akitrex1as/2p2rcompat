# How to make a change

1. Fork the repository and create a branch.
2. Change the code and build the mod: `python build.py`.
3. Check it in the game (see below).
4. Open a pull request: what was wrong, what changed, how to check it. GitHub builds the mod and shows any errors.

One change, one pull request: it is easier to review. Describe a large change or a new mechanic in an issue first, so that no work is wasted. The owner puts changes on the server and into the pack. English and Ukrainian are both welcome.

## Checking in the game

Copy the 2P2R instance in Prism Launcher and replace its `minecraft/mods/2P2Rcompat-1.0.0.jar` with the file from `dist/`. The game must be closed. Test in a single-player world, not on the server. The mod's messages in `logs/latest.log` start with `[2P2Rcompat]`.

If the old file is back after a launch, turn off the pre-launch command in the copy (edit the instance → Settings → Custom commands).

## Code rules

- A short comment in English above every class: what it does and why. In a mixin: what is wrong in the other mod.
- A comment gives the reason and does not retell the line.
- Give numbers names (`private static final int DELAY = 40;`).
- A method longer than a screen is better split.
- Anything that runs every tick or for every block must be cheap: no loops over all items, no strings. Heavy work is spread over several ticks, as in `blast/` and `AutoSaveSpread`.
- Client classes (`net.minecraft.client…`) must not be touched from common code: the server crashes on them.
- Write Minecraft's methods and fields by their usual names (`getBlockState`), in mixin strings too. Internal `func_…` names stay only where a name is looked up at run time through reflection.
- Always put `@Override` on a method that replaces one of Minecraft's: a mistake in the name or parameters then shows up during the build.
- Texts for the player go into the `lang` files, in Ukrainian and English.
- Don't copy code from other mods unless their licence allows it.

## The build says "cannot find symbol" or "method does not override"

The mod is compiled against empty class stubs in `stubs/`, not against the real Minecraft. They hold only what the mod already uses. If you call something new, it has to be added:

- **You have the 2P2R pack installed.** Add a line to `extra_needs.txt` (for example, `net/minecraft/world/World getBlockState`), create `local.properties` with the line `minecraft=path to the minecraft folder`, and run `python build.py --stubs`.
- **You don't have the pack.** Add a stub by hand in `stubs_extra/`, following the files next to it.

The message "… has no …, it has …" means that a stub in `stubs_extra/` has the wrong parameters: change them to the ones after "it has". For "no stub of the target …", add the class that the mixin changes to `extra_needs.txt`.

Don't edit `stubs/` by hand: `gen_stubs.py` creates those files. `python members.py net/minecraft/world/World` shows a class's fields and methods.
