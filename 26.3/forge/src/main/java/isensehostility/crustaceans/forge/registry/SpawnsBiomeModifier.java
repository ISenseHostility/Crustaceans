package isensehostility.crustaceans.forge.registry;

import com.mojang.serialization.MapCodec;
import isensehostility.crustaceans.registry.ModSpawns;
import net.minecraft.core.Holder;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.modifier.MobSpawnSettingsModifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.MobSpawnSettingsBuilder;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Adds the natural spawns on Forge. From 26.3 a biome's spawns are an environment attribute and
 * Balm's Forge build refuses to add any, so this biome modifier (applied by
 * data/crustaceans/forge/biome_modifier/natural_spawns.json) adds them the way Forge's own
 * "forge:add_spawns" does, with the same config checks as the other loaders.
 */
final class SpawnsBiomeModifier implements BiomeModifier {

    private static final SpawnsBiomeModifier INSTANCE = new SpawnsBiomeModifier();
    private static final MapCodec<SpawnsBiomeModifier> CODEC = MapCodec.unit(INSTANCE);

    private SpawnsBiomeModifier() {
    }

    static void register(String namespace, BusGroup modBusGroup) {
        DeferredRegister<MapCodec<? extends BiomeModifier>> serializers = DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, namespace);
        serializers.register("natural_spawns", () -> CODEC);
        serializers.register(modBusGroup);
    }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD) {
            return;
        }
        var entry = builder.attributes().get(EnvironmentAttributes.NATURAL_MOB_SPAWNS);
        MobSpawnSettings current;
        if (entry == null) {
            current = MobSpawnSettings.EMPTY;
        } else if (entry.modifier() == MobSpawnSettingsModifier.overlay()) {
            current = entry.cast(MobSpawnSettingsModifier.overlay());
        } else {
            return; // the biome replaces the spawn list outright; leave it as it is
        }
        MobSpawnSettingsBuilder spawns = new MobSpawnSettingsBuilder(current);
        boolean[] added = {false};
        ModSpawns.addSpawns(biome, (category, spawner, weight) -> {
            spawns.addSpawn(spawner.type(), category, weight, spawner.count());
            added[0] = true;
        });
        if (added[0]) {
            builder.attributes().modify(EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettingsModifier.overlay(), spawns.build());
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
