package isensehostility.crustaceans.client.model;

import isensehostility.crustaceans.client.renderer.state.LobsterRenderState;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

public class LobsterModel extends EntityModel<LobsterRenderState> {

    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation pinchAnimation;
    private final KeyframeAnimation clackAnimation;

    public LobsterModel(ModelPart root) {
        super(root);
        this.walkAnimation = LobsterAnimations.WALK.bake(root);
        this.pinchAnimation = LobsterAnimations.PINCH.bake(root);
        this.clackAnimation = LobsterAnimations.CLACK.bake(root);
    }

    @Override
    public void setupAnim(LobsterRenderState state) {
        super.setupAnim(state);
        walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 3.0F, 2.5F);
        pinchAnimation.apply(state.pinchAnimationState, state.ageInTicks);
        clackAnimation.apply(state.clackAnimationState, state.ageInTicks);
    }
}
