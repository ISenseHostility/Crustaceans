#!/bin/bash
# Runs checks.py against a real dedicated server with the given mod jars.
#
#   tools/server_checks/run.sh <fabric|neoforge|forge> <minecraft> <loader version> <flat|farm|pinch|wander|beach|rocky> <jar>...
#
# for example, from the repository root after building 26.4:
#
#   tools/server_checks/run.sh neoforge 26.4 26.4.0.19-beta flat \
#       26.4/neoforge/build/libs/crustaceans-neoforge-26.4-1.7.0.jar ~/Downloads/balm-neoforge-26.4-26.4.0.3.jar
#
# Give the Crustaceans jar and what it needs (Balm, and Fabric API on Fabric). The server runs in
# build/server-checks/<loader>-<minecraft>-<loader version> (or $WORK), which keeps the downloaded
# loader between runs; the world is made anew each time. It needs ports 25565 and 25575 free, or
# $PORT and the port 10 above it: give each run its own PORT to run several servers at once.
# JAVA picks the java to run it with (default: java): 17 or newer for 1.20.1, 21 for 1.21.1, 25 for 26.x.
#
# Prints the checks' PASS/FAIL/INFO lines, the config file the mod wrote and the log lines that look
# like problems. The full log is server.log in the server folder.
set -u
if [ $# -lt 5 ]; then sed -n 2,19p "$0"; exit 2; fi
loader=$1; mc=$2; lv=$3; mode=$4; shift 4
here=$(cd "$(dirname "$0")" && pwd)
java=${JAVA:-java}
port=${PORT:-25565}
export RCON_PORT=$((port + 10))
case $mc in
  1.20.1) era=1.20.1;;
  1.21.1) era=1.21.1;;
  *) era=26;;
esac
jars=()
for m in "$@"; do jars+=("$(cd "$(dirname "$m")" && pwd)/$(basename "$m")") || exit 1; done
dir=${WORK:-$here/../../build/server-checks/$loader-$mc-$lv}
mkdir -p "$dir" && cd "$dir" || exit 1
log=$PWD/server.log

case $loader in
  fabric)
    # The Fabric launcher downloads the Minecraft server itself on the first start.
    [ -f fabric-server-launch.jar ] || curl -sSfL -o fabric-server-launch.jar \
        "https://meta.fabricmc.net/v2/versions/loader/$mc/$lv/1.1.2/server/jar" || exit 1
    cmd=("$java" -Xmx3G -jar fabric-server-launch.jar nogui);;
  neoforge)
    if [ ! -f libraries/net/neoforged/neoforge/$lv/unix_args.txt ]; then
      curl -sSfL -o installer.jar "https://maven.neoforged.net/releases/net/neoforged/neoforge/$lv/neoforge-$lv-installer.jar" || exit 1
      "$java" -jar installer.jar --installServer . > install.log 2>&1 || { tail -20 install.log; exit 1; }
    fi
    cmd=("$java" -Xmx3G @libraries/net/neoforged/neoforge/$lv/unix_args.txt nogui);;
  forge)
    shim=$(ls forge-*-shim.jar 2>/dev/null | head -1)
    if [ -z "$shim" ] && [ ! -f libraries/net/minecraftforge/forge/$mc-$lv/unix_args.txt ]; then
      curl -sSfL -o installer.jar "https://maven.minecraftforge.net/net/minecraftforge/forge/$mc-$lv/forge-$mc-$lv-installer.jar" || exit 1
      "$java" -jar installer.jar --installServer . > install.log 2>&1 || { tail -20 install.log; exit 1; }
      shim=$(ls forge-*-shim.jar 2>/dev/null | head -1)
    fi
    if [ -n "$shim" ]; then cmd=("$java" -Xmx3G -jar "$shim" nogui)
    else cmd=("$java" -Xmx3G @libraries/net/minecraftforge/forge/$mc-$lv/unix_args.txt nogui); fi;;
  *) echo "unknown loader: $loader"; exit 2;;
esac

rm -rf mods world logs crash-reports config/crustaceans*
mkdir -p mods config
cp "${jars[@]}" mods/ || exit 1
if [ "$mode" = pinch ]; then
  # The pinch checks use mobs in place of players. The mod fills in the other options with their
  # defaults, as after an update; NeoForge for 26.3 and later names the file crustaceans-local.toml.
  printf '[pinching]\n# a note of my own\npinchOtherMobs = true\n\n[growing]\ngrowingCrabsDropClaws = false\n' | tee config/crustaceans-common.toml > config/crustaceans-local.toml
fi
if [ "$mode" = farm ]; then
  # Crab pots that catch something every 3 seconds or so, for the checks to wait for, and lobsters that keep
  # their claws when they grow up.
  printf '[crabPot]\nminutesPerCatch = 0.05\n\n[growing]\ngrowingLobstersDropClaws = false\n' | tee config/crustaceans-common.toml > config/crustaceans-local.toml
  # A data pack that makes deserts an ocean as a biome mod would: in the loaders' shared ocean tag
  # (c:is_ocean, or Fabric's older c:ocean on 1.20.1).
  case $mc in 1.20.1) ocean=ocean;; *) ocean=is_ocean;; esac
  pack=world/datapacks/other_mods
  mkdir -p $pack/data/c/tags/worldgen/biome
  echo '{"pack": {"description": "Deserts count as oceans and beef as fish", "pack_format": 15, "supported_formats": [15, 9999], "min_format": 15, "max_format": 9999}}' > $pack/pack.mcmeta
  echo '{"values": ["minecraft:desert"]}' > $pack/data/c/tags/worldgen/biome/$ocean.json
  # It also adds a raw fish, to the tag that fish mods use. On 1.20.1 two recipes show whether crab and
  # lobster are in such tags: other versions have a command for that.
  if [ "$mc" = 1.20.1 ]; then
    mkdir -p $pack/data/forge/tags/items $pack/data/checks/recipes
    echo '{"values": ["minecraft:beef"]}' > $pack/data/forge/tags/items/raw_fishes.json
    echo '{"type": "minecraft:blasting", "ingredient": {"tag": "forge:raw_fishes"}, "result": "minecraft:diamond", "cookingtime": 20}' > $pack/data/checks/recipes/raw.json
    echo '{"type": "minecraft:blasting", "ingredient": {"tag": "c:foods/cooked_fishes"}, "result": "minecraft:emerald", "cookingtime": 20}' > $pack/data/checks/recipes/cooked.json
  else
    mkdir -p $pack/data/c/tags/item/foods
    echo '{"values": ["minecraft:beef"]}' > $pack/data/c/tags/item/foods/raw_fish.json
  fi
fi
if [ "$mode" = rocky ]; then
  # A data pack that lets crabs live on stony shores: the biome, and the rock there as their ground.
  case $mc in 1.20.1) blocks=blocks;; *) blocks=block;; esac
  pack=world/datapacks/rocky_crabs
  mkdir -p $pack/data/crustaceans/tags/worldgen/biome $pack/data/crustaceans/tags/$blocks
  echo '{"pack": {"description": "Crabs on stony shores", "pack_format": 15, "supported_formats": [15, 9999], "min_format": 15, "max_format": 9999}}' > $pack/pack.mcmeta
  echo '{"values": ["minecraft:stony_shore"]}' > $pack/data/crustaceans/tags/worldgen/biome/spawns_crabs.json
  echo '{"values": ["#minecraft:base_stone_overworld"]}' > $pack/data/crustaceans/tags/$blocks/crab_preferred_ground.json
fi
echo "eula=true" > eula.txt
if [ "$mode" = beach ] || [ "$mode" = rocky ]; then level_type='minecraft\:normal'; else level_type='minecraft\:flat'; fi
cat > server.properties <<PROPS
enable-rcon=true
rcon.port=$RCON_PORT
server-port=$port
rcon.password=checks
online-mode=false
level-type=$level_type
level-seed=crustaceans
generate-structures=false
spawn-protection=0
max-tick-time=-1
sync-chunk-writes=false
difficulty=easy
pause-when-empty-seconds=0
PROPS

"${cmd[@]}" > "$log" 2>&1 < /dev/null &
pid=$!
for _ in $(seq 1 180); do
  grep -q "RCON running on" "$log" && break
  kill -0 $pid 2>/dev/null || break
  sleep 5
done
if ! grep -q "RCON running on" "$log"; then
  echo "The server did not start. End of $log:"; tail -60 "$log"; kill $pid 2>/dev/null; exit 1
fi
sleep 2
python3 -I "$here/checks.py" "$mode" "$era"
status=$?
for _ in $(seq 1 60); do kill -0 $pid 2>/dev/null || break; sleep 2; done
kill $pid 2>/dev/null
echo "-- config:"
cat config/crustaceans*.toml world/serverconfig/crustaceans*.toml 2>/dev/null
echo "-- possible problems in the log:"
grep -n -i -E "error|exception|warn.*crustaceans|failed|couldn't|could not|unknown|missing" "$log" \
    | grep -v -i -E "rcon|keystore|Ambiguity|refmap|No key layers in MapLike" | head -30
exit $status
