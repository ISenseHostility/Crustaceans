package isensehostility.crustaceans.neoforge;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import isensehostility.crustaceans.platform.VanillaItemFactory;
import isensehostility.crustaceans.registry.ModBrewing;
import isensehostility.crustaceans.registry.ModDispenserBehaviors;
import isensehostility.crustaceans.registry.ModItems;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

@Mod(Crustaceans.MOD_ID)
public class NeoForgeCrustaceans {

    public NeoForgeCrustaceans(ModContainer modContainer, IEventBus modEventBus, Dist dist) {
        NeoForgeLoadContext context = new NeoForgeLoadContext(modContainer, modEventBus);
        Balm.initializeMod(Crustaceans.MOD_ID, context, registrars -> Crustaceans.initialize(registrars, VanillaItemFactory.INSTANCE));
        if (dist.isClient()) {
            BalmClient.initializeMod(Crustaceans.MOD_ID, context, CrustaceansClient::initialize);
        }
        // A mod bus event; Balm's own creative tab callback registers it on the game bus, which NeoForge rejects.
        modEventBus.addListener(NeoForgeCrustaceans::addToVanillaTabs);
        NeoForge.EVENT_BUS.addListener(NeoForgeCrustaceans::registerBrewingRecipes);
        modEventBus.addListener(NeoForgeCrustaceans::commonSetup);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModDispenserBehaviors::register);
    }

    private static void addToVanillaTabs(BuildCreativeModeTabContentsEvent event) {
        ModItems.addToVanillaTab(event.getTabKey().identifier(), event);
    }

    private static void registerBrewingRecipes(RegisterBrewingRecipesEvent event) {
        ModBrewing.register(event.getBuilder());
    }
}
