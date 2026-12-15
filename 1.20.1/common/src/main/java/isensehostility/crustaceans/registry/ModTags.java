package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public final class ModTags {

    public static final TagKey<Biome> SPAWNS_CRABS = TagKey.create(Registries.BIOME, Crustaceans.id("spawns_crabs"));
    public static final TagKey<Biome> SPAWNS_LOBSTERS = TagKey.create(Registries.BIOME, Crustaceans.id("spawns_lobsters"));

    private ModTags() {
    }
}
