# Changelog

Each version has one section. The publishing pipeline uploads the section of the version it
publishes as the release notes on Modrinth and CurseForge, so keep the heading as `## <version>`.

## 1.1.2

The 26.4 jars, rebuilt against Minecraft 26.4.1 (Forge 68.0.1, NeoForge 26.4.1.4-beta, Fabric API
0.170.0). They still run on 26.4, and are listed for 26.4 and 26.4.1. The mod itself is unchanged
from 1.1.1. The other Minecraft versions stay on 1.1.1 (26.2 and 26.3 on 1.1.0).

Tested on 26.4.1 servers with Fabric Loader 0.20.1, NeoForge 26.4.1.4-beta and Forge 68.0.1, and on
26.4 servers with NeoForge 26.4.0.19-beta and Forge 67.0.2, the oldest builds these jars accept.

Updating from 1.1.0? You also get the 1.1.1 fixes: dispensers release crabs and lobsters, baby and
pet crabs no longer pinch, and claws stack to 64. On Fabric, the first start logs an error about the
new config option `pinching.petCrabsPinch`. Balm adds it with its default and keeps your other
settings, so nothing needs to be done.

## 1.1.1

Fixes for Minecraft 1.20.1, 1.21.1, 26.1 and 26.4. The 26.2 and 26.3 builds stay on 1.1.0. The 26.4
jars are also listed for 26.4.1, where they were tested on all three loaders.

On Fabric, the first start after updating logs an error that the config file has a missing
property (the new `pinching.petCrabsPinch`). Balm adds it with its default, keeps your other
settings and saves a backup of the old file as `crustaceans-common.toml.bak1`. Nothing needs to
be done.

### Fixes

- Dispensers threw crab and lobster buckets out as items. They now release the crab or lobster with
  its water and keep the empty bucket, like fish buckets.
- Baby crabs pinched. They no longer do.
- Crabs that have a name, are on a lead or were released from a bucket pinched whoever walked into
  them, owner included. They no longer do. The new config option `pinching.petCrabsPinch` turns this
  back on.
- Claws stacked to 16. They stack to 64 now, like other brewing ingredients.
- Every crab looked for entities to pinch every tick, even with pinching off or on Peaceful. Crabs
  now check the settings first, and look only for players unless `pinching.pinchOtherMobs` is on.
- The 26.1 and 26.4 jars declared the pack format of 1.21.1 (34) in `pack.mcmeta`. They now declare
  the formats of their own Minecraft version.
- The README and the mod pages named the wrong config file for NeoForge on 26.3 and 26.4. There it is
  `config/crustaceans-local.toml`.
- The README and the mod pages now say to change the config while the game is closed on Forge for
  1.20.1. Forge there can read the file while an editor is still saving it, and then writes the
  defaults over it.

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
- A config file, `config/crustaceans-common.toml` (`config/crustaceans-local.toml` on NeoForge for
  26.3 and 26.4):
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
