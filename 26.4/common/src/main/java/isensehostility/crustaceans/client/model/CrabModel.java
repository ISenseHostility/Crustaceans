package isensehostility.crustaceans.client.model;

import isensehostility.crustaceans.client.renderer.state.CrabRenderState;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

public class CrabModel extends EntityModel<CrabRenderState> {

    private final KeyframeAnimation walkAnimation;

    public CrabModel(ModelPart root) {
        super(root);
        this.walkAnimation = CrabAnimations.WALK.bake(root);
    }

    @Override
    public void setupAnim(CrabRenderState state) {
        super.setupAnim(state);
        walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 3.0F, 2.5F);
    }
}
