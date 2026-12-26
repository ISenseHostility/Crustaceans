package isensehostility.crustaceans.client;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.model.CrabModelGeometry;
import isensehostility.crustaceans.client.model.LobsterModelGeometry;
import isensehostility.crustaceans.client.renderer.CrabRenderer;
import isensehostility.crustaceans.client.renderer.LobsterRenderer;
import isensehostility.crustaceans.registry.ModBlocks;
import isensehostility.crustaceans.registry.ModEntities;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.api.client.rendering.BalmRenderers;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.RenderType;

public final class CrustaceansClient {

    public static ModelLayerLocation CRAB_LAYER;
    public static ModelLayerLocation LOBSTER_LAYER;

    private CrustaceansClient() {
    }

    public static void initialize() {
        BalmRenderers renderers = BalmClient.getRenderers();
        CRAB_LAYER = renderers.registerModel(Crustaceans.id("crab"), CrabModelGeometry::createBodyLayer);
        LOBSTER_LAYER = renderers.registerModel(Crustaceans.id("lobster"), LobsterModelGeometry::createBodyLayer);
        renderers.registerEntityRenderer(Crustaceans.id("crab"), ModEntities::crab, CrabRenderer::new);
        renderers.registerEntityRenderer(Crustaceans.id("lobster"), ModEntities::lobster, LobsterRenderer::new);
        // The netting has holes.
        renderers.setBlockRenderType(() -> ModBlocks.CRAB_POT.get(), RenderType.cutout());
    }
}
