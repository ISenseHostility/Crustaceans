package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.block.CrabPotBlock;
import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.blay09.mods.balm.world.level.block.BalmBlockRegistration;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** The mod's blocks. Their items are in {@link ModItems}. */
public final class ModBlocks {

    public static BalmBlockRegistration CRAB_POT;

    private ModBlocks() {
    }

    public static void initialize(BalmBlockRegistrar blocks) {
        CRAB_POT = blocks.register("crab_pot", CrabPotBlock::new, properties -> properties
                .mapColor(MapColor.WOOD)
                .strength(1.0F)
                .sound(SoundType.WOOD)
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY));
    }
}
