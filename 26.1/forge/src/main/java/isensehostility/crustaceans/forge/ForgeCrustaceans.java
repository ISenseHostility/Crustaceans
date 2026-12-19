package isensehostility.crustaceans.forge;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import isensehostility.crustaceans.platform.VanillaItemFactory;
import isensehostility.crustaceans.registry.ModBrewing;
import isensehostility.crustaceans.registry.ModDispenserBehaviors;
import isensehostility.crustaceans.registry.ModItems;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import net.minecraftforge.event.brewing.BrewingRecipeRegisterEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Crustaceans.MOD_ID)
public class ForgeCrustaceans {

    public ForgeCrustaceans(FMLJavaModLoadingContext loadingContext) {
        ForgeLoadContext context = new ForgeLoadContext(loadingContext.getModBusGroup());
        // Forge fires registry events in vanilla order (entity types before items), like the other loaders.
        Balm.initializeMod(Crustaceans.MOD_ID, context, registrars -> Crustaceans.initialize(registrars, VanillaItemFactory.INSTANCE));
        ModItems.addToVanillaCreativeModeTabs();
        if (FMLEnvironment.dist.isClient()) {
            BalmClient.initializeMod(Crustaceans.MOD_ID, context, CrustaceansClient::initialize);
        }
        BrewingRecipeRegisterEvent.BUS.addListener(ForgeCrustaceans::registerBrewingRecipes);
        FMLCommonSetupEvent.getBus(loadingContext.getModBusGroup()).addListener(ForgeCrustaceans::commonSetup);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModDispenserBehaviors::register);
    }

    private static void registerBrewingRecipes(BrewingRecipeRegisterEvent event) {
        ModBrewing.register(event.getBuilder());
    }
}
