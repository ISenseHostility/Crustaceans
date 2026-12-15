"""Writes the version-specific data files (loot tables, recipes, tags, damage type) for one Minecraft version.

Usage: python3 tools/gen_data.py <version>/common/src/main/resources <1.20.1|1.21.1>
"""
import json
import os
import sys

root, version = sys.argv[1], sys.argv[2]
modern = version == "1.21.1"
data = os.path.join(root, "data")


def write(path, obj):
    full = os.path.join(data, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", newline="\n") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


loot_folder = "loot_table" if modern else "loot_tables"
recipe_folder = "recipe" if modern else "recipes"
advancement_folder = "advancement" if modern else "advancements"
item_tags = "tags/item" if modern else "tags/items"
entity_tags = "tags/entity_type" if modern else "tags/entity_types"

# Damage type used for crab pinches ("X was pinched to death by Crab").
write("crustaceans/damage_type/pinch.json", {"exhaustion": 0.1, "message_id": "crustaceans.pinch", "scaling": "never"})

# Entity loot: one raw crab/lobster (cooked when killed by fire), plus a claw at 5% (+1% per Looting level).
if modern:
    smelt_conditions = [{"condition": "minecraft:any_of", "terms": [
        {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"flags": {"is_on_fire": True}}},
        {"condition": "minecraft:entity_properties", "entity": "direct_attacker", "predicate": {
            "equipment": {"mainhand": {"predicates": {"minecraft:enchantments": [{"enchantments": "#minecraft:smelts_loot"}]}}}}}]}]
    claw_condition = {"condition": "minecraft:random_chance_with_enchanted_bonus", "enchantment": "minecraft:looting",
                      "unenchanted_chance": 0.05,
                      "enchanted_chance": {"type": "minecraft:linear", "base": 0.06, "per_level_above_first": 0.01}}
else:
    smelt_conditions = [{"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"flags": {"is_on_fire": True}}}]
    claw_condition = {"condition": "minecraft:random_chance_with_looting", "chance": 0.05, "looting_multiplier": 0.01}

for creature in ("crab", "lobster"):
    table = {"type": "minecraft:entity", "pools": [
        {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": f"crustaceans:{creature}",
                                                        "functions": [{"function": "minecraft:furnace_smelt", "conditions": smelt_conditions}]}]},
        {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [claw_condition],
         "entries": [{"type": "minecraft:item", "name": "crustaceans:claw"}]}]}
    if modern:
        table["random_sequence"] = f"crustaceans:entities/{creature}"
    write(f"crustaceans/{loot_folder}/entities/{creature}.json", table)

    # Cooking recipes: same XP and times as cod/salmon, on every cooking block.
    for suffix, kind, time in (("", "smelting", 200), ("_from_smoking", "smoking", 100), ("_from_campfire", "campfire_cooking", 600)):
        result = {"id": f"crustaceans:cooked_{creature}"} if modern else f"crustaceans:cooked_{creature}"
        write(f"crustaceans/{recipe_folder}/cooked_{creature}{suffix}.json", {
            "type": f"minecraft:{kind}", "category": "food", "cookingtime": time, "experience": 0.35,
            "ingredient": {"item": f"crustaceans:{creature}"}, "result": result})
        # Unlocks the recipe in the recipe book once the player holds the raw item.
        recipe_id = f"crustaceans:cooked_{creature}{suffix}"
        write(f"crustaceans/{advancement_folder}/recipes/food/cooked_{creature}{suffix}.json", {
            "parent": "minecraft:recipes/root",
            "criteria": {
                "has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"crustaceans:{creature}" if modern else [f"crustaceans:{creature}"]}]}},
                "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": recipe_id}}},
            "requirements": [["has_the_recipe", "has_item"]],
            "rewards": {"recipes": [recipe_id]}})

# Biome tags that decide where each creature spawns. Datapacks can extend them.
write("crustaceans/tags/worldgen/biome/spawns_crabs.json", {"values": ["minecraft:beach"]})
write("crustaceans/tags/worldgen/biome/spawns_lobsters.json", {"values": ["#minecraft:is_ocean"]})

# Wolves eat crab and lobster meat, as before.
if modern:
    write(f"minecraft/{item_tags}/meat.json", {"replace": False, "values": [
        "crustaceans:crab", "crustaceans:cooked_crab", "crustaceans:lobster", "crustaceans:cooked_lobster"]})
    # Bane of Arthropods and the arthropod-only effects apply to both creatures.
    write(f"minecraft/{entity_tags}/arthropod.json", {"replace": False, "values": ["crustaceans:crab", "crustaceans:lobster"]})
    # Crabs wander into the sea without drowning (1.20.5+ decides this with an entity tag).
    write(f"minecraft/{entity_tags}/can_breathe_under_water.json", {"replace": False, "values": ["crustaceans:crab", "crustaceans:lobster"]})
