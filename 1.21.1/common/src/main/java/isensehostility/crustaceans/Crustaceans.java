package isensehostility.crustaceans;

import isensehostility.crustaceans.config.CrustaceansConfig;
import isensehostility.crustaceans.platform.ItemFactory;
import isensehostility.crustaceans.registry.ModBlocks;
import isensehostility.crustaceans.registry.ModEntities;
import isensehostility.crustaceans.registry.ModItems;
import isensehostility.crustaceans.registry.ModSounds;
import isensehostility.crustaceans.registry.ModSpawns;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

public final class Crustaceans {

    public static final String MOD_ID = "crustaceans";

    private Crustaceans() {
    }

    /**
     * Shared entry point, called by every loader through Balm. Sound events, blocks and entity types
     * are registered before items; the item factory covers loaders that still create items first.
     */
    public static void initialize(BalmRegistrars registrars, ItemFactory itemFactory) {
        Balm.getConfig().registerConfig(CrustaceansConfig.class);
        registrars.registrar(Registries.SOUND_EVENT,
                sounds -> ModSounds.initialize((name, sound) -> sounds.register(name, id -> sound)));
        registrars.blocks(ModBlocks::initialize);
        registrars.entityTypes(ModEntities::initialize);
        registrars.items(items -> ModItems.initialize(items, itemFactory));
        registrars.creativeModeTabs(ModItems::initializeCreativeModeTabs);
        ModItems.addToVanillaCreativeModeTabs();
        ModSpawns.initialize();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
