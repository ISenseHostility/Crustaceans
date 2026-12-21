package isensehostility.crustaceans.forge;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import isensehostility.crustaceans.forge.registry.ForgeRegistrars;
import isensehostility.crustaceans.platform.VanillaItemFactory;
import isensehostility.crustaceans.registry.ModDispenserBehaviors;
import isensehostility.crustaceans.registry.ModItems;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Crustaceans.MOD_ID)
public class ForgeCrustaceans {

    public ForgeCrustaceans(FMLJavaModLoadingContext loadingContext) {
        BusGroup modBusGroup = loadingContext.getModBusGroup();
        ForgeLoadContext context = new ForgeLoadContext(modBusGroup);
        // Entity types, items and the creative tab go through Forge's own registers (see ForgeRegistrars).
        ForgeRegistrars registrars = new ForgeRegistrars(Crustaceans.MOD_ID, modBusGroup);
        Balm.initializeMod(Crustaceans.MOD_ID, context, balmRegistrars -> Crustaceans.initialize(registrars, VanillaItemFactory.INSTANCE));
        ModItems.addToVanillaCreativeModeTabs();
        if (FMLEnvironment.dist.isClient()) {
            BalmClient.initializeMod(Crustaceans.MOD_ID, context, CrustaceansClient::initialize);
        }
        FMLCommonSetupEvent.getBus(modBusGroup).addListener(ForgeCrustaceans::commonSetup);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModDispenserBehaviors::register);
    }
}
