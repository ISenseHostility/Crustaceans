package isensehostility.crustaceans.fabric;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.entity.CrabEntity;
import isensehostility.crustaceans.entity.LobsterEntity;
import isensehostility.crustaceans.platform.VanillaItemFactory;
import isensehostility.crustaceans.registry.ModDispenserBehaviors;
import isensehostility.crustaceans.registry.ModEntities;
import isensehostility.crustaceans.registry.ModItems;
import isensehostility.crustaceans.registry.ModSpawns;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.levelgen.Heightmap;

public class FabricCrustaceans implements ModInitializer {

    @Override
    public void onInitialize() {
        FabricConfigUpgrade.addMissingOptions(FabricLoader.getInstance().getConfigDir().resolve(Crustaceans.MOD_ID + "-common.toml"));
        Balm.initializeMod(Crustaceans.MOD_ID, EmptyLoadContext.INSTANCE, () -> {
            Crustaceans.initialize(VanillaItemFactory.INSTANCE);

            SpawnPlacements.register(ModEntities.crab(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.WORLD_SURFACE, CrabEntity::checkCrabSpawnRules);
            SpawnPlacements.register(ModEntities.lobster(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR, LobsterEntity::checkLobsterSpawnRules);

            BiomeModifications.create(Crustaceans.id("spawns")).add(ModificationPhase.ADDITIONS, BiomeSelectors.all(),
                    (selection, modification) -> ModSpawns.addSpawns(selection.getBiomeRegistryEntry(), modification.getSpawnSettings()::addSpawn));

            // A vanilla potion mix also covers splash and lingering potions.
            FabricBrewingRecipeRegistry.registerPotionRecipe(Potions.AWKWARD, Ingredient.of(ModItems.CLAW.get()), Potions.WATER_BREATHING);
            ModDispenserBehaviors.register();
        });
    }
}
