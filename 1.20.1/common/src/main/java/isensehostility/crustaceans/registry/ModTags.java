package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** The mod's tags. Data packs can change what each one holds. */
public final class ModTags {

    public static final TagKey<Biome> SPAWNS_CRABS = TagKey.create(Registries.BIOME, Crustaceans.id("spawns_crabs"));
    public static final TagKey<Biome> SPAWNS_LOBSTERS = TagKey.create(Registries.BIOME, Crustaceans.id("spawns_lobsters"));

    /** Items crabs follow and breed on. */
    public static final TagKey<Item> CRAB_FOOD = TagKey.create(Registries.ITEM, Crustaceans.id("crab_food"));
    /** Items lobsters follow and breed on. */
    public static final TagKey<Item> LOBSTER_FOOD = TagKey.create(Registries.ITEM, Crustaceans.id("lobster_food"));

    /** Items that go into a crab pot as bait. */
    public static final TagKey<Item> CRAB_POT_BAIT = TagKey.create(Registries.ITEM, Crustaceans.id("crab_pot_bait"));

    /** The ground crabs like to walk on (sand), which keeps them on the beach. */
    public static final TagKey<Block> CRAB_PREFERRED_GROUND = TagKey.create(Registries.BLOCK, Crustaceans.id("crab_preferred_ground"));

    /** The ground crabs can spawn on, in the biomes of {@link #SPAWNS_CRABS}. */
    public static final TagKey<Block> CRABS_SPAWNABLE_ON = TagKey.create(Registries.BLOCK, Crustaceans.id("crabs_spawnable_on"));

    private ModTags() {
    }
}
