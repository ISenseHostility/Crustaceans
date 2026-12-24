package isensehostility.crustaceans.client.model;

import isensehostility.crustaceans.entity.LobsterEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

public class LobsterModel extends HierarchicalModel<LobsterEntity> {

    private final ModelPart root;

    public LobsterModel(ModelPart root) {
        this.root = root;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(LobsterEntity lobster, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        animateWalk(LobsterAnimations.WALK, limbSwing, limbSwingAmount, 3.0F, 2.5F);
        animate(lobster.pinchAnimationState, LobsterAnimations.PINCH, ageInTicks);
        animate(lobster.clackAnimationState, LobsterAnimations.CLACK, ageInTicks);
    }
}
