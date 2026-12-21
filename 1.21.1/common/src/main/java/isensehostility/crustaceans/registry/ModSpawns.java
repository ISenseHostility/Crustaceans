package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.config.CrustaceansConfig;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;

public final class ModSpawns {

    private ModSpawns() {
    }

    /**
     * Adds natural spawns to the biomes in the spawn tags. The config is read when the server
     * builds its biomes, so changes apply after a restart. Each spawn goes in its entity type's own
     * category: creature for crabs (like turtles, so they also spawn as the world generates), water
     * ambient for lobsters.
     * Biomes are matched on their holder: some Balm loaders pass the modifier id instead of the biome id.
     */
    public static void initialize() {
        Balm.getWorldGen().modifyBiome(Crustaceans.id("crab_spawns"),
                (id, biome) -> biome.is(ModTags.SPAWNS_CRABS),
                (biome, builder) -> {
                    CrustaceansConfig.Spawning spawning = CrustaceansConfig.getActive().spawning;
                    int weight = CrustaceansConfig.Spawning.weight(spawning.crabWeight);
                    if (spawning.crabs && weight > 0) {
                        builder.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(ModEntities.crab(),
                                weight, minGroup(spawning.crabMinGroupSize), maxGroup(spawning.crabMinGroupSize, spawning.crabMaxGroupSize)));
                    }
                });

        Balm.getWorldGen().modifyBiome(Crustaceans.id("lobster_spawns"),
                (id, biome) -> biome.is(ModTags.SPAWNS_LOBSTERS),
                (biome, builder) -> {
                    CrustaceansConfig.Spawning spawning = CrustaceansConfig.getActive().spawning;
                    int weight = CrustaceansConfig.Spawning.weight(spawning.lobsterWeight);
                    if (spawning.lobsters && weight > 0) {
                        builder.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(ModEntities.lobster(),
                                weight, minGroup(spawning.lobsterMinGroupSize), maxGroup(spawning.lobsterMinGroupSize, spawning.lobsterMaxGroupSize)));
                    }
                });
    }

    private static int minGroup(int min) {
        return CrustaceansConfig.Spawning.groupSize(min);
    }

    private static int maxGroup(int min, int max) {
        return Math.max(minGroup(min), CrustaceansConfig.Spawning.groupSize(max));
    }
}
