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
     * while the server builds its biomes, so config changes apply after a restart. Each spawn goes in
     * its entity type's own category: creature for crabs (like turtles, so they also spawn as the world
     * generates), water ambient for lobsters.
     */
    public static void addSpawns(Holder<Biome> biome, BiConsumer<MobCategory, MobSpawnSettings.SpawnerData> spawns) {
        CrustaceansConfig.Spawning spawning = CrustaceansConfig.getActive().spawning;
        int crabWeight = CrustaceansConfig.Spawning.weight(spawning.crabWeight);
        if (spawning.crabs && crabWeight > 0 && biome.is(ModTags.SPAWNS_CRABS)) {
            spawns.accept(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(ModEntities.crab(),
                    crabWeight, minGroup(spawning.crabMinGroupSize), maxGroup(spawning.crabMinGroupSize, spawning.crabMaxGroupSize)));
        }
        int lobsterWeight = CrustaceansConfig.Spawning.weight(spawning.lobsterWeight);
        if (spawning.lobsters && lobsterWeight > 0 && biome.is(ModTags.SPAWNS_LOBSTERS)) {
            spawns.accept(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(ModEntities.lobster(),
                    lobsterWeight, minGroup(spawning.lobsterMinGroupSize), maxGroup(spawning.lobsterMinGroupSize, spawning.lobsterMaxGroupSize)));
        }
    }

    private static int minGroup(int min) {
        return CrustaceansConfig.Spawning.groupSize(min);
    }

    private static int maxGroup(int min, int max) {
        return Math.max(minGroup(min), CrustaceansConfig.Spawning.groupSize(max));
    }
}
