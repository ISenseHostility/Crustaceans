package isensehostility.crustaceans.neoforge;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.platform.VanillaItemFactory;
import isensehostility.crustaceans.client.CrustaceansClient;
import isensehostility.crustaceans.registry.ModBrewing;
import isensehostility.crustaceans.registry.ModDispenserBehaviors;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

@Mod(Crustaceans.MOD_ID)
public class NeoForgeCrustaceans {

    public NeoForgeCrustaceans(IEventBus modEventBus, Dist dist) {
        NeoForgeLoadContext context = new NeoForgeLoadContext(modEventBus);
        Balm.initializeMod(Crustaceans.MOD_ID, context, registrars -> Crustaceans.initialize(registrars, VanillaItemFactory.INSTANCE));
        if (dist.isClient()) {
            BalmClient.initializeMod(Crustaceans.MOD_ID, context, CrustaceansClient::initialize);
        }
        NeoForge.EVENT_BUS.addListener(NeoForgeCrustaceans::registerBrewingRecipes);
        modEventBus.addListener(NeoForgeCrustaceans::commonSetup);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModDispenserBehaviors::register);
    }

    private static void registerBrewingRecipes(RegisterBrewingRecipesEvent event) {
        ModBrewing.register(event.getBuilder());
    }
}
