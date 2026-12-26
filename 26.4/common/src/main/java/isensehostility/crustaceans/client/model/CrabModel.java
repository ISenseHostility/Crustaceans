package isensehostility.crustaceans.client.model;

import isensehostility.crustaceans.client.renderer.state.CrabRenderState;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

public class CrabModel extends EntityModel<CrabRenderState> {

    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation pinchAnimation;
    private final KeyframeAnimation clackAnimation;
    private final KeyframeAnimation danceAnimation;

    public CrabModel(ModelPart root) {
        super(root);
        this.walkAnimation = CrabAnimations.WALK.bake(root);
        this.pinchAnimation = CrabAnimations.PINCH.bake(root);
        this.clackAnimation = CrabAnimations.CLACK.bake(root);
        this.danceAnimation = CrabAnimations.DANCE.bake(root);
    }

    @Override
    public void setupAnim(CrabRenderState state) {
        super.setupAnim(state);
        walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 3.0F, 2.5F);
        // The claw animations add to the walk: a crab can snap and clack on the move.
        pinchAnimation.apply(state.pinchAnimationState, state.ageInTicks);
        clackAnimation.apply(state.clackAnimationState, state.ageInTicks);
        danceAnimation.apply(state.danceAnimationState, state.ageInTicks);
    }
}
