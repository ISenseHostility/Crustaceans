# Changelog

Each version has one section. The publishing pipeline uploads the section of the version it
publishes as the release notes on CurseForge, so keep the heading as `## <version>`.

## 1.7.0

For every Minecraft version: 1.20.1, 1.21.1 and 26.1 to 26.4.

Tested on dedicated servers: 26.4.1 with Fabric Loader 0.20.1, NeoForge 26.4.1.4-beta and Forge
68.0.1; 26.3 with Fabric Loader 0.20.1, NeoForge 26.3.0.119 and Forge 66.1.12; 26.2 with Fabric Loader
0.20.1 and NeoForge 26.2.0.95; 26.1.2 with Fabric Loader 0.19.3, NeoForge 26.1.2.130 and Forge 64.1.7;
1.21.1 with Fabric Loader 0.17.3, NeoForge 21.1.268 and Forge 52.1.21; 1.20.1 with Fabric Loader 0.17.3
and Forge 47.4.29.

### New

- A baby lobster drops a claw when it grows up, as a baby crab does. So breeding lobsters gets you claws for Potions
  of Water Breathing too.
- Config option `growing.growingLobstersDropClaws` (default `true`): turn it off for the lobsters of 1.6.4. The option
  for crabs is still `growing.growingCrabsDropClaws`.

### Fixes

- With `pinching.pinchOtherMobs` on (it is off by default), a pinch didn't scare animals on 1.21.1 and later: a cow
  just stayed next to the crab. Animals now run away, as they do when something else hurts them, and as they already
  did on 1.20.1.

### Good to know

- This counts for every baby lobster, also for the few in the sea that nobody bred. They drop nothing if the game rule
  for mob loot is off.
- For data packs: the tag `crustaceans:is_pinch` is now in the damage type tag `minecraft:panic_causes` (1.21.1 and
  later).

## 1.6.4

For every Minecraft version: 1.20.1, 1.21.1 and 26.1 to 26.4.

Tested on dedicated servers: 26.4.1 with Fabric Loader 0.20.1, NeoForge 26.4.1.4-beta and Forge
68.0.1; 26.3 with Fabric Loader 0.20.1, NeoForge 26.3.0.119 and Forge 66.1.12; 26.2 with Fabric Loader
0.20.1 and NeoForge 26.2.0.95; 26.1.2 with Fabric Loader 0.19.3, NeoForge 26.1.2.130 and Forge 64.1.7;
1.21.1 with Fabric Loader 0.17.3, NeoForge 21.1.268 and Forge 52.1.21; 1.20.1 with Fabric Loader 0.17.3
and Forge 47.4.29.

### Fixes

- On 1.20.1, other mods didn't see that crab and lobster are fish. They are now in the tags that Farmer's
  Delight and others cook with: `forge:raw_fishes`, `forge:cooked_fishes`, and `raw_fish`, `raw_fishes`,
  `cooked_fish` and `cooked_fishes` in `c:foods`. On 1.21.1 and later, raw crab and lobster are now also in
  `c:foods/safe_raw_fish`.

### Changes

- Minecarts with hoppers empty crab pots. Lay rails right under your pots, and a minecart with hopper that stands
  there or passes by, also at full speed, gets the whole catch. While the minecart is full or locked by an
  activator rail, the pot keeps the catch.
- Raw fish from other mods baits crab pots, by hand or with a hopper, if the mod puts it in the shared tag for raw
  fish, `c:foods/raw_fish` (on 1.20.1 also `c:foods/raw_fishes` and `forge:raw_fishes`).

### Good to know

- Raw crab, raw lobster and pufferfish are still no bait.
- A pot that already held a catch above a rail before you updated starts to look for minecarts when you place the
  rail again, or with its next catch.
- For data packs: what you put in `crustaceans:crab_pot_bait` is always bait. Fish from other mods is bait as long as
  cod is in that tag. To keep some or all of it out, add it to the new tag `crustaceans:not_crab_pot_bait`.

## 1.6.3

For every Minecraft version: 1.20.1, 1.21.1 and 26.1 to 26.4.

Tested on dedicated servers: 26.4.1 with Fabric Loader 0.20.1, NeoForge 26.4.1.4-beta and Forge
68.0.1; 26.3 with Fabric Loader 0.20.1, NeoForge 26.3.0.119 and Forge 66.1.12; 26.2 with Fabric Loader
0.20.1 and NeoForge 26.2.0.95; 26.1.2 with Fabric Loader 0.19.3, NeoForge 26.1.2.130 and Forge 64.1.7;
1.21.1 with Fabric Loader 0.17.3, NeoForge 21.1.268 and Forge 52.1.21; 1.20.1 with Fabric Loader 0.17.3
and Forge 47.4.29.

### Fixes

- On 26.1 and later, boats picked up the lobsters they bumped into. They now leave them in the water, as they
  do with fish, and as they already did on 1.21.1 and 1.20.1.
- The Impaling enchantment did nothing extra to crabs and lobsters. A trident with Impaling now hits them as
  hard as it hits fish and turtles. Not on 1.20.1, where a mob is either an arthropod or a water animal, and
  crabs and lobsters are arthropods.
- A comparator that reads a crab pot through a block kept its signal after the pot was broken. It now turns
  off, as with chests.

### Good to know

- A lobster that already sits in a boat stays there until you let it out: break the boat.
- Bane of Arthropods still works on crabs and lobsters as well.
- For data packs: crabs and lobsters are now in the entity tag `minecraft:aquatic` (1.21.1 and later), and
  lobsters in `minecraft:cannot_be_pushed_onto_boats` (26.1 and later).

## 1.6.2

For every Minecraft version: 1.20.1, 1.21.1 and 26.1 to 26.4.

Tested on dedicated servers: 26.4.1 with Fabric Loader 0.20.1, NeoForge 26.4.1.4-beta and Forge
68.0.1; 26.3 with Fabric Loader 0.20.1, NeoForge 26.3.0.119 and Forge 66.1.12; 26.2 with Fabric Loader
0.20.1 and NeoForge 26.2.0.95; 26.1.2 with Fabric Loader 0.19.3, NeoForge 26.1.2.130 and Forge 64.1.7;
1.21.1 with Fabric Loader 0.17.3, NeoForge 21.1.268 and Forge 52.1.21; 1.20.1 with Fabric Loader 0.17.3
and Forge 47.4.29.

### Fixes

- Crabs broke the turtle eggs they walked on, on the beaches they share with turtles. Crabs and lobsters now
  leave turtle eggs whole, also when they drop onto them.
- Magma blocks on the sea floor killed the lobsters that crawled over them. Under water, magma no longer
  hurts lobsters or crabs. On land it still does.
- Crabs pinched while they danced. Now you can join them: a crab doesn't pinch as long as it dances to a
  jukebox, and starts again when the music stops.

### Good to know

- Other mobs, and players, still break turtle eggs as before.

## 1.6.1

For every Minecraft version: 1.20.1, 1.21.1 and 26.1 to 26.4.

Tested on dedicated servers: 26.4.1 with Fabric Loader 0.20.1, NeoForge 26.4.1.4-beta and Forge
68.0.1; 26.3 with Fabric Loader 0.20.1, NeoForge 26.3.0.119 and Forge 66.1.12; 26.2 with Fabric Loader
0.20.1 and NeoForge 26.2.0.95; 26.1.2 with Fabric Loader 0.19.3, NeoForge 26.1.2.130 and Forge 64.1.7;
1.21.1 with Fabric Loader 0.17.3, NeoForge 21.1.268 and Forge 52.1.21; 1.20.1 with Fabric Loader 0.17.3
and Forge 47.4.29.

### Fixes

- Lobsters crawled out of the sea, and out of ponds and tanks. A lobster in the water now only wanders to
  other spots in the water, and one on land walks to the nearest water within 12 blocks. Seagrass still
  leads them anywhere.
- Pufferfish puffed up at lobsters and crabs, and could sting them to death. They now leave both alone,
  as they do turtles and fish. Not on 1.20.1, where a mod can't change this with data.
- Lobsters only lived in the oceans of other mods if those were in `minecraft:is_ocean`. The tag
  `crustaceans:spawns_lobsters` now also takes in the shared ocean tag, `c:is_ocean` (on Fabric for
  1.20.1: `c:ocean`), as crabs already did with beaches. Crab pots in those oceans catch lobsters too.

### Good to know

- A data pack that replaces `crustaceans:spawns_lobsters` keeps its own list.

## 1.6.0

For every Minecraft version: 1.20.1, 1.21.1 and 26.1 to 26.4.

Tested on dedicated servers: 26.4.1 with Fabric Loader 0.20.1, NeoForge 26.4.1.4-beta and Forge
68.0.1; 26.3 with Fabric Loader 0.20.1, NeoForge 26.3.0.119 and Forge 66.1.12; 26.2 with Fabric Loader
0.20.1 and NeoForge 26.2.0.95; 26.1.2 with Fabric Loader 0.19.3, NeoForge 26.1.2.130 and Forge 64.1.7;
1.21.1 with Fabric Loader 0.17.3, NeoForge 21.1.268 and Forge 52.1.21; 1.20.1 with Fabric Loader 0.17.3
and Forge 47.4.29.

### New

- Hoppers work crab pots. One that points into a pot, from above or from the side, baits it whenever it
  is empty, one bait at a time. One underneath gets the catch: the crabs or lobsters, and the claw if
  there is one. While that hopper is full or locked by redstone, the pot keeps the catch.
- Comparators read crab pots: 0 for an empty pot, 1 for a baited one and 15 for one with a catch.

### Fixes

- On 26.1 and later, a baby crab or lobster that you gave a golden dandelion, so that it stays a baby,
  grew up after all once it had been in a bucket. Buckets now keep that, as axolotl buckets do.

### Good to know

- Pots work as before without hoppers. If a pot already holds a catch and stands on a hopper when you
  update, empty it by hand once, or place the hopper again.
- The Pot Luck advancement is still for a catch you take out yourself.
- Babies that were caught with a golden dandelion before 1.6.0 grow up once they are released. Give them
  another one.

## 1.5.0

For every Minecraft version: 1.20.1, 1.21.1 and 26.1 to 26.4.

Tested on dedicated servers: 26.4.1 with Fabric Loader 0.20.1, NeoForge 26.4.1.4-beta and Forge
68.0.1; 26.4 with Fabric Loader 0.20.1, NeoForge 26.4.0.19-beta and Forge 67.0.2; 26.3 with Fabric
Loader 0.19.5, NeoForge 26.3.0.37-beta and Forge 66.1.12; 26.2 with Fabric Loader 0.19.3 and
NeoForge 26.2.0.72; 26.1.2 with Fabric Loader 0.19.3, NeoForge 26.1.2.130 and Forge 64.1.7; 26.1
with NeoForge 26.1.0.19-beta; 1.21.1 with Fabric Loader 0.17.3, NeoForge 21.1.268 and Forge 52.1.21;
1.20.1 with Fabric Loader 0.17.3 and Forge 47.4.29. The crab pots, buckets, dance and advancements
were tried in clients for 26.4.1 (Fabric, NeoForge and Forge), 1.21.1 (Fabric and NeoForge) and
1.20.1 (Fabric and Forge).

### New

- Crab pots. Craft one from four sticks, four string and an iron ingot, bait it with cod, salmon,
  tropical fish or rotten flesh, and put it under water. In about 5 minutes it catches something: a
  lobster in the biomes lobsters live in, a crab anywhere else. Right-click it for one or two raw crabs
  or lobsters, and now and then a claw. Breaking a full pot drops the catch as well.
- Lobsters breed. Feed two of them seagrass and they have a baby with the colour of one of them, so two
  blue lobsters have blue babies. Baby lobsters don't pinch back, and a bucket keeps them a baby.
  Lobsters you fed or bred don't despawn. As with crabs, a few of the lobsters in the sea are babies.
- A baby crab drops a claw when it grows up.
- Buckets show the colour of the crab or lobster inside, also the ones you already have.
- Crabs near a playing jukebox dance.
- Three advancements in the Husbandry tab: Pot Luck (take a catch out of a crab pot), Shellmates (breed
  two lobsters) and Crab Rave (watch a crab dance).
- Two config options: `crabPot.minutesPerCatch` (default `5.0`) and `growing.growingCrabsDropClaws`
  (default `true`).
- For data packs: the item tag `crustaceans:crab_pot_bait`, and the loot tables
  `crustaceans:gameplay/crab_pot/crab` and `crustaceans:gameplay/crab_pot/lobster` for what a catch
  gives.

### Fixes

- On 1.21.1, baby crabs were drawn as big as grown ones.

### Good to know

- Worlds from 1.4.0 load as they are. If you go back to 1.4.0, crab pots disappear, also from
  chests, and baby lobsters are grown up at once.

## 1.4.0

For every Minecraft version: 1.20.1, 1.21.1 and 26.1 to 26.4.

Tested on dedicated servers: 26.4.1 with Fabric Loader 0.20.1, NeoForge 26.4.1.4-beta and Forge
68.0.1; 26.4 with Fabric Loader 0.20.1, NeoForge 26.4.0.19-beta and Forge 67.0.2; 26.3 with Fabric
Loader 0.19.5, NeoForge 26.3.0.37-beta and Forge 66.1.12; 26.2 with Fabric Loader 0.19.3 and NeoForge
26.2.0.72; 26.1.2 with Fabric Loader 0.19.3, NeoForge 26.1.2.130 and Forge 64.1.7; 26.1 with NeoForge
26.1.0.19-beta; 1.21.1 with Fabric Loader 0.17.3, NeoForge 21.1.268 and Forge 52.1.21; 1.20.1 with
Fabric Loader 0.17.3 and Forge 47.4.29. The dishes, the blue lobster advancement and the lobsters'
sounds and claws were checked in Fabric clients for 26.4.1, 1.21.1 and 1.20.1.

### New

- Crab cakes and lobster stew. Craft a cooked crab, bread and an egg into crab cakes (9 hunger), or a
  cooked lobster, a carrot, a baked potato and a bowl into a lobster stew (10 hunger). You get the bowl
  back.
- Blue lobsters are a rare find: about 1 in 50, where it used to be 1 in 3. The others are red or
  brown. Lobsters you already have keep their colour.
- An advancement for catching a blue lobster in a bucket: Once in a Blue Lobster.
- Lobsters tap along as they walk and clack their claws now and then, with a subtitle.
- Dolphins take crab and lobster, raw or cooked, like other fish. Cats and ocelots like them raw, on
  1.21.1 and later: on 1.20.1 their food can't be changed by data. On 26.x nautiluses take them too,
  as they eat what counts as fish.
- The block tag `crustaceans:crabs_spawnable_on`, for data packs: the ground crabs can spawn on. It
  holds `#crustaceans:crab_preferred_ground`, which is sand by default.
- Config option `spawning.blueLobsterChance` (default `2.0`): how many lobsters in 100 are blue. Set it
  to `33.3` for the lobsters of 1.3.0.

### Fixes

- Crabs could only spawn on sand, even if a data pack let them live in other biomes or changed
  `crustaceans:crab_preferred_ground`. They now spawn on the blocks in `crustaceans:crabs_spawnable_on`.
- Crabs you bred pinched you once they grew up. They now count as pets, like crabs with a name, on a
  lead or released from a bucket, and don't pinch unless `pinching.petCrabsPinch` is on. Crabs bred
  with 1.3.0 can't be told apart from wild ones: give them a name, or catch them in a bucket once.
- On Fabric, the first start after an update no longer logs an error for each new config option or
  replaces your config file. The mod adds the new options to the file you have and leaves the rest of
  it alone.

### Changes

- The dishes are in `c:foods`, and the stew in `c:foods/soup` (on Fabric for 1.20.1: `c:foods`).

## 1.3.0

For every Minecraft version: 1.20.1, 1.21.1 and 26.1 to 26.4.

Tested on dedicated servers: 26.4.1 with Fabric Loader 0.20.1, NeoForge 26.4.1.4-beta and Forge
68.0.1; 26.4 with Fabric Loader 0.20.1, NeoForge 26.4.0.19-beta and Forge 67.0.2; 26.3 with Fabric
Loader 0.19.5, NeoForge 26.3.0.37-beta and Forge 66.1.12; 26.2 with Fabric Loader 0.19.3 and NeoForge
26.2.0.72; 26.1.2 with Fabric Loader 0.19.3, NeoForge 26.1.2.130 and Forge 64.1.7; 26.1 with NeoForge
26.1.0.19-beta; 1.21.1 with Fabric Loader 0.17.3, NeoForge 21.1.268 and Forge 52.1.21; 1.20.1 with
Fabric Loader 0.17.3 and Forge 47.4.29. The claw animations and subtitles were checked in a 26.4.1
Fabric client.

### New

- Crabs breed. Feed two crabs seagrass (or anything in the `crustaceans:crab_food` tag) and they have a
  baby with the colour of one of them. Babies follow their parents and grow up like other animals.
- Claws that move. A crab snaps its claws when it pinches and clacks them now and then, with a sound
  and a subtitle of its own. A lobster snaps its claws when it pinches.
- Lobsters pinch back. Hit a lobster from 2 blocks away or closer and it pinches you, as hard as a crab
  does. Arrows, tridents and other things thrown from further away go unanswered. The crabs' rules
  apply: no pinching on Peaceful unless `pinching.pinchInPeaceful` is on, none in Creative, and mobs
  that hit a lobster only get pinched back if `pinching.pinchOtherMobs` is on.
- Sneaking players get past crabs without a pinch, as they walk on magma blocks without getting burnt.
- Three advancements in the Husbandry tab: Snip Snap (get pinched), and Crab Grab and Claws for
  Celebration (catch a crab, or a lobster, in a bucket) after Tactical Fishing.
- The damage type tag `crustaceans:is_pinch`, for data packs. It holds the pinch damage type, which
  crabs and lobsters both use.
- Config options:
  - `pinching.sneakingAvoidsPinches` (default `true`): sneaking players don't get pinched by crabs.
  - `pinching.lobstersPinchBack` (default `true`): lobsters pinch whoever hits them. Turn it off for
    the lobsters of 1.2.0.

### Changes

- Crab buckets keep the crab's age, as axolotl buckets do, so a baby crab comes out a baby. Crabs
  caught before 1.3.0 come out grown up, as before.
- `pinching.pinchInPeaceful` and `pinching.pinchOtherMobs` now apply to lobsters too.
- On Fabric, the first start with a config file from before 1.3.0 logs an error for each of the two
  new options, adds them with their defaults and keeps a copy of the old file as
  `crustaceans-common.toml.bak1`. Your other settings stay as they were, and the next start is quiet.

## 1.2.0

For every Minecraft version: 1.20.1, 1.21.1 and 26.1 to 26.4. The 26.2 and 26.3 builds also get the
1.1.1 fixes with this version.

**Before you update:** 1.2.0 saves the colour of crabs and lobsters as a name (`"orange"`) instead of a
number. Worlds and buckets saved by 1.1.x still load with their colours. If you go back to 1.1.x
after opening a world with 1.2.0, the crabs and lobsters that were saved by 1.2.0 turn red, and so do
the ones in buckets. Make a backup first if you might go back.

Tested on dedicated servers: 26.4.1 with Fabric Loader 0.20.1, NeoForge 26.4.1.4-beta and Forge
68.0.1; 26.4 with Fabric Loader 0.20.1, NeoForge 26.4.0.19-beta and Forge 67.0.2; 26.3 with Fabric
Loader 0.19.5, NeoForge 26.3.0.37-beta and Forge 66.1.12; 26.2 with Fabric Loader 0.19.3 and NeoForge
26.2.0.72; 26.1.2 with Fabric Loader 0.19.3, NeoForge 26.1.2.130 and Forge 64.1.7; 26.1 with NeoForge
26.1.0.19-beta; 1.21.1 with Fabric Loader 0.17.3, NeoForge 21.1.268 and Forge 52.1.21; 1.20.1 with
Fabric Loader 0.17.3 and Forge 47.4.29.

### New

- Sounds. Crabs and lobsters make a sound when hurt and when they die, crabs tap along as they walk
  and snap when they pinch, and catching either one in a bucket has its own sound. All of them have
  subtitles. They are vanilla sounds at another pitch, listed in `assets/crustaceans/sounds.json`, so
  a resource pack can replace them.
- The tooltip of a crab or lobster bucket names the colour of what is inside, like tropical fish
  buckets.
- Tags for data packs:
  - `crustaceans:crab_food` and `crustaceans:lobster_food` (items): what crabs and lobsters follow.
    Seagrass by default, as before.
  - `crustaceans:crab_preferred_ground` (blocks): the ground crabs like to wander onto. Sand by
    default.
  - Raw crab and lobster are in `c:foods/raw_fish`, the cooked ones in `c:foods/cooked_fish`, and the
    buckets in `c:buckets/entity_water`, so other mods that use these tags accept them. On Fabric
    for 1.20.1 the tags are `c:foods` and `c:entity_water_buckets`; Forge for 1.20.1 has no such tags.
  - `crustaceans:spawns_crabs` also takes in the beaches other mods add to `c:is_beach` (`c:beach` and
    `forge:is_beach` on 1.20.1). Snowy beaches are in there too, so crabs now also live there.
- Readable option names and descriptions for in-game config screens, in the language file.

### Changes

- Crabs count as creatures now, like turtles, instead of water creatures like fish. They come with
  the beach when new chunks are made, share the land animals' mob cap, and no longer despawn when
  nobody is near. Beaches that were generated before do not get a batch of crabs: crabs appear there
  slowly, as land animals do.
- Crabs and turtles now share the beach's spawns. With the default weights (crabs 12, turtles 5),
  about 3 in 10 beach spawns are turtles, so new beaches have fewer turtles than before. Lower
  `spawning.crabWeight` to see more turtles.
- Crabs no longer stroll into the sea or wander inland onto the grass. They walk out of the water,
  head for sand, and a crab on sand only wanders to more sand. Holding seagrass still leads them
  anywhere.
- Config values are kept within their ranges: pinch damage 0 to 100, spawn weights 0 to 1000 and
  group sizes 1 to 16. On NeoForge and Forge for 26.x the file shows the ranges; on 1.20.1 and
  1.21.1 the comments state them.

### Fixes for 26.2 and 26.3

These came in 1.1.1 for the other versions: dispensers release crabs and lobsters from their buckets
instead of throwing the buckets out, baby crabs and pet crabs (named, on a lead or released from a
bucket) no longer pinch, claws stack to 64, crabs look for something to pinch only when pinching is
on, and the jars declare the pack format of their own Minecraft version instead of 1.21.1's. On
Fabric, the first start logs an error about the new config option `pinching.petCrabsPinch`; Balm adds
it with its default and keeps your other settings.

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
- Built on [Balm](https://www.curseforge.com/minecraft/mc-mods/balm). GeckoLib is no longer needed: the crab and lobster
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
- GitHub Actions builds every push, and publishes to CurseForge when a GitHub release
  is published. See [docs/PUBLISHING.md](https://github.com/ISenseHostility/Crustaceans/blob/master/docs/PUBLISHING.md).

## 1.0.1

The last release for Minecraft 1.19.2 (Forge, GeckoLib).
