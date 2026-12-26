package isensehostility.crustaceans.client;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.item.BucketVariantProperty;
import isensehostility.crustaceans.client.model.CrabModelGeometry;
import isensehostility.crustaceans.client.model.LobsterModelGeometry;
import isensehostility.crustaceans.client.renderer.CrabRenderer;
import isensehostility.crustaceans.client.renderer.LobsterRenderer;
import isensehostility.crustaceans.registry.ModEntities;
import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.minecraft.client.model.geom.ModelLayerLocation;

public final class CrustaceansClient {

    public static ModelLayerLocation CRAB_LAYER;
    public static ModelLayerLocation LOBSTER_LAYER;

    private CrustaceansClient() {
    }

    public static void initialize(BalmClientRegistrars registrars) {
        registrars.modelLayers(layers -> {
            CRAB_LAYER = layers.register(Crustaceans.id("crab"), CrabModelGeometry::createBodyLayer);
            LOBSTER_LAYER = layers.register(Crustaceans.id("lobster"), LobsterModelGeometry::createBodyLayer);
        });
        registrars.entityRenderers(renderers -> {
            renderers.register(ModEntities.CRAB.asHolder(), CrabRenderer::new);
            renderers.register(ModEntities.LOBSTER.asHolder(), LobsterRenderer::new);
        });
        registrars.rangeSelectItemModelProperties(properties ->
                properties.register(Crustaceans.id("bucket_variant"), BucketVariantProperty.CODEC));
    }
}
