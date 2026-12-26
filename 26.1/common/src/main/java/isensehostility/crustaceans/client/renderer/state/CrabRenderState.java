package isensehostility.crustaceans.client.renderer.state;

import isensehostility.crustaceans.entity.CrabEntity;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class CrabRenderState extends LivingEntityRenderState {

    public CrabEntity.Variant variant = CrabEntity.Variant.RED;
    public final AnimationState pinchAnimationState = new AnimationState();
    public final AnimationState clackAnimationState = new AnimationState();
    public final AnimationState danceAnimationState = new AnimationState();
}
