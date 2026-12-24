package isensehostility.crustaceans.fabric;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.platform.VanillaItemFactory;
import isensehostility.crustaceans.registry.ModBrewing;
import isensehostility.crustaceans.registry.ModDispenserBehaviors;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.fabricmc.loader.api.FabricLoader;

public class FabricCrustaceans implements ModInitializer {

    @Override
    public void onInitialize() {
        FabricConfigUpgrade.addMissingOptions(FabricLoader.getInstance().getConfigDir().resolve(Crustaceans.MOD_ID + "-common.toml"));
        Balm.initializeMod(Crustaceans.MOD_ID, EmptyLoadContext.INSTANCE, registrars -> Crustaceans.initialize(registrars, VanillaItemFactory.INSTANCE));
        FabricBrewingRecipeRegistryBuilder.BUILD.register(ModBrewing::register);
        ModDispenserBehaviors.register();
    }
}
