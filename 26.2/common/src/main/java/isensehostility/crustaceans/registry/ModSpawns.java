package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.config.CrustaceansConfig;
import net.blay09.mods.balm.Balm;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;

public final class ModSpawns {

    private ModSpawns() {
    }

    /**
     * Adds natural spawns to the biomes in the spawn tags. The config is read when the server
     * builds its biomes, so changes apply after a restart.
     */
    public static void initialize() {
        Balm.biomeModifications().modifyBiome(Crustaceans.id("crab_spawns"),
                biome -> biome.is(ModTags.SPAWNS_CRABS),
                (biome, builder) -> {
                    CrustaceansConfig.Spawning spawning = CrustaceansConfig.getActive().spawning;
                    if (spawning.crabs && spawning.crabWeight > 0) {
                        builder.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(ModEntities.crab(),
                                minGroup(spawning.crabMinGroupSize), maxGroup(spawning.crabMinGroupSize, spawning.crabMaxGroupSize)), spawning.crabWeight);
                    }
                });

        Balm.biomeModifications().modifyBiome(Crustaceans.id("lobster_spawns"),
                biome -> biome.is(ModTags.SPAWNS_LOBSTERS),
                (biome, builder) -> {
                    CrustaceansConfig.Spawning spawning = CrustaceansConfig.getActive().spawning;
                    if (spawning.lobsters && spawning.lobsterWeight > 0) {
                        builder.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(ModEntities.lobster(),
                                minGroup(spawning.lobsterMinGroupSize), maxGroup(spawning.lobsterMinGroupSize, spawning.lobsterMaxGroupSize)), spawning.lobsterWeight);
                    }
                });
    }

    private static int minGroup(int min) {
        return Math.max(1, min);
    }

    private static int maxGroup(int min, int max) {
        return Math.max(minGroup(min), max);
    }
}
