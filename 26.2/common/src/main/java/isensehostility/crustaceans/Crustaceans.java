package isensehostility.crustaceans;

import isensehostility.crustaceans.config.CrustaceansConfig;
import isensehostility.crustaceans.platform.ItemFactory;
import isensehostility.crustaceans.registry.ModBlocks;
import isensehostility.crustaceans.registry.ModEntities;
import isensehostility.crustaceans.registry.ModItems;
import isensehostility.crustaceans.registry.ModSounds;
import isensehostility.crustaceans.registry.ModSpawns;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;

public final class Crustaceans {

    public static final String MOD_ID = "crustaceans";

    private Crustaceans() {
    }

    /**
     * Shared entry point, called by every loader through Balm. Sound events, blocks and entity types
     * are registered before items; the item factory covers loaders that still create items first.
     */
    public static void initialize(BalmRegistrars registrars, ItemFactory itemFactory) {
        Balm.config().registerConfig(CrustaceansConfig.class);
        registrars.registrar(Registries.SOUND_EVENT,
                sounds -> ModSounds.initialize((name, sound) -> sounds.register(name, id -> sound)));
        registrars.blocks(blocks -> ModBlocks.initialize(
                (name, constructor, properties) -> blocks.register(name, constructor, properties).asSupplier()));
        registrars.entityTypes(ModEntities::initialize);
        registrars.items(items -> ModItems.initialize(items, itemFactory));
        registrars.creativeModeTabs(ModItems::initializeCreativeModeTabs);
        ModSpawns.initialize();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
