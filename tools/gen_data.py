"""Writes the version-specific data files (loot tables, recipes, advancements, tags, damage type) for one Minecraft version.

Usage: python3 tools/gen_data.py <version>/common/src/main/resources <1.20.1|1.21.1|26.1|26.2|26.3|26.4>

The data format changed a few times, so each version gets the shape its game reads:
  1.20.1  plural folder names, item ingredient objects, random_chance_with_looting.
  1.21.1  singular folder names, enchantment-based loot conditions, result objects.
  26.1    ingredients are plain item ids.
  26.2    entity predicate keys are namespaced ("minecraft:flags", "minecraft:equipment").
  26.3+   loot uses "modifier" and single "condition" objects keyed by "type", whole-number
          rolls, "match_block" for block states, and recipe_unlocked takes "recipes". Brewing
          recipes are data files. Tag ids in damage type predicates start with "#".
"""
import json
import os
import sys

root, version = sys.argv[1], sys.argv[2]
FORMATS = {"1.20.1": 0, "1.21.1": 1, "26.1": 2, "26.2": 3, "26.3": 4, "26.4": 4}
if version not in FORMATS:
    sys.exit(f"Unknown version {version}, expected one of {', '.join(FORMATS)}")
level = FORMATS[version]
modern = level >= 1        # 1.21 layout
plain_ingredients = level >= 2
namespaced_predicates = level >= 3
loot_v2 = level >= 4
data = os.path.join(root, "data")


def write(path, obj):
    full = os.path.join(data, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", newline="\n") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def condition(kind, **fields):
    """A loot condition: keyed by "condition" before 26.3 and by "type" from then on."""
    return {"type" if loot_v2 else "condition": f"minecraft:{kind}", **fields}


def predicate(key, value):
    return {f"minecraft:{key}" if namespaced_predicates else key: value}


loot_folder = "loot_table" if modern else "loot_tables"
recipe_folder = "recipe" if modern else "recipes"
advancement_folder = "advancement" if modern else "advancements"
item_tags = "tags/item" if modern else "tags/items"
block_tags = "tags/block" if modern else "tags/blocks"
entity_tags = "tags/entity_type" if modern else "tags/entity_types"

# Damage type used for crab pinches ("X was pinched to death by Crab").
write("crustaceans/damage_type/pinch.json", {"exhaustion": 0.1, "message_id": "crustaceans.pinch", "scaling": "never"})

# Every pinch, from a crab or from a lobster hitting back. Advancements match the damage through this tag.
write("crustaceans/tags/damage_type/is_pinch.json", {"values": ["crustaceans:pinch"]})
if modern:
    # Animals only flee from the damage in this tag. (On 1.20.1 they flee from whatever hurts them.)
    write("minecraft/tags/damage_type/panic_causes.json", {"replace": False, "values": ["#crustaceans:is_pinch"]})


def husbandry_advancement(name, parent, icon, criteria, frame="task"):
    """An advancement in the vanilla Husbandry tab, with its title and description in the language file."""
    write(f"crustaceans/{advancement_folder}/husbandry/{name}.json", {
        "parent": parent,
        "display": {
            "icon": {"id" if modern else "item": icon},
            "title": {"translate": f"advancements.crustaceans.husbandry.{name}.title"},
            "description": {"translate": f"advancements.crustaceans.husbandry.{name}.description"},
            "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
        "criteria": criteria,
        "requirements": [list(criteria)]})


husbandry_advancement("pinched", "minecraft:husbandry/root", "crustaceans:claw", {
    "pinched": {"trigger": "minecraft:entity_hurt_player", "conditions": {
        "damage": {"type": {"tags": [{"id": ("#" if loot_v2 else "") + "crustaceans:is_pinch", "expected": True}]}}}}})
for creature in ("crab", "lobster"):
    bucket = f"crustaceans:{creature}_bucket"
    husbandry_advancement(f"{creature}_in_a_bucket", "minecraft:husbandry/tactical_fishing", bucket, {
        f"{creature}_bucket": {"trigger": "minecraft:filled_bucket", "conditions": {
            "item": {"items": bucket if modern else [bucket]}}}})

# Catching a blue lobster. Item predicates cannot look inside a bucket on every version, so this checks
# the lobster itself: using a water bucket on it catches it.
blue_lobster = {**({"minecraft:entity_type": "crustaceans:lobster"} if namespaced_predicates else {"type": "crustaceans:lobster"}),
                **predicate("nbt", '{Variant:"blue"}')}
water_bucket = "minecraft:water_bucket"
in_condition = condition("entity_properties", entity="this", predicate=blue_lobster)
husbandry_advancement("blue_lobster_in_a_bucket", "crustaceans:husbandry/lobster_in_a_bucket", "crustaceans:lobster_bucket", {
    "blue_lobster": {"trigger": "minecraft:player_interacted_with_entity", "conditions": {
        "item": {"items": water_bucket if modern else [water_bucket]},
        "entity": in_condition if loot_v2 else [in_condition]}}}, frame="goal")

# Breeding two lobsters. The trigger looks at the baby.
baby_lobster = condition("entity_properties", entity="this", predicate={"minecraft:entity_type" if namespaced_predicates else "type": "crustaceans:lobster"})
husbandry_advancement("breed_lobsters", "minecraft:husbandry/breed_an_animal", "minecraft:seagrass", {
    "bred": {"trigger": "minecraft:bred_animals", "conditions": {"child": baby_lobster if loot_v2 else [baby_lobster]}}})

# No vanilla trigger notices these two, so the mod grants the criterion itself (see ModAdvancements).
for name, parent, icon in (("crab_pot_catch", "minecraft:husbandry/fishy_business", "crustaceans:crab_pot"),
                           ("dancing_crab", "minecraft:husbandry/root", "minecraft:jukebox")):
    husbandry_advancement(name, parent, icon, {"done": {"trigger": "minecraft:impossible"}})

# Entity loot: one raw crab/lobster (cooked when killed by fire), plus a claw at 5% (+1% per Looting level).
on_fire = condition("entity_properties", entity="this", predicate=predicate("flags", {"is_on_fire": True}))
if modern:
    smelt_condition = condition("any_of", terms=[on_fire, condition(
        "entity_properties", entity="direct_attacker", predicate=predicate("equipment", {
            "mainhand": {"predicates": {"minecraft:enchantments": [{"enchantments": "#minecraft:smelts_loot"}]}}}))])
    claw_condition = condition("random_chance_with_enchanted_bonus", enchantment="minecraft:looting",
                               unenchanted_chance=0.05,
                               enchanted_chance={"type": "minecraft:linear", "base": 0.06, "per_level_above_first": 0.01})
else:
    smelt_condition = on_fire
    claw_condition = condition("random_chance_with_looting", chance=0.05, looting_multiplier=0.01)


def pool(entry, pool_condition=None):
    result = {"rolls": 1 if loot_v2 else 1.0}
    if level < 2:
        result["bonus_rolls"] = 0.0
    if pool_condition:
        if loot_v2:
            result["condition"] = pool_condition
        else:
            result["conditions"] = [pool_condition]
    result["entries"] = [entry]
    return result


def write_recipe_unlock(recipe, item, folder="food"):
    """Unlocks a recipe in the recipe book once the player holds the item."""
    recipe_id = f"crustaceans:{recipe}"
    write(f"crustaceans/{advancement_folder}/recipes/{folder}/{recipe}.json", {
        "parent": "minecraft:recipes/root",
        "criteria": {
            "has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": item if modern else [item]}]}},
            "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipes" if loot_v2 else "recipe": recipe_id}}},
        "requirements": [["has_the_recipe", "has_item"]],
        "rewards": {"recipes": [recipe_id]}})


for creature in ("crab", "lobster"):
    raw = {"type": "minecraft:item", "name": f"crustaceans:{creature}"}
    if loot_v2:
        raw["modifier"] = {"type": "minecraft:furnace_smelt", "condition": smelt_condition}
    else:
        raw["functions"] = [{"function": "minecraft:furnace_smelt", "conditions": [smelt_condition]}]
    table = {"type": "minecraft:entity", "pools": [
        pool(raw),
        pool({"type": "minecraft:item", "name": "crustaceans:claw"}, claw_condition)]}
    if modern:
        table["random_sequence"] = f"crustaceans:entities/{creature}"
    write(f"crustaceans/{loot_folder}/entities/{creature}.json", table)

    # Cooking recipes: same XP and times as cod/salmon, on every cooking block.
    for suffix, kind, time in (("", "smelting", 200), ("_from_smoking", "smoking", 100), ("_from_campfire", "campfire_cooking", 600)):
        result = {"id": f"crustaceans:cooked_{creature}"} if modern else f"crustaceans:cooked_{creature}"
        ingredient = f"crustaceans:{creature}" if plain_ingredients else {"item": f"crustaceans:{creature}"}
        write(f"crustaceans/{recipe_folder}/cooked_{creature}{suffix}.json", {
            "type": f"minecraft:{kind}", "category": "food", "cookingtime": time, "experience": 0.35,
            "ingredient": ingredient, "result": result})
        write_recipe_unlock(f"cooked_{creature}{suffix}", f"crustaceans:{creature}")

# Dishes. From 26.1 any egg will do (minecraft:eggs has the blue and brown ones).
for dish, cooked_item, others in (
        ("crab_cakes", "cooked_crab", ["minecraft:bread", "#minecraft:eggs" if plain_ingredients else "minecraft:egg"]),
        ("lobster_stew", "cooked_lobster", ["minecraft:baked_potato", "minecraft:carrot", "minecraft:bowl"])):
    ingredients = [f"crustaceans:{cooked_item}"] + others
    write(f"crustaceans/{recipe_folder}/{dish}.json", {
        "type": "minecraft:crafting_shapeless",
        "ingredients": ingredients if plain_ingredients else [{"item": it} for it in ingredients],
        "result": {"id" if modern else "item": f"crustaceans:{dish}"}})
    write_recipe_unlock(dish, f"crustaceans:{cooked_item}")

# The crab pot: a wooden frame with string for netting and iron to sink it.
pot_key = {"#": "minecraft:stick", "~": "minecraft:string", "I": "minecraft:iron_ingot"}
write(f"crustaceans/{recipe_folder}/crab_pot.json", {
    "type": "minecraft:crafting_shaped",
    "key": pot_key if plain_ingredients else {key: {"item": it} for key, it in pot_key.items()},
    "pattern": ["#~#", "~I~", "#~#"],
    "result": {"id" if modern else "item": "crustaceans:crab_pot"}})
write_recipe_unlock("crab_pot", "minecraft:string", "decorations")

# What a catch gives: one or two raw crabs or lobsters, and a claw one time in ten.
for creature in ("crab", "lobster"):
    count = {"type": "minecraft:uniform", "min": 1 if loot_v2 else 1.0, "max": 2 if loot_v2 else 2.0}
    raw = {"type": "minecraft:item", "name": f"crustaceans:{creature}"}
    if loot_v2:
        raw["modifier"] = {"type": "minecraft:set_count", "count": count}
    else:
        raw["functions"] = [{"function": "minecraft:set_count", "count": count}]
    table = {"type": "minecraft:chest", "pools": [
        pool(raw),
        pool({"type": "minecraft:item", "name": "crustaceans:claw"}, condition("random_chance", chance=0.1))]}
    if modern:
        table["random_sequence"] = f"crustaceans:gameplay/crab_pot/{creature}"
    write(f"crustaceans/{loot_folder}/gameplay/crab_pot/{creature}.json", table)

# Breaking a pot drops it, together with the catch if there is one.
pools = [pool({"type": "minecraft:item", "name": "crustaceans:crab_pot"}, condition("survives_explosion"))]
for creature in ("crab", "lobster"):
    holds_catch = (condition("match_block", blocks="crustaceans:crab_pot", state={"contents": creature}) if loot_v2
                   else condition("block_state_property", block="crustaceans:crab_pot", properties={"contents": creature}))
    pools.append(pool({"type": "minecraft:loot_table", "value" if modern else "name": f"crustaceans:gameplay/crab_pot/{creature}"}, holds_catch))
table = {"type": "minecraft:block", "pools": pools}
if modern:
    table["random_sequence"] = "crustaceans:blocks/crab_pot"
write(f"crustaceans/{loot_folder}/blocks/crab_pot.json", table)
write(f"minecraft/{block_tags}/mineable/axe.json", {"replace": False, "values": ["crustaceans:crab_pot"]})

# From 26.3 brewing is data-driven: Awkward Potion + Claw = Potion of Water Breathing, for each
# kind of bottle. (Earlier versions register the same mix in code, see ModBrewing.)
if loot_v2:
    for bottle in ("potion", "splash_potion", "lingering_potion"):
        write(f"crustaceans/{recipe_folder}/brewing/{bottle}_awkward_claw.json", {
            "type": "minecraft:brewing",
            "input": {"item": f"minecraft:{bottle}", "potion_contents": {"potions": "minecraft:awkward"}},
            "reagent": {"item": "crustaceans:claw"},
            "output": {"id": f"minecraft:{bottle}", "components": {"minecraft:potion_contents": {"potion": "minecraft:water_breathing"}}}})



def optional(tag):
    """A tag reference that is skipped when no mod or loader defines the tag."""
    return {"id": tag, "required": False}


# Biome tags that decide where each creature spawns. Datapacks can extend them. Crabs also spawn in
# the beaches of biome mods, through the loaders' shared beach tag: c:is_beach from 1.21, and on
# 1.20.1 Fabric's c:beach, Forge's forge:is_beach and vanilla's minecraft:is_beach.
crab_biomes = ["minecraft:beach"]
if modern:
    crab_biomes.append(optional("#c:is_beach"))
else:
    crab_biomes += ["#minecraft:is_beach", optional("#c:beach"), optional("#forge:is_beach")]
write("crustaceans/tags/worldgen/biome/spawns_crabs.json", {"values": crab_biomes})
# Lobsters likewise also live in the oceans that biome mods add to the loaders' shared tag: c:is_ocean, or
# Fabric's c:ocean on 1.20.1. Forge for 1.20.1 has no ocean tag of its own.
write("crustaceans/tags/worldgen/biome/spawns_lobsters.json", {"values": ["#minecraft:is_ocean", optional("#c:is_ocean" if modern else "#c:ocean")]})

# What each creature follows and breeds on, and the ground crabs prefer to wander on (it keeps them on the beach).
write(f"crustaceans/{item_tags}/crab_food.json", {"values": ["minecraft:seagrass"]})
write(f"crustaceans/{item_tags}/lobster_food.json", {"values": ["minecraft:seagrass"]})
write(f"crustaceans/{block_tags}/crab_preferred_ground.json", {"values": ["#minecraft:sand"]})
# Bait for crab pots. Not all of minecraft:fishes: that has crab and lobster in it.
write(f"crustaceans/{item_tags}/crab_pot_bait.json", {"values": [
    "minecraft:cod", "minecraft:salmon", "minecraft:tropical_fish", "minecraft:rotten_flesh"]})
# The fish of other mods is bait as well, through the tags they share for raw fish. Those have crab and lobster
# in them too, and vanilla's poisonous pufferfish: the second tag takes these out again.
raw_fish_tags = ["#c:foods/raw_fish"] if modern else ["#forge:raw_fishes", "#c:foods/raw_fish", "#c:foods/raw_fishes"]
write(f"crustaceans/{item_tags}/crab_pot_bait_fish.json", {"values": [optional(tag) for tag in raw_fish_tags]})
write(f"crustaceans/{item_tags}/not_crab_pot_bait.json", {"values": ["crustaceans:crab", "crustaceans:lobster", "minecraft:pufferfish"]})
# Crabs can spawn on the ground they prefer, so a data pack that adds mud there gets crabs on mud.
write(f"crustaceans/{block_tags}/crabs_spawnable_on.json", {"values": ["#crustaceans:crab_preferred_ground"]})

# The loaders' shared (c:) tags, so cooking and storage mods know what these items are: the meat
# counts as fish, the buckets as buckets with a creature in water. 1.20.1 only has Fabric's older,
# flat names; Forge for 1.20.1 has no such tags. For fish, the mods for 1.20.1 agreed on names of their own.
raw, cooked = ["crustaceans:crab", "crustaceans:lobster"], ["crustaceans:cooked_crab", "crustaceans:cooked_lobster"]
buckets = ["crustaceans:crab_bucket", "crustaceans:lobster_bucket"]
if modern:
    write(f"c/{item_tags}/foods/raw_fish.json", {"replace": False, "values": raw})
    write(f"c/{item_tags}/foods/cooked_fish.json", {"replace": False, "values": cooked})
    # Farmer's Delight cooks with this one. Its Fabric port doesn't fill it from raw_fish, as it does on NeoForge.
    write(f"c/{item_tags}/foods/safe_raw_fish.json", {"replace": False, "values": raw})
    write(f"c/{item_tags}/foods/soup.json", {"replace": False, "values": ["crustaceans:lobster_stew"]})
    write(f"c/{item_tags}/foods.json", {"replace": False, "values": ["crustaceans:crab_cakes"]})
    write(f"c/{item_tags}/buckets/entity_water.json", {"replace": False, "values": buckets})
else:
    write(f"c/{item_tags}/foods.json", {"replace": False, "values": raw + cooked + ["crustaceans:crab_cakes", "crustaceans:lobster_stew"]})
    for tag in ("forge/{}/{}_fishes", "c/{}/foods/{}_fish", "c/{}/foods/{}_fishes"):
        write(tag.format(item_tags, "raw") + ".json", {"replace": False, "values": raw})
        write(tag.format(item_tags, "cooked") + ".json", {"replace": False, "values": cooked})
    write(f"c/{item_tags}/entity_water_buckets.json", {"replace": False, "values": buckets})

# Dolphins eat what vanilla counts as fish, and so do nautiluses on 26.x. Cats and ocelots eat raw fish;
# on 1.20.1 their food is not a tag.
write(f"minecraft/{item_tags}/fishes.json", {"replace": False, "values": raw + cooked})
if modern:
    write(f"minecraft/{item_tags}/cat_food.json", {"replace": False, "values": raw})
    write(f"minecraft/{item_tags}/ocelot_food.json", {"replace": False, "values": raw})

# Wolves eat crab and lobster meat, as before.
if modern:
    write(f"minecraft/{item_tags}/meat.json", {"replace": False, "values": [
        "crustaceans:crab", "crustaceans:cooked_crab", "crustaceans:lobster", "crustaceans:cooked_lobster"]})
    # Bane of Arthropods and the arthropod-only effects apply to both creatures.
    write(f"minecraft/{entity_tags}/arthropod.json", {"replace": False, "values": ["crustaceans:crab", "crustaceans:lobster"]})
    # Crabs wander into the sea without drowning (1.20.5+ decides this with an entity tag).
    write(f"minecraft/{entity_tags}/can_breathe_under_water.json", {"replace": False, "values": ["crustaceans:crab", "crustaceans:lobster"]})
    # Pufferfish puff up at every mob that isn't in this tag and sting it. Vanilla lists the sea animals
    # there. (1.20.1 goes by the mob type, and arthropod is the one that fits.)
    write(f"minecraft/{entity_tags}/not_scary_for_pufferfish.json", {"replace": False, "values": ["crustaceans:crab", "crustaceans:lobster"]})
    # The Impaling enchantment hits harder on what is in this tag. (1.20.1 goes by the mob type here too.)
    write(f"minecraft/{entity_tags}/aquatic.json", {"replace": False, "values": ["crustaceans:crab", "crustaceans:lobster"]})
if level >= 2:
    # Boats scoop up what they bump into, except for vanilla's water animals and now lobsters. (Before 26.1
    # this is no tag: LobsterEntity.canRide does it there.)
    write(f"minecraft/{entity_tags}/cannot_be_pushed_onto_boats.json", {"replace": False, "values": ["crustaceans:lobster"]})
