# Building and publishing

## Layout

```
1.20.1/            Gradle build for Minecraft 1.20.1: common, fabric, forge
1.21.1/            Gradle build for Minecraft 1.21.1: common, fabric, forge, neoforge
shared/resources/  assets used by both versions (textures, item models, language files)
buildlogic/        publishing.gradle, the Modrinth and CurseForge upload setup shared by both builds
tools/             gen_data.py (writes the data files: loot tables, recipes, tags...),
                   geo2java.py (turned the original GeckoLib models into vanilla model code)
art/generator/     the Python scripts that draw every image in docs/images and the mod icon
```

Each version folder is its own Gradle build, with its own wrapper. `common` holds the code that
does not depend on a loader. Each loader module compiles `common` into its own jar.

## Building

```bash
cd 1.21.1
./gradlew build
```

The jars end up in `1.21.1/<loader>/build/libs/`, named `crustaceans-<loader>-<minecraft>-<version>.jar`.
Gradle downloads the Java versions it needs: 21 for 1.21.1, 17 for 1.20.1, and also 25 and 8 for
ForgeGradle's own tools.

To try the mod in game: `./gradlew :fabric:runClient`, `:neoforge:runClient` or `:forge:runClient`
(and `runServer`). Each run keeps its world in `<loader>/runs/`.

## Releasing a new version

1. Set `version=` in both `1.20.1/gradle.properties` and `1.21.1/gradle.properties`.
2. Add a `## <version>` section at the top of `CHANGELOG.md`. That section becomes the release notes
   on Modrinth and CurseForge, and publishing stops with an error if it is missing.
3. Commit and push, then publish a GitHub release whose tag is the version (`1.2.0` or `v1.2.0`).

The **Publish** workflow then builds both Minecraft versions and uploads every loader's jar to
Modrinth and CurseForge, with:

| | |
|---|---|
| Version number | `<version>+<minecraft>-<loader>`, for example `1.1.0+1.21.1-fabric` |
| Name | `Crustaceans <version> (<Loader> <minecraft>)` |
| Release type | `release_type` in `gradle.properties`: `release`, `beta` or `alpha` |
| Dependencies | Balm (required), and Fabric API (required) for Fabric jars |
| Environment | client and server |

The workflow checks that the release tag matches `version=` and refuses to publish if it does not.

You can also start it by hand under **Actions → Publish → Run workflow**, for one Minecraft
version or all of them. A hand-started run is a dry run unless you untick **Dry run**.

## Secrets

Add these under **Settings → Secrets and variables → Actions** of the GitHub repository:

| Secret | Where to get it |
|---|---|
| `MODRINTH_TOKEN` | modrinth.com → Settings → Personal access tokens. Scopes: *Create versions* (and *Read projects*). |
| `CURSEFORGE_TOKEN` | curseforge.com → Account settings → API tokens. |

The workflow stops with an error if either secret is missing, unless it is a dry run. After adding a
missing secret, open the failed run in the Actions tab and choose **Re-run all jobs**.

## Publishing from your own computer

```bash
cd 1.21.1
MODRINTH_TOKEN=... CURSEFORGE_TOKEN=... ./gradlew build publishMods
```

Without tokens (or with `PUBLISH_DRY_RUN=true`) `publishMods` is a dry run: it prints every file,
dependency and changelog it would upload, and uploads nothing. Single platforms:
`publishModrinth`, `publishCurseforge`.

The project ids are `modrinth_project_id` and `curseforge_project_id` in each `gradle.properties`.

## Project pages

- `README.md` is the GitHub page.
- `docs/modrinth.md` is the Modrinth description: paste it into the project's Description tab.
- `docs/curseforge.html` is the CurseForge description: paste it into the description editor's
  source (HTML) view.

Both pages load their images from `raw.githubusercontent.com/ISenseHostility/Crustaceans/master/docs/images/`,
so the images must be on the `master` branch before the pages show them.

To redraw the images after changing the generator: `python3 art/generator/build.py` (needs Pillow).
It also writes the in-game mod icon, `shared/resources/crustaceans.png`.
