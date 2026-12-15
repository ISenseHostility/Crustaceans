package isensehostility.crustaceans.fabric;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.blay09.mods.balm.api.client.BalmClient;
import net.fabricmc.api.ClientModInitializer;

public class FabricCrustaceansClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(Crustaceans.MOD_ID, EmptyLoadContext.INSTANCE, CrustaceansClient::initialize);
    }
}
