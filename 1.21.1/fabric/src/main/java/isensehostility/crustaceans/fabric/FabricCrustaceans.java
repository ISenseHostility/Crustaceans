package isensehostility.crustaceans.fabric;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.platform.VanillaItemFactory;
import isensehostility.crustaceans.registry.ModBrewing;
import isensehostility.crustaceans.registry.ModDispenserBehaviors;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;

public class FabricCrustaceans implements ModInitializer {

    @Override
    public void onInitialize() {
        Balm.initializeMod(Crustaceans.MOD_ID, EmptyLoadContext.INSTANCE, registrars -> Crustaceans.initialize(registrars, VanillaItemFactory.INSTANCE));
        FabricBrewingRecipeRegistryBuilder.BUILD.register(ModBrewing::register);
        ModDispenserBehaviors.register();
    }
}
