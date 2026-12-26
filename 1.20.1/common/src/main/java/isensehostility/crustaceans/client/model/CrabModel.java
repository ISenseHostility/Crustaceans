package isensehostility.crustaceans.client.model;

import isensehostility.crustaceans.entity.CrabEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

public class CrabModel extends HierarchicalModel<CrabEntity> {

    private final ModelPart root;

    public CrabModel(ModelPart root) {
        this.root = root;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(CrabEntity crab, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        animateWalk(CrabAnimations.WALK, limbSwing, limbSwingAmount, 3.0F, 2.5F);
        // The claw animations add to the walk: a crab can snap and clack on the move.
        animate(crab.pinchAnimationState, CrabAnimations.PINCH, ageInTicks);
        animate(crab.clackAnimationState, CrabAnimations.CLACK, ageInTicks);
        animate(crab.danceAnimationState, CrabAnimations.DANCE, ageInTicks);
    }
}
