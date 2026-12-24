package isensehostility.crustaceans.client.renderer.state;

import isensehostility.crustaceans.entity.LobsterEntity;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class LobsterRenderState extends LivingEntityRenderState {

    public LobsterEntity.Variant variant = LobsterEntity.Variant.RED;
    public final AnimationState pinchAnimationState = new AnimationState();
    public final AnimationState clackAnimationState = new AnimationState();
}
