package isensehostility.crustaceans.client.renderer;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import isensehostility.crustaceans.client.model.LobsterModel;
import isensehostility.crustaceans.entity.LobsterEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LobsterRenderer extends MobRenderer<LobsterEntity, LobsterModel> {

    private static final ResourceLocation[] TEXTURES = {
            Crustaceans.id("textures/entity/lobster.png"),
            Crustaceans.id("textures/entity/lobster_blue.png"),
            Crustaceans.id("textures/entity/lobster_brown.png")
    };

    public LobsterRenderer(EntityRendererProvider.Context context) {
        super(context, new LobsterModel(context.bakeLayer(CrustaceansClient.LOBSTER_LAYER)), 0.4F);
    }

    @Override
    protected void scale(LobsterEntity lobster, PoseStack poseStack, float partialTick) {
        if (lobster.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(LobsterEntity lobster) {
        return TEXTURES[lobster.getVariant().getId()];
    }
}
