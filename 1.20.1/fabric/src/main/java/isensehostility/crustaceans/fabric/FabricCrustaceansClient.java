package isensehostility.crustaceans.fabric;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import isensehostility.crustaceans.client.item.BucketVariantProperty;
import isensehostility.crustaceans.registry.ModItems;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.blay09.mods.balm.api.client.BalmClient;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.item.ItemProperties;

public class FabricCrustaceansClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(Crustaceans.MOD_ID, EmptyLoadContext.INSTANCE, CrustaceansClient::initialize);
        // Balm for 1.20.1 has no API for item properties. Fabric API makes this method accessible.
        ItemProperties.register(ModItems.CRAB_BUCKET.get(), BucketVariantProperty.ID, BucketVariantProperty.INSTANCE);
        ItemProperties.register(ModItems.LOBSTER_BUCKET.get(), BucketVariantProperty.ID, BucketVariantProperty.INSTANCE);
    }
}
