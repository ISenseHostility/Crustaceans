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

    private static void addCrabSpawns(SpawnSink sink) {
        CrustaceansConfig.Spawning spawning = CrustaceansConfig.getActive().spawning;
        if (spawning.crabs && spawning.crabWeight > 0) {
            sink.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(ModEntities.crab(),
                    groupSize(spawning.crabMinGroupSize, spawning.crabMaxGroupSize)), spawning.crabWeight);
        }
    }

    private static void addLobsterSpawns(SpawnSink sink) {
        CrustaceansConfig.Spawning spawning = CrustaceansConfig.getActive().spawning;
        if (spawning.lobsters && spawning.lobsterWeight > 0) {
            sink.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(ModEntities.lobster(),
                    groupSize(spawning.lobsterMinGroupSize, spawning.lobsterMaxGroupSize)), spawning.lobsterWeight);
        }
    }

    private static IntProvider groupSize(int min, int max) {
        int from = Math.max(1, min);
        return UniformInt.of(from, Math.max(from, max));
    }
}
