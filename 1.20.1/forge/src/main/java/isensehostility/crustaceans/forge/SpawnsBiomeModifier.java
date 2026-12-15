package isensehostility.crustaceans.forge;

import com.mojang.serialization.Codec;
import isensehostility.crustaceans.registry.ModSpawns;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

/** Adds crab and lobster spawns to the biomes in the spawn tags, using the current config. */
public record SpawnsBiomeModifier() implements BiomeModifier {

    public static final Codec<SpawnsBiomeModifier> CODEC = Codec.unit(SpawnsBiomeModifier::new);

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD) {
            ModSpawns.addSpawns(biome, builder.getMobSpawnSettings()::addSpawn);
        }
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
