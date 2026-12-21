package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.config.CrustaceansConfig;
import net.blay09.mods.balm.Balm;
import net.minecraft.core.Holder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;

public final class ModSpawns {

    private ModSpawns() {
    }

    /** Receives the spawns to add to a biome. */
    @FunctionalInterface
    public interface SpawnSink {
        void addSpawn(MobCategory category, MobSpawnSettings.SpawnerData spawner, int weight);
    }

    /**
     * Adds natural spawns to the biomes in the spawn tags through Balm. The config is read when the
     * server builds its biomes, so changes apply after a restart.
     */
    public static void initialize() {
        Balm.biomeModifications().modifyBiome(Crustaceans.id("crab_spawns"),
                biome -> biome.is(ModTags.SPAWNS_CRABS),
                (biome, builder) -> addCrabSpawns(builder::addSpawn));

        Balm.biomeModifications().modifyBiome(Crustaceans.id("lobster_spawns"),
                biome -> biome.is(ModTags.SPAWNS_LOBSTERS),
                (biome, builder) -> addLobsterSpawns(builder::addSpawn));
    }

    /** Adds the spawns for one biome, for loaders that modify biomes without Balm. */
    public static void addSpawns(Holder<Biome> biome, SpawnSink sink) {
        if (biome.is(ModTags.SPAWNS_CRABS)) {
            addCrabSpawns(sink);
        }
        if (biome.is(ModTags.SPAWNS_LOBSTERS)) {
            addLobsterSpawns(sink);
        }
    }

    // Each spawn goes in its entity type's own category: creature for crabs (like turtles, so they also
    // spawn as the world generates), water ambient for lobsters.
    private static void addCrabSpawns(SpawnSink sink) {
        CrustaceansConfig.Spawning spawning = CrustaceansConfig.getActive().spawning;
        int weight = CrustaceansConfig.Spawning.weight(spawning.crabWeight);
        if (spawning.crabs && weight > 0) {
            sink.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(ModEntities.crab(),
                    groupSize(spawning.crabMinGroupSize, spawning.crabMaxGroupSize)), weight);
        }
    }

    private static void addLobsterSpawns(SpawnSink sink) {
        CrustaceansConfig.Spawning spawning = CrustaceansConfig.getActive().spawning;
        int weight = CrustaceansConfig.Spawning.weight(spawning.lobsterWeight);
        if (spawning.lobsters && weight > 0) {
            sink.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(ModEntities.lobster(),
                    groupSize(spawning.lobsterMinGroupSize, spawning.lobsterMaxGroupSize)), weight);
        }
    }

    private static IntProvider groupSize(int min, int max) {
        int from = CrustaceansConfig.Spawning.groupSize(min);
        return UniformInt.of(from, Math.max(from, CrustaceansConfig.Spawning.groupSize(max)));
    }
}
