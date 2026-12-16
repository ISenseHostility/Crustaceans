package isensehostility.crustaceans.fabric;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ClientModInitializer;

public class FabricCrustaceansClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(Crustaceans.MOD_ID, FabricLoadContext.INSTANCE, CrustaceansClient::initialize);
    }
}
