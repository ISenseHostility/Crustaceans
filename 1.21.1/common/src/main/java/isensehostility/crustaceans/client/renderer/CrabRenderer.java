package isensehostility.crustaceans.client.renderer;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import isensehostility.crustaceans.client.model.CrabModel;
import isensehostility.crustaceans.entity.CrabEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CrabRenderer extends MobRenderer<CrabEntity, CrabModel> {

    private static final ResourceLocation[] TEXTURES = {
            Crustaceans.id("textures/entity/crab.png"),
            Crustaceans.id("textures/entity/crab_orange.png"),
            Crustaceans.id("textures/entity/crab_yellow.png")
    };

    public CrabRenderer(EntityRendererProvider.Context context) {
        super(context, new CrabModel(context.bakeLayer(CrustaceansClient.CRAB_LAYER)), 0.4F);
    }

    // Babies are drawn at half size. (LivingEntityRenderer only uses getScale, the scale attribute.)
    @Override
    protected void scale(CrabEntity crab, PoseStack poseStack, float partialTick) {
        float scale = crab.getAgeScale();
        poseStack.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(CrabEntity crab) {
        return TEXTURES[crab.getVariant().getId()];
    }
}
