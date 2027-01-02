"""Checks Crustaceans on a running dedicated server, over RCON. tools/server_checks/run.sh starts
the server and runs this; to run it on a server of your own, enable RCON on port 25575 with the
password "checks" and use a new world (flat for flat, farm, pinch and wander, normal for beach and rocky).

Usage: python3 -I checks.py <flat|farm|pinch|wander|beach|rocky> <26|1.21.1|1.20.1>

flat:   colours saved as names (and the numbers versions before 1.2.0 saved still loading), buckets
        released by a dispenser (keeping a baby crab a baby, for good after a golden dandelion), hurt and death sounds, sound events in
        the registry, tags, crabs breeding, how many lobsters are blue, the dishes in a crafter (not on
        1.20.1, which has none), and recipes and advancements loading without errors.
farm:   crab pots (what they catch where, what a catch gives, what breaking one drops, hoppers that
        bait and empty them, minecarts with hoppers that empty them, comparators that read them, fish of
        other mods as bait), lobsters
        breeding, staying alive under water and on the magma there, staying in the sea and getting back to
        it, keeping out of trouble with pufferfish and boats and keeping their age in a bucket, crabs that
        leave turtle eggs whole, tridents with Impaling (not on 1.20.1), claws from baby crabs that grow up (and none
        from lobsters, with that option off), and crabs dancing near a jukebox. run.sh makes the pots catch every 3 seconds, and adds a data
        pack that makes deserts count as an ocean from another mod, and beef as a fish.
pinch:  who gets pinched, with pinchOtherMobs on (run.sh writes that config): crabs pinch a mob in
        them unless they are pets, babies or dancing, and lobsters pinch back a mob that hits them from close by.
        Animals that get pinched flee. No claws from growing crabs, with that option off, but one from a growing lobster.
        Also that the mod filled in the options the config file lacked, without touching the rest.
wander: where 20 crabs placed between a strip of sand, a strip of grass and a pool end up, minute by
        minute. WANDER_START=inside starts them on the sand and in the water instead of on the grass.
beach:  crabs that generate with beaches, in a normal world (turtles are counted for comparison).
rocky:  crabs that generate on the rock of stony shores, with a data pack that run.sh adds.

Prints PASS, FAIL and INFO lines and a summary, stops the server at the end, and exits with 1 if a
check failed.
"""

import os
import re
import shutil
import socket
import struct
import sys
import time

PORT = int(os.environ.get("RCON_PORT", "25575"))
PASSWORD = "checks"

if len(sys.argv) != 3 or sys.argv[1] not in ("flat", "farm", "pinch", "wander", "beach", "rocky"):
    sys.exit(__doc__)
mode, era = sys.argv[1], sys.argv[2]
modern_items = era != "1.20.1"   # item components and "execute if items" (1.20.5+)


def packet(request_id, kind, body):
    data = struct.pack('<ii', request_id, kind) + body.encode('utf-8') + b'\x00\x00'
    return struct.pack('<i', len(data)) + data


def read_exact(sock, n):
    buf = b''
    while len(buf) < n:
        chunk = sock.recv(n - len(buf))
        if not chunk:
            raise ConnectionError('closed')
        buf += chunk
    return buf


def read_packet(sock):
    (length,) = struct.unpack('<i', read_exact(sock, 4))
    data = read_exact(sock, length)
    request_id, kind = struct.unpack('<ii', data[:8])
    return request_id, kind, data[8:-2].decode('utf-8', 'replace')


sock = socket.create_connection(('127.0.0.1', PORT), timeout=60)
sock.sendall(packet(1, 3, PASSWORD))
if read_packet(sock)[0] == -1:
    sys.exit('RCON login failed')
counter = [10]
results = {"PASS": 0, "FAIL": 0}


def cmd(line, show=False):
    """Runs a command and returns what it says. It has to say something: Forge for 1.21.1 never answers one
    that doesn't, such as "execute as" with nobody to run as."""
    counter[0] += 1
    sock.sendall(packet(counter[0], 2, line))
    body = read_packet(sock)[2]
    if show:
        print(f"  > {line}\n    {body}")
    return body


def check(name, ok, detail=""):
    status = "PASS" if ok else "FAIL"
    results[status] += 1
    print(f"{status} {name}" + (f"  [{detail}]" if detail else ""), flush=True)


def info(name, detail):
    print(f"INFO {name}  [{detail}]", flush=True)


def count(selector):
    body = cmd(f"execute if entity {selector}")
    m = re.search(r"count: (\d+)", body, re.IGNORECASE)
    return int(m.group(1)) if m else 0


def variant_of(selector):
    body = cmd(f"data get entity {selector} Variant")
    m = re.search(r'entity data: (.+)$', body.strip())
    return m.group(1) if m else body.strip()


def number(body):
    """The number at the end of a "data get" reply (8.0f, -24000...), or None."""
    m = re.search(r"entity data: (-?[\d.]+)[a-zA-Z]?$", body.strip())
    return float(m.group(1)) if m else None


def health(tag):
    return number(cmd(f"data get entity @e[tag={tag},limit=1] Health"))


def position(selector):
    """Where one entity is, as numbers, or None if there is no such entity."""
    pos = re.findall(r"(-?[\d.]+)d", cmd(f"data get entity {selector} Pos"))
    return tuple(float(v) for v in pos) if len(pos) == 3 else None


def items_near(x, y, z, id_, distance=3):
    """How many of an item lie around a spot."""
    total = 0
    for _ in range(40):
        sel = f'@e[type=minecraft:item,x={x},y={y},z={z},distance=..{distance},tag=!counted,limit=1,nbt={{Item:{{id:"{id_}"}}}}]'
        body = cmd(f"data get entity {sel} Item")
        if "entity data:" not in body:
            break
        m = re.search(r"count: (\d+)", body, re.IGNORECASE)
        total += int(m.group(1)) if m else 1
        cmd(f"tag {sel} add counted")
    return total


def log_lines(pattern):
    """Error and warning lines of logs/latest.log (in the server folder) that match the pattern."""
    path = os.path.join("logs", "latest.log")
    if not os.path.exists(path):
        info("log", f"no {path} in {os.getcwd()}")
        return []
    with open(path, errors="replace") as f:
        return [line.strip() for line in f
                if re.search(r"ERROR|WARN", line) and re.search(pattern, line, re.IGNORECASE)]


def item(id_, data=None):
    """An item argument; data is the bucket entity data as SNBT."""
    if data is None:
        return id_
    if modern_items:
        return f"{id_}[minecraft:bucket_entity_data={data}]"
    return f"{id_}{data}"


def flat():
    cmd("forceload add -16 -16 48 48")
    time.sleep(3)

    # Colours: numbers from before 1.2.0 load as their colour, names load, unknown names become red,
    # and every one of them is saved back as a name.
    for tag, entity, x, saved, expected in (
            ("v1", "crab", 0, "2", '"yellow"'),
            ("v2", "crab", 2, '"orange"', '"orange"'),
            ("v3", "crab", 4, '"purple"', '"red"'),
            ("v4", "lobster", 6, "1", '"blue"'),
            ("v5", "lobster", 8, '"BROWN"', '"brown"'),
            ("v6", "crab", 10, "0b", '"red"')):
        cmd(f'summon crustaceans:{entity} {x} -60 0 {{Variant:{saved},NoAI:1b,Tags:["{tag}"]}}')
        got = variant_of(f"@e[tag={tag},limit=1]")
        check(f"{entity} saved with Variant {saved} reads back as {expected}", got == expected, got)

    # Hurt and death sounds: hurting and killing them plays their sound events, which must exist (on
    # 1.20.1 they are looked up then, and a missing one would throw).
    for tag in ("v1", "v4"):
        r = cmd(f"execute as @e[tag={tag},limit=1] run damage @s 1 minecraft:generic")
        health = cmd(f"data get entity @e[tag={tag},limit=1] Health")
        check(f"{tag} hurt by 1", "3.0f" in health, f"{r} / {health}")
        r = cmd(f"kill @e[tag={tag}]")
        check(f"{tag} killed", count(f"@e[tag={tag}]") == 0, r)

    # Buckets: a dispenser releases what is in them, with the colour from the bucket data.
    for z, bucket, data, entity, expected in (
            (6, "crustaceans:crab_bucket", "{Variant:1}", "crab", '"orange"'),
            (10, "crustaceans:lobster_bucket", '{Variant:"brown"}', "lobster", '"brown"'),
            (14, "crustaceans:crab_bucket", '{Variant:"yellow"}', "crab", '"yellow"')):
        cmd(f"setblock 0 -60 {z} minecraft:dispenser[facing=east]")
        r = cmd(f"item replace block 0 -60 {z} container.0 with {item(bucket, data)}")
        cmd(f"setblock 0 -60 {z + 1} minecraft:redstone_block")
        time.sleep(1.5)
        cmd(f"tag @e[type=crustaceans:{entity},x=1.5,y=-60,z={z}.5,distance=..4,tag=!v1,tag=!v2,tag=!v3,tag=!v4,tag=!v5,tag=!v6,tag=!seen,sort=nearest,limit=1] add b{z}")
        sel = f"@e[tag=b{z},limit=1]"
        cmd(f"tag {sel} add seen")
        got = variant_of(sel)
        pos = cmd(f"data get entity {sel} Pos")
        check(f"{bucket} with {data} releases a {expected} {entity}", got == expected, f"{got} / {r} / {pos}")
        fb = cmd(f"data get entity {sel} FromBucket").strip()
        check(f"{entity} from a bucket remembers it", fb.endswith("1b"), fb)
        left = cmd(f"data get block 0 -60 {z} Items")
        check(f"dispenser keeps an empty bucket ({entity})", "minecraft:bucket" in left, left)

    # A bucket keeps a crab's age (1.3.0), so a baby crab comes out a baby.
    cmd("setblock 0 -60 18 minecraft:dispenser[facing=east]")
    baby_bucket = item("crustaceans:crab_bucket", '{Variant:"orange",Age:-24000}')
    cmd(f"item replace block 0 -60 18 container.0 with {baby_bucket}")
    cmd("setblock 0 -60 19 minecraft:redstone_block")
    time.sleep(1.5)
    cmd("tag @e[type=crustaceans:crab,x=1.5,y=-60,z=18.5,distance=..3,tag=!seen,sort=nearest,limit=1] add baby")
    age = number(cmd("data get entity @e[tag=baby,limit=1] Age"))
    check("a crab bucket with Age:-24000 releases a baby crab", age is not None and age < 0, age)

    # On 26.x a golden dandelion keeps a baby from growing up, and buckets keep that (1.6.0). A bucket from
    # before 1.6.0 doesn't say, and holds a baby that grows up.
    if era == "26":
        for z, creature, data, expected in ((24, "crab", "Age:-24000,AgeLocked:1b", "1b"), (28, "lobster", "Age:-24000,AgeLocked:1b", "1b"),
                                            (32, "crab", "Age:-24000", "0b")):
            cmd(f"setblock 0 -60 {z} minecraft:dispenser[facing=east]")
            locked_bucket = item(f"crustaceans:{creature}_bucket", "{" + data + "}")
            cmd(f"item replace block 0 -60 {z} container.0 with {locked_bucket}")
            cmd(f"setblock 0 -60 {z + 1} minecraft:redstone_block")
            time.sleep(1)
            cmd(f"tag @e[type=crustaceans:{creature},x=1.5,y=-60,z={z}.5,distance=..3,tag=!seen,sort=nearest,limit=1] add locked{z}")
            cmd(f"tag @e[tag=locked{z}] add seen")
            got = cmd(f"data get entity @e[tag=locked{z},limit=1] AgeLocked").strip()
            check(f"a {creature} bucket with {data} releases one with AgeLocked:{expected}", got.endswith(expected), got)

    # Breeding (1.3.0): two crabs in love have a baby with the colour of one of them.
    for x in (30, 31):
        cmd(f'summon crustaceans:crab {x} -60 30 {{Variant:"yellow",InLove:600,Tags:["parent"]}}')
    babies = 0
    for _ in range(20):
        time.sleep(1)
        babies = count("@e[type=crustaceans:crab,tag=!parent,x=30,y=-60,z=30,distance=..10]")
        if babies:
            break
    check("two crabs in love have a baby", babies == 1, babies)
    if babies:
        sel = "@e[type=crustaceans:crab,tag=!parent,x=30,y=-60,z=30,distance=..10,limit=1]"
        age = number(cmd(f"data get entity {sel} Age"))
        check("the bred crab is a baby", age is not None and age < 0, age)
        got = variant_of(sel)
        check("the bred crab has its parents' colour", got == '"yellow"', got)
        bred = cmd(f"data get entity {sel} Bred").strip()
        check("the bred crab remembers it was bred", bred.endswith("1b"), bred)

    # Blue lobsters are rare (1.4.0): 2 in 100 by default. 400 of them hold between 1 and 25 blue ones,
    # but for one run in some thousands; before 1.4.0 it was about 133.
    for x in range(-14, 46, 3):
        cmd(f'summon minecraft:armor_stand {x} -60 40 {{Marker:1b,Tags:["nest"]}}')
    before = count("@e[type=crustaceans:lobster]")
    for _ in range(20):
        cmd("execute as @e[tag=nest] at @s run summon crustaceans:lobster ~ ~ ~")
    lobsters = count("@e[type=crustaceans:lobster]") - before
    colours = {c: count(f'@e[type=crustaceans:lobster,x=-16,y=-62,z=36,dx=64,dy=8,dz=8,nbt={{Variant:"{c}"}}]') for c in ("red", "brown", "blue")}
    check("a few lobsters in 400 are blue, the others red or brown",
          lobsters == 400 and 1 <= colours["blue"] <= 25 and min(colours["red"], colours["brown"]) > 140, colours)
    cmd("kill @e[type=crustaceans:lobster]")
    cmd("kill @e[type=minecraft:item]")

    # Dishes (1.4.0), made by a crafter. On 26.x a blue egg does as well as a brown or white one.
    if modern_items:
        egg = "minecraft:egg" if era == "1.21.1" else "minecraft:blue_egg"
        for z, dish, ingredients in (
                (30, "crab_cakes", ("crustaceans:cooked_crab", "minecraft:bread", egg)),
                (34, "lobster_stew", ("crustaceans:cooked_lobster", "minecraft:baked_potato", "minecraft:carrot", "minecraft:bowl"))):
            cmd(f"setblock -8 -60 {z} minecraft:crafter")
            for slot, it in enumerate(ingredients):
                cmd(f"item replace block -8 -60 {z} container.{slot} with {it}")
            cmd(f"setblock -8 -59 {z} minecraft:redstone_block")
            time.sleep(1.5)
            made = count(f'@e[type=minecraft:item,nbt={{Item:{{id:"crustaceans:{dish}"}}}}]')
            check(f"a crafter makes {dish}", made == 1, made)
    else:
        info("dishes", "1.20.1 has no crafter; the recipes are checked by the log")

    # Recipes, advancements (1.3.0) and other data load without errors.
    problems = log_lines(r"crustaceans:|advancement.*crustaceans|crustaceans.*advancement")
    problems = [line for line in problems if "No data fixer registered" not in line]
    check("crustaceans data loads without errors", not problems, " | ".join(problems[:3]))

    # Sound events: an instrument naming a sound must find it in the registry.
    sounds = ["entity.crab.hurt", "entity.crab.death", "entity.crab.step", "entity.crab.pinch", "entity.crab.ambient",
              "entity.lobster.hurt", "entity.lobster.death", "entity.lobster.step", "entity.lobster.pinch", "entity.lobster.ambient",
              "item.bucket.fill_crab", "item.bucket.fill_lobster",
              "block.crab_pot.bait", "block.crab_pot.catch", "block.crab_pot.collect"]
    if modern_items:
        cmd("setblock 4 -60 20 minecraft:chest")

        def horn(sound, slot):
            if era == "1.21.1":
                inst = f'{{sound_event:"{sound}",use_duration:20,range:16f}}'
            else:
                inst = f'{{sound_event:"{sound}",use_duration:1.0f,range:16.0f,description:"x"}}'
            return cmd(f"item replace block 4 -60 20 container.{slot} with minecraft:goat_horn[minecraft:instrument={inst}]")
        for i, s in enumerate(sounds):
            r = horn(f"crustaceans:{s}", i)
            check(f"sound event crustaceans:{s} is registered", r.startswith("Replaced"), r)
        r = horn("crustaceans:no_such_sound", 20)
        check("control: an unknown sound is refused", not r.startswith("Replaced"), r)
    else:
        info("sound events", "not checkable over RCON on 1.20.1; see the registry dump in the log")

    # Tags.
    cmd("setblock 6 -61 24 minecraft:sand")
    r = cmd("execute if block 6 -61 24 #crustaceans:crab_preferred_ground")
    check("sand is crab_preferred_ground", "passed" in r, r)
    cmd("setblock 6 -61 25 minecraft:grass_block")
    r = cmd("execute if block 6 -61 25 #crustaceans:crab_preferred_ground")
    check("grass is not crab_preferred_ground", "passed" not in r, r)
    r = cmd("execute if block 6 -61 24 #crustaceans:crabs_spawnable_on")
    check("crabs can spawn on sand", "passed" in r, r)
    r = cmd("execute if block 6 -61 25 #crustaceans:crabs_spawnable_on")
    check("crabs cannot spawn on grass", "passed" not in r, r)
    if modern_items:
        cmd("setblock 8 -60 24 minecraft:chest")
        for slot, it in enumerate(("crustaceans:crab", "crustaceans:cooked_lobster", "crustaceans:crab_bucket", "minecraft:seagrass", "minecraft:wheat",
                                   "crustaceans:crab_cakes", "crustaceans:lobster_stew", "minecraft:cod")):
            cmd(f"item replace block 8 -60 24 container.{slot} with {it}")
        for slot, tag, want in ((0, "#c:foods/raw_fish", True), (0, "#c:foods/safe_raw_fish", True), (0, "#c:foods", True), (1, "#c:foods/cooked_fish", True),
                                (2, "#c:buckets/entity_water", True), (2, "#c:buckets", True),
                                (3, "#crustaceans:crab_food", True), (3, "#crustaceans:lobster_food", True),
                                (4, "#crustaceans:crab_food", False),
                                (0, "#minecraft:cat_food", True), (0, "#minecraft:ocelot_food", True), (0, "#minecraft:fishes", True),
                                (1, "#minecraft:cat_food", False), (1, "#minecraft:fishes", True),
                                (5, "#c:foods", True), (6, "#c:foods/soup", True),
                                (7, "#crustaceans:crab_pot_bait", True), (0, "#crustaceans:crab_pot_bait", False)):
            r = cmd(f"execute if items block 8 -60 24 container.{slot} {tag}")
            check(f"slot {slot} {'in' if want else 'not in'} {tag}", ("passed" in r) == want, r)
    else:
        info("item tags", "no 'execute if items' on 1.20.1; tag files are checked by the log")


def farm():
    """What 1.5.0 to 1.7.0 added. The config from run.sh has the pots catch something every 1.5 to 4.5 seconds,
    and growing lobsters keep their claws."""
    cmd("forceload add -16 -16 80 80")
    cmd("forceload add 96 0 143 47")
    time.sleep(3)

    # Lobsters stay in the sea (1.6.1). Ten in a pond one block deep, which they can walk out of, and
    # eight on the grass next to it, which have to find their way in.
    cmd("fill 100 -61 10 111 -61 21 minecraft:water")
    strollers = {"sea": [(102.5 + 1.5 * (i % 5), -61, 13.5 + 4 * (i // 5)) for i in range(10)],
                 "land": [(x, -60, 11.5 + 3 * i) for x in (97.5, 114.5) for i in range(4)]}
    for tag, spots in strollers.items():
        for i, (x, y, z) in enumerate(spots):
            cmd(f'summon crustaceans:lobster {x} {y} {z} {{PersistenceRequired:1b,Tags:["stroller","{tag}{i}"]}}')

    # Puffed up pufferfish sting what they touch, but not lobsters or crabs (1.6.1, not on 1.20.1).
    stung = {"cow": 10, "crab": 4, "lobster": 4}
    for i, mob in enumerate(stung):
        x = 124 + 4 * i
        cmd(f"setblock {x} -61 4 minecraft:water")
        cmd(f"summon minecraft:pufferfish {x}.5 -61 4.5 {{NoAI:1b,PuffState:2,PersistenceRequired:1b}}")
        cmd(f'summon {"minecraft" if mob == "cow" else "crustaceans"}:{mob} {x}.5 -61 4.5 {{NoAI:1b,PersistenceRequired:1b,Tags:["puff_{mob}"]}}')

    # Turtle eggs (1.6.2): crabs dropped into pens as wide as an egg, and a cow to show that eggs do break.
    # Magma under water (1.6.2): lobsters and a crab in pens on it, and a zombie that does burn its feet. On
    # dry magma lobsters burn as well.
    cmd("fill 99 -60 31 117 -57 33 minecraft:glass")
    cmd("fill 99 -61 35 113 -57 37 minecraft:glass")
    for i in range(9):
        x = 100 + 2 * i
        cmd(f"fill {x} -60 32 {x} -57 32 minecraft:air")
        cmd(f"setblock {x} -60 32 minecraft:turtle_egg")
        cmd(f"summon {'minecraft:cow' if i == 8 else 'crustaceans:crab'} {x}.5 {-59.5 if i == 8 else -58} 32.5 {{PersistenceRequired:1b}}")
    feet = {"lobster0": 4, "lobster1": 4, "lobster2": 4, "lobster3": 4, "crab": 4, "zombie": 20, "dry_lobster": 4}
    for i, tag in enumerate(feet):
        x = 100 + 2 * i
        cmd(f"setblock {x} -61 36 minecraft:magma_block")
        cmd(f"fill {x} -60 36 {x} -58 36 minecraft:{'air' if tag.startswith('dry') else 'water'}")
        mob = "minecraft:zombie" if tag == "zombie" else "crustaceans:crab" if tag == "crab" else "crustaceans:lobster"
        cmd(f'summon {mob} {x}.5 -60 36.5 {{PersistenceRequired:1b,Tags:["feet_{tag}"]}}')

    # The oceans of other mods (1.6.1): the data pack from run.sh puts deserts in the loaders' ocean tag.
    cmd("fillbiome 128 -64 32 143 -50 47 minecraft:desert")
    cmd("setblock 136 -60 40 crustaceans:crab_pot[contents=bait,waterlogged=true]")

    # Crab pots: baited ones under water catch, lobsters in the sea and crabs elsewhere.
    cmd("fillbiome 32 -64 0 47 -50 15 minecraft:ocean")
    pots = {"plains": (0, "bait", "true", "crab"), "ocean": (36, "bait", "true", "lobster"),
            "dry": (4, "bait", "false", "bait"), "no bait": (8, "empty", "true", "empty")}
    for x, contents, water, _ in pots.values():
        cmd(f"setblock {x} -60 4 crustaceans:crab_pot[contents={contents},waterlogged={water}]")

    # Hoppers (1.6.0). One over a pot baits it and one under it gets the catch: three cod, three catches.
    def hopper(x, y, items, enabled="true"):
        cmd(f"setblock {x} {y} 10 minecraft:hopper[facing=down,enabled={enabled}]")
        for slot, it in enumerate(items):
            cmd(f"item replace block {x} {y} 10 container.{slot} with {it}")

    def holds(x, y, z=10):
        """What a hopper holds: how many of each item."""
        return stacks(cmd(f"data get block {x} {y} {z} Items"))

    def stacks(body):
        got = {}
        for stack in re.findall(r"\{[^{}]*\}", body):
            id_, n = re.search(r'id: "(?:minecraft:|crustaceans:)?(\w+)"', stack), re.search(r"count: (\d+)", stack, re.IGNORECASE)
            if id_:
                got[id_.group(1)] = got.get(id_.group(1), 0) + (int(n.group(1)) if n else 1)
        return got

    def pot_holds(x, y=-59, z=10):
        return next((c for c in ("empty", "bait", "crab", "lobster") if "passed" in cmd(f"execute if block {x} {y} {z} crustaceans:crab_pot[contents={c}]")), None)

    hopper(0, -60, [])
    cmd("setblock 0 -59 10 crustaceans:crab_pot[waterlogged=true]")
    hopper(0, -58, ["minecraft:cod 3"])
    # Only bait goes in, and the bait doesn't come out again underneath.
    cmd("setblock 4 -59 10 crustaceans:crab_pot[waterlogged=true]")
    hopper(4, -58, ["minecraft:wheat 3"])
    hopper(8, -60, [])
    cmd("setblock 8 -59 10 crustaceans:crab_pot")
    hopper(8, -58, ["minecraft:cod 3"])
    # From the side works as well.
    cmd("setblock 53 -60 10 crustaceans:crab_pot")
    cmd("setblock 52 -60 10 minecraft:hopper[facing=east]")
    cmd("item replace block 52 -60 10 container.0 with minecraft:rotten_flesh 3")
    # A pot keeps its catch while the hopper is full, or locked by redstone.
    hopper(12, -60, ["minecraft:dirt 64"] * 5)
    cmd("setblock 12 -59 10 crustaceans:crab_pot[contents=crab]")
    cmd("setblock 17 -60 10 minecraft:redstone_block")
    hopper(16, -60, [], "false")
    cmd("setblock 16 -59 10 crustaceans:crab_pot[contents=lobster]")
    # A hopper that is put there later gets the catch too.
    cmd("setblock 20 -59 10 crustaceans:crab_pot[contents=lobster]")
    hopper(20, -60, [])

    # The fish of other mods (1.6.4): the data pack from run.sh puts beef in their shared tag for raw fish. Crab
    # is in there as well, but is no bait.
    def bait_hopper(x, id_):
        cmd(f"setblock {x} -59 10 crustaceans:crab_pot")
        hopper(x, -58, [f"{id_} 3"])

    for x, id_ in ((64, "minecraft:beef"), (68, "crustaceans:crab"), (72, "minecraft:pufferfish")):
        bait_hopper(x, id_)
    if not modern_items:
        # Without "execute if items", two recipes of that data pack tell whether the tags have crab and lobster in them.
        for x, id_ in ((0, "crustaceans:crab"), (3, "crustaceans:cooked_lobster")):
            cmd(f"setblock {x} -60 54 minecraft:blast_furnace")
            cmd(f"item replace block {x} -60 54 container.0 with {id_}")
            cmd(f"item replace block {x} -60 54 container.1 with minecraft:coal")

    # Minecarts with hoppers (1.6.4), up in the air where no one bumps into them. Three that stand under a pot:
    # an empty one, one that is locked and one that is full. And four that pass a pot at full speed, once: they
    # drop off the end of the rails.
    count_key, stack_count = ("count", "64") if modern_items else ("Count", "64b")
    dirt = ",".join(f'{{Slot:{slot}b,id:"minecraft:dirt",{count_key}:{stack_count}}}' for slot in range(5))
    cmd("fill 0 -51 78 6 -51 78 minecraft:stone")
    for x, tag, contents, data in ((0, "cart_open", "crab", ""), (3, "cart_locked", "lobster", "Enabled:0b,"), (6, "cart_full", "crab", f"Items:[{dirt}],")):
        cmd(f"setblock {x} -50 78 minecraft:rail")
        cmd(f'summon minecraft:hopper_minecart {x}.5 -49.9375 78.5 {{{data}Tags:["{tag}"]}}')
        cmd(f"setblock {x} -49 78 crustaceans:crab_pot[contents={contents}]")
    lanes = (68, 70, 72, 74)
    for z in lanes:
        cmd(f"fill 0 -51 {z} 12 -51 {z} minecraft:redstone_block")
        cmd(f"fill 0 -50 {z} 12 -50 {z} minecraft:powered_rail[shape=east_west,powered=true]")
        cmd(f"setblock 8 -49 {z} crustaceans:crab_pot[contents=lobster]")
        cmd(f'summon minecraft:hopper_minecart 0.5 -49.9375 {z}.5 {{Motion:[0.4d,0d,0d],Tags:["lane{z}"]}}')

    # Comparators (1.6.0): 0 for an empty pot, 1 for bait, 15 for a catch.
    comparators = {"empty": 0, "bait": 1, "crab": 15, "lobster": 15}
    for i, contents in enumerate(comparators):
        cmd(f"setblock {25 + 3 * i} -60 10 minecraft:comparator[facing=west]")
        cmd(f"setblock {24 + 3 * i} -60 10 crustaceans:crab_pot[contents={contents}]")
    # And one that has to notice a catch, through a wall that keeps the pot's water in.
    cmd("fill 47 -60 29 49 -60 31 minecraft:stone")
    cmd("setblock 50 -60 30 minecraft:comparator[facing=west]")
    cmd("setblock 48 -60 30 crustaceans:crab_pot[contents=bait,waterlogged=true]")

    # Lobsters in love, at the bottom of a pool: two blue ones, so the baby is blue.
    cmd("fill 0 -61 20 8 -61 28 minecraft:sand")
    cmd("fill 0 -60 20 8 -58 28 minecraft:glass")
    cmd("fill 1 -60 21 7 -58 27 minecraft:water")
    for x in (3.5, 4.5):
        cmd(f'summon crustaceans:lobster {x} -60 24.5 {{Variant:"blue",InLove:600,Tags:["parent"]}}')
    # Under water next to them, a lobster and a cow that can't come up for air. Drowning starts after 15 seconds.
    for mob, tag, x in (("crustaceans:lobster", "diver", 1.5), ("minecraft:cow", "drowner", 6.5)):
        cmd(f'summon {mob} {x} -60 26.5 {{NoAI:1b,PersistenceRequired:1b,Tags:["{tag}"]}}')

    # A lobster bucket keeps the age.
    cmd("setblock 20 -60 4 minecraft:dispenser[facing=east]")
    baby_bucket = item("crustaceans:lobster_bucket", '{Variant:"blue",Age:-24000}')
    cmd(f"item replace block 20 -60 4 container.0 with {baby_bucket}")
    cmd("setblock 20 -60 5 minecraft:redstone_block")

    # A baby crab one second from growing up, and one that has a long way to go.
    cmd('summon crustaceans:crab 60 -60 4 {NoAI:1b,Age:-20,Tags:["teen"]}')
    cmd('summon crustaceans:crab 68 -60 4 {NoAI:1b,Age:-24000,Tags:["baby"]}')
    # And a baby lobster one second from growing up, with growingLobstersDropClaws (1.7.0) off.
    cmd('summon crustaceans:lobster 76 -60 4 {NoAI:1b,Age:-20,PersistenceRequired:1b,Tags:["teen_lobster"]}')

    # Crabs around a jukebox, and others too far away to hear it.
    for x, tag in ((10.5, "near"), (60.5, "far")):
        for dx, dz in ((-3, -3), (-3, 3), (3, -3), (3, 3), (0, 4), (0, -4), (4, 0), (-4, 0)):
            cmd(f'summon crustaceans:crab {x + dx} -60 {60.5 + dz} {{Tags:["{tag}"]}}')
    cmd("setblock 10 -60 60 minecraft:jukebox")
    cmd("item replace block 10 -60 60 container.0 with minecraft:music_disc_cat")
    time.sleep(2)
    # Know it again later: it walks off.
    cmd("tag @e[type=crustaceans:lobster,x=21.5,y=-60,z=4.5,distance=..4,sort=nearest,limit=1] add released")

    crabs = {tag: [f"@e[tag={tag}{i},limit=1]" for i in range(8)] for tag in ("near", "far")}
    for tag in crabs:
        for i in range(8):
            cmd(f"tag @e[tag={tag},tag=!idx,limit=1] add {tag}{i}")
            cmd(f"tag @e[tag={tag}{i}] add idx")

    def watch(seconds):
        """How many near and far crabs change place in that time. A harmless hit now and then keeps them strolling with no player around."""
        before = {tag: [position(sel) for sel in sels] for tag, sels in crabs.items()}
        for _ in range(seconds // 4):
            cmd("execute as @e[tag=idx] run damage @s 0 minecraft:generic")
            cmd("execute as @e[tag=stroller] run damage @s 0 minecraft:generic")
            time.sleep(4)
        after = {tag: [position(sel) for sel in sels] for tag, sels in crabs.items()}
        return {tag: sum(a is not None and b is not None and max(abs(p - q) for p, q in zip(a, b)) > 0.05
                         for a, b in zip(before[tag], after[tag])) for tag in crabs}

    playing = watch(16)
    check("crabs near a playing jukebox dance on the spot, others wander", playing["near"] == 0 and playing["far"] >= 4, playing)
    # Taking the disc out with a command does not stop the music on 1.20.1, so break the jukebox there.
    cmd("item replace block 10 -60 60 container.0 with minecraft:air" if modern_items else "setblock 10 -60 60 minecraft:air")
    stopped = watch(16)
    check("they wander again when the music stops", stopped["near"] >= 4, stopped)

    # The lobsters had those 32 seconds as well.
    in_water = {tag: sum("passed" in cmd(f"execute at @e[tag={tag}{i},limit=1] if block ~ ~ ~ minecraft:water") for i in range(len(spots)))
                for tag, spots in strollers.items()}
    check("lobsters stay in the water", in_water["sea"] == 10, in_water)
    check("lobsters on land walk back into the water", in_water["land"] == 8, in_water)
    ends = [position(f"@e[tag=sea{i},limit=1]") for i in range(10)]
    moved = sum(end is not None and max(abs(a - b) for a, b in zip(end, start)) > 0.5 for end, start in zip(ends, strollers["sea"]))
    check("lobsters in the water still wander", moved >= 6, moved)

    # More than 30 seconds on an egg break it, but for one time in some hundreds.
    eggs = ["passed" in cmd(f"execute if block {100 + 2 * i} -60 32 minecraft:turtle_egg") for i in range(9)]
    check("crabs don't break the turtle eggs they walk on, a cow does", eggs == [True] * 8 + [False], eggs)
    left = {tag: health(f"feet_{tag}") for tag in feet}
    unhurt = [tag for tag in feet if left[tag] == feet[tag]]
    check("magma under water hurts a zombie, but no lobster or crab, and dry magma hurts a lobster",
          unhurt == ["lobster0", "lobster1", "lobster2", "lobster3", "crab"], left)

    left = {mob: health(f"puff_{mob}") for mob in stung}
    if era == "1.20.1":
        info("pufferfish", f"lobsters and crabs can't be exempted on 1.20.1: health {left}")
    else:
        check("a pufferfish stings a cow, but no crab or lobster",
              (left["cow"] is None or left["cow"] < 10) and (left["crab"], left["lobster"]) == (4, 4), left)

    # Well over 4.5 seconds later: the pots.
    for name, (x, _, water, expected) in pots.items():
        got = [c for c in ("empty", "bait", "crab", "lobster")
               if "passed" in cmd(f"execute if block {x} -60 4 crustaceans:crab_pot[contents={c},waterlogged={water}]")]
        check(f"crab pot ({name}) holds {expected}", got == [expected], got)

    got = pot_holds(136, -60, 40)
    check("a pot in an ocean from another mod holds a lobster", got == "lobster", got)

    def comparator(x, z):
        return number(cmd(f"data get block {x} -60 {z} OutputSignal").replace("block data:", "entity data:"))

    got = {contents: comparator(25 + 3 * i, 10) for i, contents in enumerate(comparators)}
    check("comparators read 0 from an empty pot, 1 from a baited one and 15 from a catch", got == comparators, got)
    got = comparator(50, 30)
    check("a comparator notices that a pot caught something", got == 15, str(got))
    cmd("setblock 48 -60 30 minecraft:air destroy")
    time.sleep(0.5)
    got = comparator(50, 30)
    check("a comparator notices through a wall that a pot is gone", got == 0, str(got))

    # Hoppers.
    top, pot, bottom = holds(0, -58), pot_holds(0), holds(0, -60)
    check("a hopper baits a pot, and the one underneath gets three catches from three cod",
          (top, pot) == ({}, "empty") and 3 <= bottom.get("crab", 0) <= 6 and set(bottom) <= {"crab", "claw"}, f"{top}, {pot}, {bottom}")
    top, pot = holds(4, -58), pot_holds(4)
    check("a hopper doesn't put wheat in a pot", (top, pot) == ({"wheat": 3}, "empty"), f"{top}, {pot}")
    top, pot, bottom = holds(8, -58), pot_holds(8), holds(8, -60)
    check("one bait goes into a dry pot and stays there", (top, pot, bottom) == ({"cod": 2}, "bait", {}), f"{top}, {pot}, {bottom}")
    side, pot = holds(52, -60), pot_holds(53, -60)
    check("a hopper baits a pot from the side", (side, pot) == ({"rotten_flesh": 2}, "bait"), f"{side}, {pot}")
    pot, bottom = pot_holds(12), holds(12, -60)
    check("a pot over a full hopper keeps its catch", (pot, bottom) == ("crab", {"dirt": 320}), f"{pot}, {bottom}")
    pot, bottom = pot_holds(16), holds(16, -60)
    check("a pot over a locked hopper keeps its catch", (pot, bottom) == ("lobster", {}), f"{pot}, {bottom}")
    pot, bottom = pot_holds(20), holds(20, -60)
    check("a hopper put under a pot with a catch gets it", pot == "empty" and 1 <= bottom.get("lobster", 0) <= 2, f"{pot}, {bottom}")
    # The fish of other mods, and the minecarts.
    top, pot = holds(64, -58), pot_holds(64)
    check("a fish from another mod is bait", (top, pot) == ({"beef": 2}, "bait"), f"{top}, {pot}")
    for x, id_ in ((68, "crab"), (72, "pufferfish")):
        top, pot = holds(x, -58), pot_holds(x)
        check(f"{id_} is no bait", (top, pot) == ({id_: 3}, "empty"), f"{top}, {pot}")
    if not modern_items:
        got = [holds(x, -60, 54) for x in (0, 3)]
        check("crab and cooked lobster count as fish for other mods", ["diamond" in got[0], "emerald" in got[1]] == [True, True], got)

    def cart_holds(tag):
        return stacks(cmd(f"data get entity @e[tag={tag},limit=1] Items"))

    pot, cart = pot_holds(0, -49, 78), cart_holds("cart_open")
    check("a minecart with hopper under a pot gets the catch", pot == "empty" and 1 <= cart.get("crab", 0) <= 2, f"{pot}, {cart}")
    pot, cart = pot_holds(3, -49, 78), cart_holds("cart_locked")
    check("a pot over a locked minecart with hopper keeps its catch", (pot, cart) == ("lobster", {}), f"{pot}, {cart}")
    pot, cart = pot_holds(6, -49, 78), cart_holds("cart_full")
    check("a pot over a full minecart with hopper keeps its catch", (pot, cart) == ("crab", {"dirt": 320}), f"{pot}, {cart}")
    cmd("data merge entity @e[tag=cart_locked,limit=1] {Enabled:1b}")
    time.sleep(1)
    pot, cart = pot_holds(3, -49, 78), cart_holds("cart_locked")
    check("the minecart gets the catch once it is unlocked", pot == "empty" and 1 <= cart.get("lobster", 0) <= 2, f"{pot}, {cart}")
    got = {z: (pot_holds(8, -49, z), cart_holds(f"lane{z}"), position(f"@e[tag=lane{z},limit=1]")) for z in lanes}
    check("minecarts with hoppers that pass a pot at full speed get the catch",
          all(pot == "empty" and 1 <= cart.get("lobster", 0) <= 2 and pos and pos[0] > 9 for pot, cart, pos in got.values()), got)

    # New bait after a catch the hopper had no room for: a catch takes at least 1.5 seconds again.
    cmd("setblock 12 -59 10 crustaceans:crab_pot[contents=bait,waterlogged=true]")
    time.sleep(0.8)
    pot = pot_holds(12)
    check("new bait in a pot over a full hopper starts a new wait", pot == "bait", pot)
    cmd("item replace block 12 -60 10 container.0 with minecraft:air")
    cmd("item replace block 12 -60 10 container.1 with minecraft:air")
    cmd("setblock 17 -60 10 minecraft:air")
    time.sleep(6)
    pot, bottom = pot_holds(12), holds(12, -60)
    check("the hopper gets the catch once it has room", pot == "empty" and 1 <= bottom.get("crab", 0) <= 2, f"{pot}, {bottom}")
    pot, bottom = pot_holds(16), holds(16, -60)
    check("the hopper gets the catch once it is unlocked", pot == "empty" and 1 <= bottom.get("lobster", 0) <= 2, f"{pot}, {bottom}")

    r = cmd("execute if block 0 -60 4 #minecraft:mineable/axe")
    check("axes are the tool for crab pots", "passed" in r, r)
    # Breaking a pot drops it and the catch, but not bait.
    for name, (x, _, _, expected) in pots.items():
        cmd(f"setblock {x} -60 4 minecraft:air destroy")
        time.sleep(0.3)
        got = {i: items_near(x, -60, 4, f"crustaceans:{i}") for i in ("crab_pot", "crab", "lobster")}
        want = {i: 1 <= n <= 2 if i == expected else n == (i == "crab_pot") for i, n in got.items()}
        check(f"breaking the pot ({name}) drops it" + (" and the catch" if expected in got else " alone"), all(want.values()), got)

    # What 100 catches give: one or two crabs or lobsters each, and about 10 claws.
    for x in range(10):
        cmd(f'summon minecraft:armor_stand {x} -60 40 {{Marker:1b,Tags:["roll"]}}')
    for z, creature in ((44, "crab"), (46, "lobster")):
        cmd(f"setblock 0 -60 {z} minecraft:chest")
        for _ in range(10):
            cmd(f"execute as @e[tag=roll] run loot insert 0 -60 {z} loot crustaceans:gameplay/crab_pot/{creature}")
        body = cmd(f"data get block 0 -60 {z} Items")
        got = {"claw": 0, creature: 0}
        for stack in re.findall(r"\{[^{}]*\}", body):
            id_ = re.search(r'id: "crustaceans:(\w+)"', stack)
            n = re.search(r"count: (\d+)", stack, re.IGNORECASE)
            if id_:
                got[id_.group(1)] = got.get(id_.group(1), 0) + (int(n.group(1)) if n else 1)
        check(f"100 {creature} catches give 100 to 200 of them and a few claws",
              110 <= got[creature] <= 190 and 1 <= got["claw"] <= 30 and len(got) == 2, got)
    if modern_items:
        cmd("setblock 0 -60 50 minecraft:crafter")
        for slot in range(9):
            it = "minecraft:iron_ingot" if slot == 4 else "minecraft:string" if slot % 2 else "minecraft:stick"
            cmd(f"item replace block 0 -60 50 container.{slot} with {it}")
        cmd("setblock 0 -59 50 minecraft:redstone_block")
        time.sleep(1.5)
        # About 3 crafters in 100 throw it further than 4 blocks.
        made = items_near(0, -60, 50, "crustaceans:crab_pot", 6)
        check("a crafter makes a crab pot", made == 1, made)

    # Claws from growing crabs.
    age = number(cmd("data get entity @e[tag=teen,limit=1] Age"))
    claws = items_near(60, -60, 4, "crustaceans:claw")
    check("a baby crab that grew up left one claw", age is not None and age >= 0 and claws == 1, f"age {age}, claws {claws}")
    claws = items_near(68, -60, 4, "crustaceans:claw")
    check("a baby crab that is still a baby left none", claws == 0, claws)
    age, claws = number(cmd("data get entity @e[tag=teen_lobster,limit=1] Age")), items_near(76, -60, 4, "crustaceans:claw")
    check("no claw from a growing lobster with that option off", age is not None and age >= 0 and claws == 0, f"age {age}, claws {claws}")

    # The lobsters. The one from the bucket may have walked over to the pool.
    babies = "@e[type=crustaceans:lobster,tag=!parent,tag=!diver,tag=!released,x=4.5,y=-60,z=24.5,distance=..8]"
    n = count(babies)
    check("two lobsters in love have a baby", n == 1, n)
    if n:
        one = babies[:-1] + ",limit=1]"
        age = number(cmd(f"data get entity {one} Age"))
        check("the lobster they had is a baby", age is not None and age < 0, age)
        got = variant_of(one)
        check("the baby lobster has its parents' colour", got == '"blue"', got)
        stays = [cmd(f"data get entity {sel} PersistenceRequired").strip()[-2:] for sel in (one, "@e[tag=parent,limit=1]")]
        check("the baby lobster and its parents don't despawn", stays == ["1b", "1b"], stays)
    age = number(cmd("data get entity @e[tag=released,limit=1] Age"))
    check("a lobster bucket with Age:-24000 releases a baby lobster", age is not None and age < 0,
          f"age {age}, now at {position('@e[tag=released,limit=1]')}")
    cmd('summon crustaceans:lobster 30 -60 30 {NoAI:1b,Tags:["grown"]}')
    age = number(cmd("data get entity @e[tag=grown,limit=1] Age"))
    check("a lobster saved without an age is grown up", age == 0, age)
    lobster, cow = health("diver"), health("drowner")
    check("a lobster does not drown, a cow does", lobster == 4 and (cow is None or cow < 10), f"lobster {lobster}, cow {cow}")
    # Boats pick up land animals that touch them, but not lobsters (nor vanilla's water animals). Since 1.6.3 on 26.x.
    boat = "oak_boat" if era == "26" else "boat"
    for x, mob in ((40, "crustaceans:lobster"), (50, "crustaceans:crab")):
        cmd(f'summon minecraft:{boat} {x} -60 60 {{Tags:["boat{x}"]}}')
        cmd(f"summon {mob} {x} -60 60.5 {{NoAI:1b}}")
    time.sleep(2)
    riders = [cmd(f"data get entity @e[tag=boat{x},limit=1] Passengers") for x in (40, 50)]
    check("a boat does not pick up a lobster, but does a crab",
          ["lobster" in riders[0], "crustaceans:crab" in riders[1]] == [False, True], " / ".join(r[:120] for r in riders))
    # Impaling V adds 12.5 to the 8 damage of a trident, on crabs and lobsters as on fish (1.6.3, not on 1.20.1).
    if modern_items:
        max_health = "minecraft:max_health" if era == "26" else "minecraft:generic.max_health"
        impaling = '"minecraft:impaling":5' if era == "26" else 'levels:{"minecraft:impaling":5}'
        targets = {"crustaceans:crab": 79.5, "crustaceans:lobster": 79.5, "minecraft:cow": 92}
        for i, mob in enumerate(targets):
            cmd(f'summon {mob} {60 + 4 * i}.5 -60 30.5 {{NoAI:1b,Health:100f,attributes:[{{id:"{max_health}",base:100d}}],Tags:["speared{i}"]}}')
            cmd(f'summon minecraft:trident {60 + 4 * i}.5 -57.5 30.5 {{Motion:[0d,-1d,0d],item:{{id:"minecraft:trident",count:1,components:{{"minecraft:enchantments":{{{impaling}}}}}}}}}')
        time.sleep(1.5)
        left = {mob: health(f"speared{i}") for i, mob in enumerate(targets)}
        check("Impaling works on crabs and lobsters, not on a cow", left == targets, left)
    else:
        info("Impaling", "goes by the mob type on 1.20.1, which is arthropod for crabs and lobsters")

    # A data pack with a list of its own for bait, without cod: then the fish of other mods is no bait either.
    tags = os.path.join("world", "datapacks", "other_bait", "data", "crustaceans", "tags", "item" if modern_items else "items")
    os.makedirs(tags)
    shutil.copy(os.path.join("world", "datapacks", "other_mods", "pack.mcmeta"), os.path.join("world", "datapacks", "other_bait"))
    with open(os.path.join(tags, "crab_pot_bait.json"), "w", encoding="utf-8") as f:
        f.write('{"replace": true, "values": ["minecraft:wheat"]}')
    cmd("reload")
    time.sleep(8)
    for x, id_ in ((64, "minecraft:beef"), (68, "minecraft:wheat")):
        cmd(f"setblock {x} -59 10 minecraft:air")
        bait_hopper(x, id_)
    time.sleep(1.5)
    got = {id_: (holds(x, -58), pot_holds(x)) for x, id_ in ((64, "beef"), (68, "wheat"))}
    check("a data pack that replaces the bait keeps the fish of other mods out", got == {"beef": ({"beef": 3}, "empty"), "wheat": ({"wheat": 2}, "bait")}, got)


def pinch():
    """Needs pinchOtherMobs = true in the config; run.sh writes it for this mode. No player is online,
    so mobs stand in for players: cows that do not move (NoAI), and crabs and lobsters that do not
    either. Sneaking past crabs needs a real player and is not checked here."""
    cmd("forceload add -16 -16 48 48")
    time.sleep(3)
    # A crab pinches a mob that stands in it, every half second while it stays. A golem (100 health)
    # outlives that even if a slow server has to catch up on ticks.
    cmd('summon minecraft:iron_golem 0.5 -60 0.5 {NoAI:1b,Tags:["c1"]}')
    cmd('summon crustaceans:crab 0.5 -60 0.5 {NoAI:1b,Tags:["k1"]}')
    # A crab released from a bucket counts as a pet and leaves it alone (petCrabsPinch is off).
    cmd('summon minecraft:cow 4.5 -60 0.5 {NoAI:1b,Tags:["c2"]}')
    cmd('summon crustaceans:crab 4.5 -60 0.5 {NoAI:1b,FromBucket:1b,Tags:["k2"]}')
    # So does a baby crab.
    cmd('summon minecraft:cow 8.5 -60 0.5 {NoAI:1b,Tags:["c3"]}')
    cmd('summon crustaceans:crab 8.5 -60 0.5 {NoAI:1b,Age:-24000,Tags:["k3"]}')
    # And a crab that was bred (1.4.0), once it has grown up.
    cmd('summon minecraft:cow 12.5 -60 0.5 {NoAI:1b,Tags:["c7"]}')
    cmd('summon crustaceans:crab 12.5 -60 0.5 {NoAI:1b,Bred:1b,Tags:["k7"]}')
    time.sleep(1.5)
    h = health("c1")
    check("a crab pinches a mob standing in it", h is not None and h < 100, h)
    h = health("c2")
    check("a crab from a bucket does not pinch", h == 10, h)
    h = health("c3")
    check("a baby crab does not pinch", h == 10, h)
    h = health("c7")
    check("a crab that was bred does not pinch", h == 10, h)

    # A lobster pinches back (1.3.0) a mob that hits it from close by: one pinch per hit.
    cmd('summon minecraft:cow 0.5 -60 10.5 {NoAI:1b,Tags:["c4"]}')
    cmd('summon crustaceans:lobster 1.5 -60 10.5 {NoAI:1b,Tags:["l4"]}')
    r = cmd("damage @e[tag=l4,limit=1] 1 minecraft:mob_attack by @e[tag=c4,limit=1]")
    time.sleep(0.5)
    h = health("c4")
    check("a lobster hit from 1 block away pinches back", h == 8, f"{h} / {r}")
    h = health("l4")
    check("the lobster took the hit", h == 3, h)
    # Baby lobsters (1.5.0) don't.
    cmd('summon minecraft:cow 8.5 -60 10.5 {NoAI:1b,Tags:["c8"]}')
    cmd('summon crustaceans:lobster 9.5 -60 10.5 {NoAI:1b,Age:-24000,Tags:["l8"]}')
    r = cmd("damage @e[tag=l8,limit=1] 1 minecraft:mob_attack by @e[tag=c8,limit=1]")
    time.sleep(0.5)
    h = (health("c8"), health("l8"))
    check("a baby lobster does not pinch back", h == (10, 3), f"{h} / {r}")
    # From 4 blocks away it cannot reach.
    cmd('summon minecraft:cow 0.5 -60 20.5 {NoAI:1b,Tags:["c5"]}')
    cmd('summon crustaceans:lobster 4.5 -60 20.5 {NoAI:1b,Tags:["l5"]}')
    r = cmd("damage @e[tag=l5,limit=1] 1 minecraft:mob_attack by @e[tag=c5,limit=1]")
    time.sleep(0.5)
    h = health("c5")
    check("a lobster hit from 4 blocks away does not pinch back", h == 10, f"{h} / {r}")
    # Damage with no one behind it is not answered either.
    cmd('summon crustaceans:lobster 0.5 -60 30.5 {NoAI:1b,Tags:["l6"]}')
    cmd("damage @e[tag=l6,limit=1] 1 minecraft:generic")
    h = health("l6")
    check("a lobster hurt by nobody stays put", h == 3, h)

    # With growingCrabsDropClaws off (1.5.0), a crab that grows up drops nothing.
    cmd('summon crustaceans:crab 30 -60 4 {NoAI:1b,Age:-20,Tags:["teen"]}')
    # A lobster that grows up does (1.7.0): its own option is not in the file yet, and is on by default. One
    # that stays a baby doesn't.
    cmd('summon crustaceans:lobster 38 -60 4 {NoAI:1b,Age:-20,PersistenceRequired:1b,Tags:["teen_lobster"]}')
    cmd('summon crustaceans:lobster 46 -60 4 {NoAI:1b,Age:-24000,PersistenceRequired:1b,Tags:["baby_lobster"]}')
    time.sleep(3)
    age, claws = number(cmd("data get entity @e[tag=teen,limit=1] Age")), items_near(30, -60, 4, "crustaceans:claw")
    check("no claw from a growing crab with that option off", age is not None and age >= 0 and claws == 0, f"age {age}, claws {claws}")
    age, claws = number(cmd("data get entity @e[tag=teen_lobster,limit=1] Age")), items_near(38, -60, 4, "crustaceans:claw")
    check("a baby lobster that grew up left one claw", age is not None and age >= 0 and claws == 1, f"age {age}, claws {claws}")
    age, claws = number(cmd("data get entity @e[tag=baby_lobster,limit=1] Age")), items_near(46, -60, 4, "crustaceans:claw")
    check("a baby lobster that is still a baby left none", age is not None and age < 0 and claws == 0, f"age {age}, claws {claws}")

    # A crab in a pen with a cow doesn't pinch it while it dances (1.6.2), and does once the music stops.
    cmd("fill 22 -60 39 24 -59 41 minecraft:glass")
    cmd("fill 23 -60 40 23 -59 40 minecraft:air")
    cmd("setblock 20 -60 40 minecraft:jukebox")
    cmd("item replace block 20 -60 40 container.0 with minecraft:music_disc_cat")
    cmd("summon crustaceans:crab 23.5 -60 40.5")
    time.sleep(3)
    cmd('summon minecraft:cow 23.5 -60 40.5 {NoAI:1b,Tags:["c9"]}')
    time.sleep(2)
    h = health("c9")
    check("a dancing crab does not pinch", h == 10, h)
    cmd("setblock 20 -60 40 minecraft:air")
    time.sleep(3)
    h = health("c9")
    check("it pinches again when the music stops", h is None or h < 10, h)

    # Animals flee from a pinch (1.7.0 on 1.21.1 and later). The pinch itself pushes a cow away, so move the crabs
    # away after it (alive: on 1.20.1 a mob calms down when its attacker is dead) and add up how far each cow walks
    # from then on. A scared one runs to one random spot after another; one that isn't stays where it is, but may
    # stroll off now and then, so six of eight have to run.
    starts = [(-12.5 + 8 * i, -9.5) for i in range(8)]
    for x, z in starts:
        cmd(f'summon crustaceans:crab {x} -60 {z} {{NoAI:1b,Tags:["pincher"]}}')
    for i, (x, z) in enumerate(starts):
        cmd(f'summon minecraft:cow {x} -60 {z} {{Tags:["pinched{i}"]}}')
    time.sleep(0.3)
    cmd("tp @e[tag=pincher] 0 -40 -9")
    time.sleep(0.3)
    walked, last = [0.0] * 8, [None] * 8
    for _ in range(8):
        for i in range(8):
            pos = position(f"@e[tag=pinched{i},limit=1]")
            if pos and last[i]:
                walked[i] += ((pos[0] - last[i][0]) ** 2 + (pos[2] - last[i][2]) ** 2) ** 0.5
            last[i] = pos
        time.sleep(0.2)
    left = [health(f"pinched{i}") for i in range(8)]
    check("cows flee from a pinch", sum(d >= 2 for d in walked) >= 6 and all(h is not None and h < 10 for h in left),
          f"walked {[round(d, 1) for d in walked]}, health {left}")

    # The config file from before the start only had pinchOtherMobs and the claws, and got the other options.
    names = [n for n in ("crustaceans-local.toml", "crustaceans-common.toml") if os.path.exists(os.path.join("config", n))]
    texts = {n: open(os.path.join("config", n), encoding="utf-8").read() for n in names}
    full = [n for n, text in texts.items() if re.search(r"pinchOtherMobs\s*=\s*true", text)
            and all(re.search(rf"^\s*{option}\s*=", text, re.MULTILINE) for option in ("lobstersPinchBack", "crabWeight", "blueLobsterChance", "growingLobstersDropClaws", "minutesPerCatch"))
            and re.search(r"growingCrabsDropClaws\s*=\s*false", text)]
    check("the config file has the missing options and keeps the settings it had", bool(full), names)
    if os.path.exists("fabric-server-launch.jar"):
        # On Fabric this is the mod's own doing (1.4.0). Balm would log errors and start a new file.
        check("the config file keeps its own notes", "a note of my own" in texts.get("crustaceans-common.toml", ""))
        backups = [n for n in os.listdir("config") if n.startswith("crustaceans") and ".bak" in n]
        check("no backup of a damaged config file", not backups, backups)
        problems = log_lines(r"config|- .*(pinching|spawning|growing|crabPot)")
        check("no config errors in the log", not problems, " | ".join(problems[:3]))


def wander():
    """20 crabs start on the edges of a strip of sand, a strip of grass and a pond, and wander for a while."""
    cmd("forceload add 90 -10 160 40")
    time.sleep(3)
    cmd("fill 100 -61 0 114 -61 29 minecraft:sand")
    cmd("fill 130 -61 0 144 -61 29 minecraft:water")
    # Default: on the grass, at its edges with the sand and with the water.
    # WANDER_START=inside: on the sand and in the water, at their edges with the grass.
    xs = (113.5, 130.5) if os.environ.get("WANDER_START") == "inside" else (115.5, 129.5)
    info("start x", xs)
    for z in range(1, 30, 3):
        info(f"summon at z={z}", " / ".join(cmd(f'summon crustaceans:crab {x} -60 {z}.5') for x in xs))
    time.sleep(1)
    info("tag", cmd("tag @e[type=crustaceans:crab,x=90,y=-64,z=-10,dx=70,dy=20,dz=50] add w"))
    total = count("@e[tag=w]")
    info("crabs placed", total)
    for i in range(total):
        cmd(f"tag @e[tag=w,tag=!idx,limit=1] add w{i}")
        cmd(f"tag @e[tag=w{i}] add idx")
    # Mobs stop strolling after 100 ticks with no player within 32 blocks. A harmless hit (generic
    # damage of 0, which does not cause panic) every 4 seconds keeps them as if a player were near.
    minutes = 4
    for m in range(minutes):
        for _ in range(15):
            cmd("execute as @e[tag=w] run damage @s 0 minecraft:generic")
            time.sleep(4)
        where = {"on sand": 0, "on grass": 0, "in water": 0, "other": 0, "gone": 0}
        for i in range(total):
            sel = f"@e[tag=w{i},limit=1]"
            if count(sel) == 0:
                where["gone"] += 1
            elif "passed" in cmd(f"execute at {sel} if block ~ ~-0.5 ~ minecraft:sand"):
                where["on sand"] += 1
            elif "passed" in cmd(f"execute at {sel} if block ~ ~-0.5 ~ minecraft:grass_block"):
                where["on grass"] += 1
            elif "passed" in cmd(f"execute at {sel} if block ~ ~ ~ minecraft:water"):
                where["in water"] += 1
            else:
                where["other"] += 1
        info(f"after {m + 1} min", ", ".join(f"{k} {v}" for k, v in where.items()))
    off = []
    for i in range(total):
        sel = f"@e[tag=w{i},limit=1]"
        if "passed" not in cmd(f"execute at {sel} if block ~ ~-0.5 ~ minecraft:sand"):
            pos = re.findall(r"(-?[\d.]+)d", cmd(f"data get entity {sel} Pos"))
            off.append("/".join(str(round(float(v))) for v in pos))
    info("crabs not on sand at the end (x/y/z)", " ".join(off))


def beach():
    found = []
    for origin in ("0 70 0", "2500 70 2500", "-2500 70 2500", "2500 70 -2500", "-2500 70 -2500"):
        r = cmd(f"execute positioned {origin} run locate biome minecraft:beach")
        m = re.search(r"\[(-?\d+), (?:~|-?\d+), (-?\d+)\]", r)
        if m:
            found.append((int(m.group(1)), int(m.group(2))))
        else:
            info("locate", r)
    for x, z in found:
        cmd(f"forceload add {x - 48} {z - 48} {x + 48} {z + 48}")
    # Chunks generate in the background; wait until the counts stop changing for half a minute.
    history = []
    for _ in range(24):
        time.sleep(10)
        history.append((count("@e[type=crustaceans:crab]"), count("@e[type=minecraft:turtle]")))
        if len(history) >= 6 and len(set(history[-3:])) == 1:
            break
    info("crabs and turtles every 10 seconds", history)
    crabs, turtles = history[-1]
    for i in range(min(crabs, 12)):
        cmd(f"tag @e[type=crustaceans:crab,tag=!seen,limit=1] add c{i}")
        cmd(f"tag @e[tag=c{i}] add seen")
        sel = f"@e[tag=c{i},limit=1]"
        pos = [round(float(v)) for v in re.findall(r"(-?[\d.]+)d", cmd(f"data get entity {sel} Pos"))]
        beach = "passed" in cmd(f"execute at {sel} if biome ~ ~ ~ #crustaceans:spawns_crabs")
        sand = "passed" in cmd(f"execute at {sel} if block ~ ~-0.5 ~ #minecraft:sand")
        info(f"crab {i}", f"at {pos}, {'in' if beach else 'not in'} spawns_crabs, {'on sand' if sand else 'not on sand'}")
    info("crabs in all generated chunks", crabs)
    info("turtles in all generated chunks", turtles)
    check("crabs spawn as beaches generate", crabs > 0, crabs)


def rocky():
    """The data pack from run.sh puts crabs on stony shores and makes the rock there their ground. Before
    1.4.0 crabs only spawned on sand, whatever a data pack said."""
    found = set()
    crabs, on_rock = 0, 0
    for origin in ("0 70 0", "5000 70 5000", "-5000 70 5000", "5000 70 -5000", "-5000 70 -5000"):
        r = cmd(f"execute positioned {origin} run locate biome minecraft:stony_shore")
        m = re.search(r"\[(-?\d+), (?:~|-?\d+), (-?\d+)\]", r)
        if not m or (int(m.group(1)), int(m.group(2))) in found:
            continue
        x, z = int(m.group(1)), int(m.group(2))
        found.add((x, z))
        cmd(f"forceload add {x - 96} {z - 96} {x + 96} {z + 96}")
        # Look at each crab once as chunks generate. One on the rock is enough: skip the other shores.
        quiet = 0
        while not on_rock and quiet < 5:
            time.sleep(5)
            quiet += 1
            while count("@e[type=crustaceans:crab,tag=!seen]"):
                cmd(f"tag @e[type=crustaceans:crab,tag=!seen,limit=1] add c{crabs}")
                cmd(f"tag @e[tag=c{crabs}] add seen")
                r = cmd(f"execute at @e[tag=c{crabs},limit=1] if biome ~ ~ ~ minecraft:stony_shore if block ~ ~-0.5 ~ #minecraft:base_stone_overworld")
                crabs, on_rock, quiet = crabs + 1, on_rock + ("passed" in r), 0
        if on_rock:
            break
    info("stony shores looked at", sorted(found))
    info("crabs", crabs)
    check("crabs spawn on the rock of stony shores with the data pack", on_rock > 0, on_rock)


{"flat": flat, "farm": farm, "pinch": pinch, "wander": wander, "beach": beach, "rocky": rocky}[mode]()
print(f"SUMMARY {results['PASS']} passed, {results['FAIL']} failed", flush=True)
cmd("stop")
sock.close()
sys.exit(1 if results["FAIL"] else 0)
