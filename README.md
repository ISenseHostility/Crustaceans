<p align="center">
  <img src="docs/images/banner.gif" alt="Crustaceans: crabs on the beach, lobsters on the sea floor" width="100%">
</p>

<p align="center">
  <img src="docs/images/badge-minecraft.png" alt="Minecraft 1.20.1, 1.21.1 and 26.1 to 26.4" width="376" height="26">
  <img src="docs/images/badge-loaders.png" alt="Loaders: Fabric, Forge, NeoForge" width="388" height="26">
  <img src="docs/images/badge-license.png" alt="License: MIT" width="148" height="26">
</p>

<p align="center">
  <a href="https://www.curseforge.com/projects/616110"><img src="docs/images/card-curseforge.png" alt="Download on CurseForge" width="336"></a>
  <br>
  <a href="https://www.curseforge.com/minecraft/mc-mods/balm"><img src="docs/images/card-balm.png" alt="Requires Balm" width="336"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/fabric-api"><img src="docs/images/card-fabric-api.png" alt="Requires on Fabric: Fabric API" width="336"></a>
</p>

<img src="docs/images/header-about.gif" alt="About" width="100%">

**Crustaceans** brings two critters to Minecraft's coasts. Crabs scuttle across the beaches and
lobsters crawl along the ocean floor. Scoop them up in a bucket, cook them into a hearty meal, or
brew their claws into Potions of Water Breathing. Just watch your step around the crabs.

Version 1.7.0 has baby lobsters drop a claw when they grow up, and animals flee from a pinch, on
**Minecraft 1.20.1, 1.21.1 and 26.1 to 26.4** with **Fabric, Forge and NeoForge**.
See the [changelog](CHANGELOG.md).

<img src="docs/images/header-features.gif" alt="Features" width="100%">

- **Crabs** on every beach, in red, orange and yellow.
- **Lobsters** on the ocean floor, in red and brown, and once in a while a blue one.
- **Buckets.** Catch either one with a water bucket and let it go wherever you like. It keeps its
  colour: you can see it on the bucket, and the tooltip names it. A baby stays a baby, for good if it
  got a golden dandelion (26.1 and later).
- **Breeding.** Feed two crabs or two lobsters seagrass and they have a baby, with the colour of one
  of them. The baby drops a claw when it grows up.
- **Crab pots.** Bait one with fish or rotten flesh, put it under water and come back later: it
  catches lobsters in the ocean and crabs anywhere else. Hoppers, also those in minecarts, can do the work
  for you.
- **Dancing.** Crabs dance to a jukebox, and don't pinch while they do.
- **Food.** Raw and cooked crab and lobster. Cook them in a furnace, smoker or on a campfire, then
  make crab cakes or a lobster stew.
- **Brewing.** A claw turns an Awkward Potion into a Potion of Water Breathing.
- **Pinching.** Crabs pinch players who walk into them, unless they sneak past, and lobsters pinch
  back when you hit them. Turn it down, or off, in the config.
- **Sounds** of their own, with subtitles: hurt, death, footsteps, the clack of claws and the snap
  of a pinch. The claws move along.
- **Advancements.** Seven in the Husbandry tab: get pinched, catch a crab, a lobster and a blue
  lobster in a bucket, take a catch out of a crab pot, breed lobsters and watch a crab dance.
- **Spawn eggs** and a creative tab of their own.
- **Data pack friendly.** Spawn biomes, the food crabs and lobsters follow and the ground crabs
  spawn on and prefer are tags; drops, recipes and the pinch damage type are plain data files.

<img src="docs/images/header-creatures.gif" alt="Creatures" width="100%">

| | Crab | Lobster |
|---|---|---|
| **Lives** | Beaches, on sand, near sea level | Oceans, 5 to 29 blocks below sea level |
| **Colours** | Red, orange, yellow | Red, brown, and blue for about 1 in 50 |
| **Health** | 2 hearts | 2 hearts |
| **Behaviour** | Wanders the shore and keeps to the sand, follows players holding seagrass and breeds on it, runs when hurt, dances to a jukebox. Pinches players who touch it, unless they sneak or the crab is dancing. | Crawls along the sea floor and stays in the water, follows players holding seagrass and breeds on it, flees when hurt and pinches back whoever hit it from close by. Never runs out of air. |
| **Drops** | 1 crab (cooked if it dies on fire), 5% chance of a claw | 1 lobster (cooked if it dies on fire), 5% chance of a claw |

Looting raises the claw chance by 1% per level.

<img src="docs/images/header-items.gif" alt="Items and food" width="100%">

| | Item | Where from | What for |
|:---:|---|---|---|
| <img src="docs/images/items/crab.png" width="32" alt=""> | **Crab** | Dropped by crabs | Food: 3 hunger. Cook it for more. |
| <img src="docs/images/items/cooked_crab.png" width="32" alt=""> | **Cooked Crab** | Cook a crab | Food: 6 hunger, good saturation |
| <img src="docs/images/items/lobster.png" width="32" alt=""> | **Lobster** | Dropped by lobsters | Food: 3 hunger. Cook it for more. |
| <img src="docs/images/items/cooked_lobster.png" width="32" alt=""> | **Cooked Lobster** | Cook a lobster | Food: 6 hunger, good saturation |
| <img src="docs/images/items/crab_cakes.png" width="32" alt=""> | **Crab Cakes** | Craft a cooked crab, bread and an egg | Food: 9 hunger, good saturation |
| <img src="docs/images/items/lobster_stew.png" width="32" alt=""> | **Lobster Stew** | Craft a cooked lobster, a carrot, a baked potato and a bowl | Food: 10 hunger, good saturation. Leaves the bowl. |
| <img src="docs/images/items/claw.png" width="32" alt=""> | **Claw** | From baby crabs and lobsters that grow up. Rare drop from crabs and lobsters, and rare catch in a crab pot. | Brewing |
| <img src="docs/images/items/crab_pot.png" width="32" alt=""> | **Crab Pot** | Craft sticks, string and an iron ingot | Catches crabs and lobsters |
| <img src="docs/images/items/crab_bucket.png" width="32" alt=""> | **Crab Bucket** | Use a water bucket on a crab | Release the crab somewhere else |
| <img src="docs/images/items/lobster_bucket.png" width="32" alt=""> | **Lobster Bucket** | Use a water bucket on a lobster | Release the lobster somewhere else |

A crab pot is made of four sticks in the corners, four string between them and an iron ingot in the
middle. Right-click it with cod, salmon, tropical fish or rotten flesh to bait it, or with the raw fish of
another mod (1.6.4 and later). Once it is baited
and under water it catches something in about 5 minutes: a lobster in the ocean, a crab anywhere
else. Right-click it again for one or two raw crabs or lobsters, and a claw one time in ten. Each
catch uses up the bait.

Hoppers work crab pots too: a hopper that points into a pot, from above or from the side, puts in one
bait at a time, and a hopper underneath gets the whole catch. While that hopper is full or locked by
redstone, the pot keeps the catch. A comparator reads 0 from an empty pot, 1 from a baited one and 15
from one with a catch. (1.6.0 and later.) A minecart with hopper that stands or passes right under a pot gets
the catch as well (1.6.4 and later).

Both dishes are shapeless recipes, in any slots of the crafting grid.

Pufferfish leave crabs and lobsters alone, as they do turtles and fish (1.6.1 and later, not on
1.20.1).

Crabs and lobsters don't break the turtle eggs they walk on, and magma blocks under water don't hurt
them (1.6.2 and later).

Boats don't pick up lobsters (on 26.1 and later since 1.6.3). A trident with Impaling hits crabs and
lobsters harder, as it does fish and turtles (1.6.3 and later, not on 1.20.1).

Wolves eat crab and lobster, raw or cooked, like other meat, and dolphins take them like other fish.
Cats and ocelots like them raw (not on 1.20.1, where their food can't be changed by data). Spawn eggs
for both creatures are in the creative menu.

<img src="docs/images/header-brewing.gif" alt="Brewing" width="100%">

**Awkward Potion + Claw → Potion of Water Breathing (3:00)**

Splash and lingering Awkward Potions give splash and lingering Water Breathing. Add redstone for
the 8:00 version, as usual.

<img src="docs/images/header-configuration.gif" alt="Configuration" width="100%">

The config file is `config/crustaceans-common.toml`, or `config/crustaceans-local.toml` on NeoForge for
26.3 and 26.4. It is created the first time the game starts. On Forge for 1.20.1, change it while the
game is closed: if it is saved while the game runs, Forge can read it half-written and put the
defaults back.

| Option | Default | What it does |
|---|---|---|
| `pinching.damage` | `2.0` | Damage of one pinch, in half-hearts. `0` turns pinching off. |
| `pinching.pinchInPeaceful` | `false` | Crabs and lobsters also pinch on Peaceful. |
| `pinching.pinchOtherMobs` | `false` | Crabs and lobsters also pinch other mobs (turtles, villagers, pets...), not only players. Animals flee from a pinch (on 1.21.1 and later since 1.7.0). |
| `pinching.petCrabsPinch` | `false` | Crabs that were bred, have a name, are on a lead or were released from a bucket also pinch. Baby crabs never pinch. (1.1.1 and later; 1.2.0 and later on 26.2 and 26.3. Bred crabs count since 1.4.0.) |
| `pinching.sneakingAvoidsPinches` | `true` | Sneaking players don't get pinched by crabs. (1.3.0 and later.) |
| `pinching.lobstersPinchBack` | `true` | Lobsters pinch whoever hits them from 2 blocks away or closer, with the damage and the rules above. (1.3.0 and later.) |
| `spawning.crabs` | `true` | Crabs spawn naturally. |
| `spawning.crabWeight` | `12` | How common crabs are. On beaches they share spawns with turtles (weight 5). |
| `spawning.crabMinGroupSize`, `crabMaxGroupSize` | `2`, `4` | Crab group size. |
| `spawning.lobsters` | `true` | Lobsters spawn naturally. |
| `spawning.lobsterWeight` | `12` | How common lobsters are. |
| `spawning.lobsterMinGroupSize`, `lobsterMaxGroupSize` | `3`, `6` | Lobster group size. |
| `spawning.blueLobsterChance` | `2.0` | How many lobsters in 100 are blue. The others are red or brown. (1.4.0 and later.) |
| `growing.growingCrabsDropClaws` | `true` | A baby crab drops a claw when it grows up. (1.5.0 and later.) |
| `growing.growingLobstersDropClaws` | `true` | A baby lobster drops a claw when it grows up. (1.7.0 and later.) |
| `crabPot.minutesPerCatch` | `5.0` | How many minutes a baited crab pot under water takes to catch something, on average. Each catch takes between half and one and a half times this long. (1.5.0 and later.) |

Pinch damage and the blue lobster chance go from 0 to 100, spawn weights from 0 to 1000, group sizes
from 1 to 16 and the minutes per catch from 0.05 to 1440 (a day). A value outside its range counts
as the nearest end of it.

Spawn changes apply after a world restart, except the blue lobster chance, which counts for lobsters
that spawn from then on. To change *where* they spawn, override the biome tags
`crustaceans:spawns_crabs` (default: beaches, snowy beaches included, and the beaches other mods add to
`c:is_beach`) and `crustaceans:spawns_lobsters` (default: `#minecraft:is_ocean`, and since
1.6.1 the oceans other mods add to `c:is_ocean`) in a data pack. Crab pots catch lobsters in that second one too. More tags a data pack can change (1.2.0 and later):

| Tag | Default | What it does |
|---|---|---|
| `crustaceans:crab_food` (items) | seagrass | Items crabs follow and breed on. |
| `crustaceans:lobster_food` (items) | seagrass | Items lobsters follow and, since 1.5.0, breed on. |
| `crustaceans:crab_pot_bait` (items) | cod, salmon, tropical fish, rotten flesh | Bait for crab pots. (1.5.0 and later.) |
| `crustaceans:crab_pot_bait_fish` (items) | `c:foods/raw_fish`; on 1.20.1 also `c:foods/raw_fishes` and `forge:raw_fishes` | The raw fish of other mods, which is bait as well as long as cod is in the tag above. (1.6.4 and later.) |
| `crustaceans:not_crab_pot_bait` (items) | raw crab, raw lobster, pufferfish | What in the previous tag is no bait after all. (1.6.4 and later.) |
| `crustaceans:crab_preferred_ground` (blocks) | `#minecraft:sand` | Ground crabs wander towards, which keeps them on the beach. |
| `crustaceans:crabs_spawnable_on` (blocks) | `#crustaceans:crab_preferred_ground` | Ground crabs spawn on, in the biomes above. Before 1.4.0 this was always sand. |

Raw crab and lobster are also in `c:foods/raw_fish`, the cooked ones in `c:foods/cooked_fish`, and the
buckets in `c:buckets/entity_water`, for other mods that use these tags (on Fabric for 1.20.1:
`c:foods` and `c:entity_water_buckets`). Since 1.6.4 the raw ones are also in `c:foods/safe_raw_fish` (not
on 1.20.1), and on 1.20.1 all four are in `forge:raw_fishes` and `forge:cooked_fishes`, and in `raw_fish`, `raw_fishes`,
`cooked_fish` and `cooked_fishes` in `c:foods`, which Farmer's Delight and other mods cook with.

The sounds are listed in `assets/crustaceans/sounds.json`, which a resource pack can replace.

<img src="docs/images/header-installation.gif" alt="Installation" width="100%">

1. Install the mod loader: [Fabric](https://fabricmc.net/use/), [NeoForge](https://neoforged.net/) or
   [Forge](https://files.minecraftforge.net/).
2. Download Crustaceans for your Minecraft version and loader from
   [CurseForge](https://www.curseforge.com/projects/616110).
3. Download what it needs, for the same Minecraft version and loader (see the table below).
4. Put the jars in your `mods` folder. On a server, the server and every player need the mod.

| Minecraft | Loader | Needs |
|---|---|---|
| 26.4, 26.4.1 | Fabric | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 26.4.0.3 or newer, [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 26.4, 26.4.1 | NeoForge | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 26.4.0.3 or newer |
| 26.4, 26.4.1 | Forge | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 26.4.0.3 or newer |
| 26.3 | Fabric | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 26.3.0.4 or newer, [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 26.3 | NeoForge | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 26.3.0.4 or newer |
| 26.3 | Forge | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 26.3.0.4 or newer |
| 26.2 | Fabric | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 26.2.0.10 or newer, [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 26.2 | NeoForge | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 26.2.0.10 or newer |
| 26.1, 26.1.1, 26.1.2 | Fabric | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 26.1.0.6 or newer, [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 26.1, 26.1.1, 26.1.2 | NeoForge | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 26.1.0.6 or newer |
| 26.1.1, 26.1.2 | Forge | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 26.1.1.2 or newer |
| 1.21.1 | Fabric | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 21.0.68 or newer, [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 1.21.1 | NeoForge | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 21.0.68 or newer |
| 1.21.1 | Forge | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 21.0.68 or newer |
| 1.20.1 | Fabric | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 7.3.44 or newer, [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 1.20.1 | Forge | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) 7.3.44 or newer |

There is no Forge build for 26.1 and 26.2: Balm has no Forge build for 26.2, and its Forge
builds for 26.1 do not start. Use NeoForge or Fabric there.

<p>
  <img src="docs/images/pill-runs-on-fabric.png" alt="Runs on Fabric" width="178" height="34">
  <img src="docs/images/pill-runs-on-forge.png" alt="Runs on Forge" width="172" height="34">
  <img src="docs/images/pill-runs-on-neoforge.png" alt="Runs on NeoForge" width="216" height="34">
  <img src="docs/images/pill-requires-balm.png" alt="Requires Balm" width="162" height="34">
  <img src="docs/images/pill-requires-fabric-api.png" alt="On Fabric, requires Fabric API" width="234" height="34">
</p>

<img src="docs/images/header-changelog.gif" alt="Changelog" width="100%">

**1.7.0**: baby lobsters drop a claw when they grow up, as baby crabs do, and with `pinching.pinchOtherMobs` on, animals
flee from a pinch instead of standing still (1.21.1 and later). One new config option.

**1.6.4**: minecarts with hoppers empty crab pots, raw fish from other mods is bait, and on 1.20.1 crab and lobster
count as fish for other mods, such as Farmer's Delight.

**1.6.3**: boats no longer pick up lobsters on 26.1 and later, Impaling works on crabs and lobsters (not on
1.20.1), and comparators notice through a block that a crab pot is gone.

**1.6.2**: crabs and lobsters no longer break turtle eggs, magma under water no longer hurts them, and
crabs don't pinch while they dance.

**1.6.1**: lobsters stay in the water, and go back to it from land. Pufferfish leave crabs and lobsters
alone (not on 1.20.1), and lobsters also live in the oceans other mods add to `c:is_ocean`.

**1.6.0**: hoppers bait crab pots and take out the catch, and comparators read what a pot holds. On
26.1 and later, a baby crab or lobster that a golden dandelion keeps small stays that way in a bucket.

**1.5.0**: crab pots that catch crabs and lobsters, lobsters that breed on seagrass, a claw from
each baby crab that grows up, buckets that show the colour of what is inside, crabs that dance to a
jukebox, and three advancements. Two new config options.

**1.4.0**: crab cakes and lobster stew, blue lobsters as a rare find with an advancement, footsteps
and clacking claws for lobsters, and dolphins, cats and ocelots that take crab and lobster. Bred crabs
count as pets and don't pinch, data packs can pick the ground crabs spawn on, and updating no longer
logs config errors on Fabric. One new config option.

**1.3.0**: crabs breed on seagrass, and their claws snap when they pinch and clack now and then,
with a sound of their own. Sneaking players get past crabs, lobsters pinch back when hit, buckets
keep a baby crab a baby, and three advancements join the Husbandry tab. Two new config options.

**1.2.0**: sounds with subtitles, the colour in the bucket tooltip, crabs that stay on the sand and
generate with beaches, tags for what crabs and lobsters follow and where crabs walk, `c:` food and
bucket tags, and config values kept within their ranges. Colours are now saved as names: worlds from
1.1.x load fine, but going back to 1.1.x turns the crabs and lobsters saved by 1.2.0 red. The 26.2 and
26.3 builds also get the 1.1.1 fixes.

**1.1.2** (26.4 and 26.4.1): the 26.4 jars, rebuilt against Minecraft 26.4.1. No other changes.

**1.1.1** (1.20.1, 1.21.1, 26.1 and 26.4): dispensers release crabs and lobsters from their buckets,
baby crabs and pet crabs (named, on a lead or released from a bucket) no longer pinch, claws stack to
64, and the 26.1 and 26.4 jars declare the right pack format.

**1.1.0**: ported to 1.20.1, 1.21.1 and 26.1 to 26.4 on Fabric, Forge and NeoForge, now on Balm
instead of GeckoLib. New: spawn eggs, a creative tab, a config file with spawn options, biome tags
for spawns, and pinch death messages. Fixed: crabs pinching on Peaceful, crabs killing turtles and
other mobs, mobs forgetting their health and name on reload, a crash on bad variant data, brewing
turning splash potions into regular ones, food with no saturation, and baby crabs drawn full size.

The full list is in [CHANGELOG.md](CHANGELOG.md).

<img src="docs/images/header-links.gif" alt="Links" width="100%">

- Downloads: [CurseForge](https://www.curseforge.com/projects/616110)
- Bugs and ideas: [issue tracker](https://github.com/ISenseHostility/Crustaceans/issues)
- Building from source and publishing: [docs/PUBLISHING.md](docs/PUBLISHING.md)

**Building from source:** `cd` into a version folder (`26.4`, `26.3`, `26.2`, `26.1`, `1.21.1` or
`1.20.1`), then `./gradlew build`. The jars land in `<loader>/build/libs/`.

## License

MIT. See [LICENSE](LICENSE).
