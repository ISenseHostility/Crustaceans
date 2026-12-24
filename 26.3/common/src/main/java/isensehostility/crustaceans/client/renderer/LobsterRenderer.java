package isensehostility.crustaceans.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import isensehostility.crustaceans.client.model.LobsterModel;
import isensehostility.crustaceans.client.renderer.state.LobsterRenderState;
import isensehostility.crustaceans.entity.LobsterEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class LobsterRenderer extends MobRenderer<LobsterEntity, LobsterRenderState, LobsterModel> {

    private static final Identifier[] TEXTURES = {
            Crustaceans.id("textures/entity/lobster.png"),
            Crustaceans.id("textures/entity/lobster_blue.png"),
            Crustaceans.id("textures/entity/lobster_brown.png")
    };

    public LobsterRenderer(EntityRendererProvider.Context context) {
        super(context, new LobsterModel(context.bakeLayer(CrustaceansClient.LOBSTER_LAYER)), 0.4F);
    }

    @Override
    public LobsterRenderState createRenderState() {
        return new LobsterRenderState();
    }

    @Override
    public void extractRenderState(LobsterEntity lobster, LobsterRenderState state, float partialTick) {
        super.extractRenderState(lobster, state, partialTick);
        state.variant = lobster.getVariant();
        state.pinchAnimationState.copyFrom(lobster.pinchAnimationState);
        state.clackAnimationState.copyFrom(lobster.clackAnimationState);
    }

    // Babies are drawn at half size. (Vanilla mobs use separate baby models instead.)
    @Override
    protected void scale(LobsterRenderState state, PoseStack poseStack) {
        poseStack.scale(state.ageScale, state.ageScale, state.ageScale);
    }

    @Override
    public Identifier getTextureLocation(LobsterRenderState state) {
        return TEXTURES[state.variant.getId()];
    }
}
