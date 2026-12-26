package isensehostility.crustaceans.forge;

import isensehostility.crustaceans.client.item.BucketVariantProperty;
import isensehostility.crustaceans.registry.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Client setup that Balm for 1.20.1 has no API for. Only loaded on clients. */
final class ForgeCrustaceansClient {

    private ForgeCrustaceansClient() {
    }

    static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(ModItems.CRAB_BUCKET.get(), BucketVariantProperty.ID, BucketVariantProperty.INSTANCE);
            ItemProperties.register(ModItems.LOBSTER_BUCKET.get(), BucketVariantProperty.ID, BucketVariantProperty.INSTANCE);
        });
    }
}
