# Changelog

Each version has one section. The publishing pipeline uploads the section of the version it
publishes as the release notes on Modrinth and CurseForge, so keep the heading as `## <version>`.

## 1.1.0

The multiloader release: Minecraft 1.20.1, 1.21.1 and 26.1 to 26.4, on Fabric, Forge and
NeoForge.

### New

- Minecraft 1.21.1 on Fabric, Forge and NeoForge.
- Minecraft 1.20.1 on Fabric and Forge.
- Minecraft 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4 on Fabric and NeoForge, and on Forge for
  26.1.1, 26.1.2, 26.3 and 26.4. There is no Forge build for 26.1 and 26.2: Balm has no Forge build
  for 26.2, and its Forge builds for 26.1 do not start.
- Built on [Balm](https://modrinth.com/mod/balm). GeckoLib is no longer needed: the crab and lobster
  models and walk animations are now plain vanilla models.
- Crab and lobster spawn eggs. On 26.x they have their own textures, like the vanilla eggs there.
- A Crustaceans creative tab. The items also show up in the matching vanilla tabs.
- A config file, `config/crustaceans-common.toml`:
  - pinch damage, pinching on Peaceful, and pinching other mobs;
  - crab and lobster spawning on or off, spawn weight and group sizes (spawn options are back:
    1.19.2 had removed them).
- The spawn biomes are biome tags now, `crustaceans:spawns_crabs` (beaches) and
  `crustaceans:spawns_lobsters` (oceans), so a data pack can change where they spawn.
- Pinches have their own damage type, `crustaceans:pinch`, credited to the crab, with death
  messages ("Steve was pinched to death by Crab").
- Wolves eat crab and lobster, like other meat.

### Fixes

- Crabs pinched players on Peaceful by default: the Peaceful setting was read the wrong way
  round.
- Crabs pinched every living thing they touched, turtles, villagers and pets included, and killed
  them. They now pinch only players by default, never players in Creative or Spectator, and never
  while they are dying. Pinching other mobs is a config option.
- Pinching ran on both the client and the server. It now runs on the server only.
- Pinches were generic damage, so nothing got the blame. They are now credited to the crab.
- Crabs and lobsters forgot part of their state on reload: health, custom name, leash, persistence,
  `NoAI` and other vanilla mob data were not saved. They are now.
- A crab or lobster with an unknown `Variant` number in its data crashed the game. It now falls back
  to the default colour.
- Claws in a brewing stand turned splash and lingering Awkward Potions into regular Potions of Water
  Breathing, and the recipe matched tipped arrows. Splash and lingering potions now stay splash
  and lingering. On 1.21.1 and 26.x the recipe is a vanilla brewing recipe, so recipe viewers can
  show it. From 26.3 it is a data file, `data/crustaceans/recipe/brewing/`.
- Raw and cooked crab and lobster gave no saturation. They now give: raw 3 hunger and a 0.1
  saturation modifier, cooked 6 hunger and 0.6.
- Smelting raw crab gave 0.1 experience; every other cooking recipe gave 0.35. All give 0.35 now.
- Crabs took wheat from your hand and did nothing with it. They no longer accept it.
- Baby crabs and lobsters were drawn at full size.
- The config was loaded by hand instead of through the loader's config system.
- The jar declared an outdated `pack_format`.
- Unused work-in-progress models and textures (piranha, starfish, a test crab texture) are no
  longer shipped in the jar. They are kept in `art/source-models/unused/` in the repository.

### Repository

- The repository now holds the code that is released: the 1.19.2 jar had been built from code that
  was never committed (the repository still had 1.18.2 code).
- Builds for each Minecraft version live in `1.20.1/`, `1.21.1/`, `26.1/` (26.1 to 26.1.2), `26.2/`,
  `26.3/` and `26.4/`. Assets shared by all of them are in `shared/resources/`, and those only 26.x
  uses (item model definitions, spawn egg textures) in `shared/resources-26/`.
- GitHub Actions builds every push, and publishes to Modrinth and CurseForge when a GitHub release
  is published. See [docs/PUBLISHING.md](https://github.com/ISenseHostility/Crustaceans/blob/master/docs/PUBLISHING.md).

## 1.0.1

The last release for Minecraft 1.19.2 (Forge, GeckoLib).
