package isensehostility.crustaceans.forge;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import isensehostility.crustaceans.registry.ModBrewing;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.brewing.BrewingRecipeRegisterEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Crustaceans.MOD_ID)
public class ForgeCrustaceans {

    public ForgeCrustaceans(FMLJavaModLoadingContext loadingContext) {
        ForgeLoadContext context = new ForgeLoadContext(loadingContext.getModEventBus());
        Balm.initializeMod(Crustaceans.MOD_ID, context, registrars -> Crustaceans.initialize(registrars, new ForgeItemFactory()));
        if (FMLEnvironment.dist.isClient()) {
            BalmClient.initializeMod(Crustaceans.MOD_ID, context, CrustaceansClient::initialize);
        }
        MinecraftForge.EVENT_BUS.addListener(ForgeCrustaceans::registerBrewingRecipes);
    }

    private static void registerBrewingRecipes(BrewingRecipeRegisterEvent event) {
        ModBrewing.register(event.getBuilder());
    }
}
