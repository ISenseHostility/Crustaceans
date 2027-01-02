# Building and publishing

## Layout

```
1.20.1/               Gradle build for Minecraft 1.20.1: common, fabric, forge
1.21.1/               Gradle build for Minecraft 1.21.1: common, fabric, forge, neoforge
26.1/                 Gradle build for Minecraft 26.1, 26.1.1 and 26.1.2 (one jar per loader for all
                      three): common, fabric, forge, neoforge
26.2/                 Gradle build for Minecraft 26.2: common, fabric, neoforge
26.3/                 Gradle build for Minecraft 26.3: common, fabric, forge, neoforge
26.4/                 Gradle build for Minecraft 26.4 and 26.4.1 (one jar per loader for both, built
                      against 26.4.1): common, fabric, forge, neoforge
shared/resources/     assets used by every version (textures, language files, item models)
shared/resources-26/  assets only 26.x uses (item model definitions in items/, spawn egg models
                      and textures)
buildlogic/           publishing.gradle, the CurseForge upload setup shared by every build
tools/                gen_data.py (writes the data files: loot tables, recipes, tags...),
                      geo2java.py (writes the model and animation code of every version folder
                      from the Blockbench files in art/source-models),
                      server_checks/ (checks a built jar on a real server, see below)
art/generator/        the Python scripts that draw every image in docs/images and the mod icon
```

Each version folder is its own Gradle build, with its own wrapper. `common` holds the code that
does not depend on a loader. Each loader module compiles `common` into its own jar.

## Building

```bash
cd 26.4
./gradlew build
```

The jars end up in `<minecraft>/<loader>/build/libs/`, named
`crustaceans-<loader>-<minecraft>-<version>.jar`. Gradle downloads the Java versions it needs: 25 for
26.x (Gradle itself also runs on 25 there), 21 for 1.21.1, 17 for 1.20.1, and also 25 and 8 for
ForgeGradle's own tools.

The data files (loot tables, recipes, tags, damage type) differ between versions and are written
by `tools/gen_data.py`, for example
`python3 tools/gen_data.py 26.4/common/src/main/resources 26.4`.

The names config screens show for the options are in `shared/resources/assets/crustaceans/lang/en_us.json`
twice: as `crustaceans.configuration.<category>.<option>` for Balm on 26.x, and as
`config.crustaceans.<category>.<option>` for Balm on 1.20.1 and 1.21.1. Add a new option under both,
each with its `.tooltip`.

Minecraft 26.1 to 26.4 notes:

- 26.2 has no Forge module: Balm has no Forge build for it. The 26.1 Forge jar is published for
  26.1.1 and 26.1.2 only, because Balm's Forge builds for 26.1 do not start.
- On Forge 26.3 and 26.4, Balm's Forge registrars fail (they ask for holders before Forge has filled
  the registries, and refuse to add mob spawns), so the Forge module registers the sound events,
  blocks, entity types, items and creative tab itself (`forge/.../registry/`) and adds the spawns with a biome modifier,
  `data/crustaceans/forge/biome_modifier/natural_spawns.json`.
- On NeoForge 26.x the mod adds its items to the vanilla creative tabs itself: Balm's callback
  listens on the wrong event bus there.
- From 26.4 dispensing is an item component: the crab and lobster buckets get vanilla's
  `filled_bucket` dispense behaviour in `ModItems`. Older versions register the behaviour in
  `ModDispenserBehaviors`, from each loader's common setup.
- `common/src/main/resources/pack.mcmeta` gives the version's resource pack format as `min_format`
  and its data pack format as `max_format`, since the one file describes both the jar's assets and
  its data (26.1: 84 and 101, 26.2: 88 and 107, 26.3: 97 and 121, 26.4: 104 and 129). The numbers
  are in `version.json` inside the Minecraft jar (`pack_version`). Update them when porting.

To try the mod in game: `./gradlew :fabric:runClient`, `:neoforge:runClient` or `:forge:runClient`
(and `runServer`). Each run keeps its world in `<loader>/runs/`.

To check a built jar the way players get it, on a real dedicated server, use
`tools/server_checks/run.sh`. It downloads the loader's server, starts it with the jars you give
(the mod, Balm, and Fabric API on Fabric) and runs `checks.py` over RCON:

```bash
tools/server_checks/run.sh neoforge 26.4 26.4.0.19-beta flat \
    26.4/neoforge/build/libs/crustaceans-neoforge-26.4-1.7.0.jar path/to/balm-neoforge-26.4-26.4.0.3.jar
```

- `flat` checks saved colours (names, and the numbers older versions saved), buckets released by a
  dispenser (a baby's too, and on 26.x one that a golden dandelion keeps small), hurt and death sounds, the sound events (not on 1.20.1), the tags
  (item tags not on 1.20.1), two crabs breeding, how many of 400 lobsters are blue, a crafter making
  both dishes (not on 1.20.1, which has no crafter), and the mod's data loading without errors. It
  prints a PASS or FAIL line for each.
- `farm` sets crab pots to catch something every 3 seconds or so and checks what they hold in a plains
  and an ocean biome, dry and without bait, and what they drop when broken. Hoppers bait and empty some
  of them, minecarts with hoppers empty others, standing still and at full speed, and comparators read them.
  A data pack puts deserts in the loaders' ocean tag, and a pot there has to catch a lobster. It also puts beef
  in the shared tag for raw fish, which makes it bait. It also breeds lobsters, puts a baby in a bucket, checks that lobsters don't
  drown, stay in a pond and walk back into it, aren't stung by pufferfish (not on 1.20.1), aren't
  picked up by boats and aren't hurt by magma under water, that Impaling works on them (not on 1.20.1), that crabs don't break the turtle eggs they walk on,
  lets baby crabs grow up for their claws (and a baby lobster without one, with `growing.growingLobstersDropClaws` off) and plays a jukebox to crabs. Baiting and
  emptying a pot by hand, and the three advancements, need a real player: check those in a client.
- `pinch` writes a config with `pinching.pinchOtherMobs = true` and lets cows stand in for players:
  a crab pinches a cow in it but a pet, baby or dancing crab does not, and a lobster pinches back a cow that
  hits it from close by but not from 4 blocks away. Sneaking needs a real player, so it is not
  checked here. The config it writes lacks the other options, like one from an older version, so
  this also checks that they get added. It turns `growing.growingCrabsDropClaws` off and checks that too, and
  that a baby lobster that grows up still drops a claw. Cows that move have to flee from a pinch.
- `wander` puts 20 crabs between a strip of sand, a strip of grass and a pool, and counts where they
  are each minute. `WANDER_START=inside` starts them on the sand and in the water instead.
- `beach` makes a normal world, loads the land around five beaches and counts the crabs (and
  turtles) that generate there. It lists where the crabs are, whether that is in
  `crustaceans:spawns_crabs` and whether they stand on sand.
- `rocky` looks for crabs on stony shores, with a data pack that lets them live there on rock.

To run several servers at once, give each its own `PORT` (25565 by default; the port 10 above it is
used too). Set `JAVA` to the java the server needs: 17 or newer for 1.20.1, 21 for 1.21.1, 25 for
26.x. The server folder is `build/server-checks/<loader>-<minecraft>-<loader version>`. Some of the log lines
it lists as possible problems come with every run and are harmless: `No data fixer registered for
crustaceans:crab` (Fabric on 1.20.1 and 1.21.1, for any modded mob), Forge correcting the new
`crustaceans-common.toml` and its own `server.removeErroring...` keys on the first start, and an
`io.netty.channel.kqueue.Native` error from the debug log on NeoForge and Forge for 26.x (kqueue
exists only on macOS and BSD).

On Forge for 1.21.1, every dev run logs `Cannot get config value before config is loaded` from
Balm's config reload listener as the game stops, even if the config was not touched. Forge throws
this only in a development environment, and config changes made while the game runs still apply.
It is in Balm 21.0.68, the newest Balm for 1.21.1, so the fix has to come from Balm.

To release a version for some Minecraft versions only, set `version=` in those folders only and start
**Publish** by hand with that list, with **Dry run** unticked. A GitHub release would also start the
other folders, and their jobs fail the tag check.

## Releasing a new version

1. Set `version=` in the `gradle.properties` of every version folder (`1.20.1`, `1.21.1`, `26.1`,
   `26.2`, `26.3`, `26.4`).
2. Add a `## <version>` section at the top of `CHANGELOG.md`. That section becomes the release notes
   on CurseForge, and publishing stops with an error if it is missing.
3. Commit and push, then publish a GitHub release whose tag is the version (`1.2.0` or `v1.2.0`).

The **Publish** workflow then builds every Minecraft version and uploads every loader's jar to
CurseForge, with:

| | |
|---|---|
| Version number | `<version>+<minecraft>-<loader>`, for example `1.1.0+1.21.1-fabric` or `1.1.0+26.1-neoforge` |
| Name | `Crustaceans <version> (<Loader> <minecraft>)`, for example `Crustaceans 1.1.0 (NeoForge 26.1 to 26.1.2)` |
| Game versions | `publish_minecraft_versions` in `gradle.properties` (26.1: `26.1,26.1.1,26.1.2`), or else `minecraft_version`; `<loader>_publish_minecraft_versions` narrows it for one loader (26.1: `forge_publish_minecraft_versions=26.1.1,26.1.2`) |
| Release type | `release_type` in `gradle.properties`: `release`, `beta` or `alpha` |
| Dependencies | Balm (required), and Fabric API (required) for Fabric jars |
| Environment | client and server |

The workflow checks that the release tag matches `version=` and refuses to publish if it does not.

You can also start it by hand under **Actions → Publish → Run workflow**, for all Minecraft
versions (`all`) or for a comma-separated list of version folders, such as `26.4, 26.3, 26.2, 26.1`
to publish only the 26.x builds. A hand-started run is a dry run unless you untick **Dry run**.

## Secret

Add this under **Settings → Secrets and variables → Actions** of the GitHub repository:

| Secret | Where to get it |
|---|---|
| `CURSEFORGE_TOKEN` | curseforge.com → Account settings → API tokens. |

The workflow stops with an error if the secret is missing, unless it is a dry run. After adding it,
open the failed run in the Actions tab and choose **Re-run all jobs**.

## Publishing from your own computer

```bash
cd 26.4
CURSEFORGE_TOKEN=... ./gradlew build publishMods
```

Without the token (or with `PUBLISH_DRY_RUN=true`) `publishMods` is a dry run: it prints every file,
dependency and changelog it would upload, and uploads nothing.

The project id is `curseforge_project_id` in each `gradle.properties`.

## Project pages

- `README.md` is the GitHub page.
- `docs/curseforge.html` is the CurseForge description: paste it into the description editor's
  source (HTML) view.

The CurseForge page loads its images from
`raw.githubusercontent.com/ISenseHostility/Crustaceans/master/docs/images/`, so the images must be on the
`master` branch before the page shows them.

To redraw the images after changing the generator: `python3 art/generator/build.py` (needs Pillow).
It also writes the in-game mod icon, `shared/resources/crustaceans.png`.

The banner, the section headers and the icon move. Each of them is a GIF with a PNG of the same name next to it, which
is its first frame. The pages show the GIFs. Don't delete the PNGs, because older versions of the CurseForge page load
them. To change how something moves, look at what `build.py` does with `frame`: on frame 0 everything has to be in its
place, and at the end of the loop it has to be back there.
