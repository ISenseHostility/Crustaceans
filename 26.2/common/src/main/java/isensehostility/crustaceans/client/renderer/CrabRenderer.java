package isensehostility.crustaceans.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import isensehostility.crustaceans.client.model.CrabModel;
import isensehostility.crustaceans.client.renderer.state.CrabRenderState;
import isensehostility.crustaceans.entity.CrabEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class CrabRenderer extends MobRenderer<CrabEntity, CrabRenderState, CrabModel> {

    private static final Identifier[] TEXTURES = {
            Crustaceans.id("textures/entity/crab.png"),
            Crustaceans.id("textures/entity/crab_orange.png"),
            Crustaceans.id("textures/entity/crab_yellow.png")
    };

    public CrabRenderer(EntityRendererProvider.Context context) {
        super(context, new CrabModel(context.bakeLayer(CrustaceansClient.CRAB_LAYER)), 0.4F);
    }

    @Override
    public CrabRenderState createRenderState() {
        return new CrabRenderState();
    }

    @Override
    public void extractRenderState(CrabEntity crab, CrabRenderState state, float partialTick) {
        super.extractRenderState(crab, state, partialTick);
        state.variant = crab.getVariant();
        state.pinchAnimationState.copyFrom(crab.pinchAnimationState);
        state.clackAnimationState.copyFrom(crab.clackAnimationState);
        state.danceAnimationState.copyFrom(crab.danceAnimationState);
    }

    // Babies are drawn at half size. (Vanilla mobs use separate baby models instead.)
    @Override
    protected void scale(CrabRenderState state, PoseStack poseStack) {
        poseStack.scale(state.ageScale, state.ageScale, state.ageScale);
    }

    @Override
    public Identifier getTextureLocation(CrabRenderState state) {
        return TEXTURES[state.variant.getId()];
    }
}
