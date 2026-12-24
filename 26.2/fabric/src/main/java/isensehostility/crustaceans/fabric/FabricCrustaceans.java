package isensehostility.crustaceans.fabric;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.platform.VanillaItemFactory;
import isensehostility.crustaceans.registry.ModBrewing;
import isensehostility.crustaceans.registry.ModDispenserBehaviors;
import isensehostility.crustaceans.registry.ModItems;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.registry.FabricPotionBrewingBuilder;

public class FabricCrustaceans implements ModInitializer {

    @Override
    public void onInitialize() {
        FabricConfigUpgrade.addMissingOptions(FabricLoader.getInstance().getConfigDir().resolve(Crustaceans.MOD_ID + "-common.toml"));
        Balm.initializeMod(Crustaceans.MOD_ID, FabricLoadContext.INSTANCE, registrars -> Crustaceans.initialize(registrars, VanillaItemFactory.INSTANCE));
        ModItems.addToVanillaCreativeModeTabs();
        FabricPotionBrewingBuilder.BUILD.register(ModBrewing::register);
        ModDispenserBehaviors.register();
    }
}
