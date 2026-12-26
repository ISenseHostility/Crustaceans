package isensehostility.crustaceans;

import isensehostility.crustaceans.config.CrustaceansConfig;
import isensehostility.crustaceans.platform.ItemFactory;
import isensehostility.crustaceans.platform.ModRegistrars;
import isensehostility.crustaceans.registry.ModBlocks;
import isensehostility.crustaceans.registry.ModEntities;
import isensehostility.crustaceans.registry.ModItems;
import isensehostility.crustaceans.registry.ModSounds;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.resources.Identifier;

public final class Crustaceans {

    public static final String MOD_ID = "crustaceans";

    private Crustaceans() {
    }

    /**
     * Shared entry point, called by every loader through Balm. Blocks and entity types are
     * registered before items; the item factory covers loaders that still create items first.
     */
    public static void initialize(BalmRegistrars registrars, ItemFactory itemFactory) {
        initialize(ModRegistrars.of(registrars), itemFactory);
    }

    /** Same, with the sound events, blocks, entity types, items, creative tab and spawns going to the given registrars. */
    public static void initialize(ModRegistrars registrars, ItemFactory itemFactory) {
        Balm.config().registerConfig(CrustaceansConfig.class);
        registrars.soundEvents(ModSounds::initialize);
        registrars.blocks(ModBlocks::initialize);
        registrars.entityTypes(ModEntities::initialize);
        registrars.items(items -> ModItems.initialize(items, itemFactory));
        registrars.creativeModeTabs(ModItems::initializeCreativeModeTabs);
        registrars.naturalSpawns();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
