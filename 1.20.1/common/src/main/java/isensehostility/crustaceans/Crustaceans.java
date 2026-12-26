package isensehostility.crustaceans;

import isensehostility.crustaceans.config.CrustaceansConfig;
import isensehostility.crustaceans.platform.ItemFactory;
import isensehostility.crustaceans.registry.ModBlocks;
import isensehostility.crustaceans.registry.ModEntities;
import isensehostility.crustaceans.registry.ModItems;
import isensehostility.crustaceans.registry.ModSounds;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.resources.ResourceLocation;

public final class Crustaceans {

    public static final String MOD_ID = "crustaceans";

    private Crustaceans() {
    }

    /**
     * Shared entry point, called by every loader through Balm. Natural spawns, spawn placements and
     * brewing are wired up per loader, since Balm for 1.20.1 has no API for them.
     */
    public static void initialize(ItemFactory itemFactory) {
        Balm.getConfig().registerConfig(CrustaceansConfig.class);
        ModSounds.initialize();
        ModBlocks.initialize();
        ModEntities.initialize();
        ModItems.initialize(itemFactory);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
