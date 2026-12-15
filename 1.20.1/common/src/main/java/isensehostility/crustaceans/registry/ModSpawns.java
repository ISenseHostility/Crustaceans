package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.config.CrustaceansConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;

import java.util.function.BiConsumer;

public final class ModSpawns {

    private ModSpawns() {
    }

    /**
     * Adds the natural spawns for one biome, if it is in one of the spawn tags. Each loader calls this
     * while the server builds its biomes, so config changes apply after a restart.
     */
    public static void addSpawns(Holder<Biome> biome, BiConsumer<MobCategory, MobSpawnSettings.SpawnerData> spawns) {
        CrustaceansConfig.Spawning spawning = CrustaceansConfig.getActive().spawning;
        if (spawning.crabs && spawning.crabWeight > 0 && biome.is(ModTags.SPAWNS_CRABS)) {
            spawns.accept(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(ModEntities.crab(),
                    spawning.crabWeight, minGroup(spawning.crabMinGroupSize), maxGroup(spawning.crabMinGroupSize, spawning.crabMaxGroupSize)));
        }
        if (spawning.lobsters && spawning.lobsterWeight > 0 && biome.is(ModTags.SPAWNS_LOBSTERS)) {
            spawns.accept(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(ModEntities.lobster(),
                    spawning.lobsterWeight, minGroup(spawning.lobsterMinGroupSize), maxGroup(spawning.lobsterMinGroupSize, spawning.lobsterMaxGroupSize)));
        }
    }

    private static int minGroup(int min) {
        return Math.max(1, min);
    }

    private static int maxGroup(int min, int max) {
        return Math.max(minGroup(min), max);
    }
}
