"""Checks Crustaceans on a running dedicated server, over RCON. tools/server_checks/run.sh starts
the server and runs this; to run it on a server of your own, enable RCON on port 25575 with the
password "checks" and use a new world (flat for flat, pinch and wander, normal for beach and rocky).

Usage: python3 -I checks.py <flat|pinch|wander|beach|rocky> <26|1.21.1|1.20.1>

flat:   colours saved as names (and the numbers versions before 1.2.0 saved still loading), buckets
        released by a dispenser (keeping a baby crab a baby), hurt and death sounds, sound events in
        the registry, tags, crabs breeding, how many lobsters are blue, the dishes in a crafter (not on
        1.20.1, which has none), and recipes and advancements loading without errors.
pinch:  who gets pinched, with pinchOtherMobs on (run.sh writes that config): crabs pinch a mob in
        them unless they are pets or babies, and lobsters pinch back a mob that hits them from close by.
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
import socket
import struct
import sys
import time

PORT = int(os.environ.get("RCON_PORT", "25575"))
PASSWORD = "checks"

if len(sys.argv) != 3 or sys.argv[1] not in ("flat", "pinch", "wander", "beach", "rocky"):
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
              "item.bucket.fill_crab", "item.bucket.fill_lobster"]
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
                                   "crustaceans:crab_cakes", "crustaceans:lobster_stew")):
            cmd(f"item replace block 8 -60 24 container.{slot} with {it}")
        for slot, tag, want in ((0, "#c:foods/raw_fish", True), (0, "#c:foods", True), (1, "#c:foods/cooked_fish", True),
                                (2, "#c:buckets/entity_water", True), (2, "#c:buckets", True),
                                (3, "#crustaceans:crab_food", True), (3, "#crustaceans:lobster_food", True),
                                (4, "#crustaceans:crab_food", False),
                                (0, "#minecraft:cat_food", True), (0, "#minecraft:ocelot_food", True), (0, "#minecraft:fishes", True),
                                (1, "#minecraft:cat_food", False), (1, "#minecraft:fishes", True),
                                (5, "#c:foods", True), (6, "#c:foods/soup", True)):
            r = cmd(f"execute if items block 8 -60 24 container.{slot} {tag}")
            check(f"slot {slot} {'in' if want else 'not in'} {tag}", ("passed" in r) == want, r)
    else:
        info("item tags", "no 'execute if items' on 1.20.1; tag files are checked by the log")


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

    # The config file from before the start only had pinchOtherMobs, and got the other options.
    names = [n for n in ("crustaceans-local.toml", "crustaceans-common.toml") if os.path.exists(os.path.join("config", n))]
    texts = {n: open(os.path.join("config", n), encoding="utf-8").read() for n in names}
    full = [n for n, text in texts.items() if re.search(r"pinchOtherMobs\s*=\s*true", text)
            and all(re.search(rf"^\s*{option}\s*=", text, re.MULTILINE) for option in ("lobstersPinchBack", "crabWeight", "blueLobsterChance"))]
    check("the config file has the missing options and keeps the setting it had", bool(full), names)
    if os.path.exists("fabric-server-launch.jar"):
        # On Fabric this is the mod's own doing (1.4.0). Balm would log errors and start a new file.
        check("the config file keeps its own notes", "a note of my own" in texts.get("crustaceans-common.toml", ""))
        backups = [n for n in os.listdir("config") if n.startswith("crustaceans") and ".bak" in n]
        check("no backup of a damaged config file", not backups, backups)
        problems = log_lines(r"config|- .*(pinching|spawning)")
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


{"flat": flat, "pinch": pinch, "wander": wander, "beach": beach, "rocky": rocky}[mode]()
print(f"SUMMARY {results['PASS']} passed, {results['FAIL']} failed", flush=True)
cmd("stop")
sock.close()
sys.exit(1 if results["FAIL"] else 0)
