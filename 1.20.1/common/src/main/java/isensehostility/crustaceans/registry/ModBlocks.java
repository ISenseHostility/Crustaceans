package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.block.CrabPotBlock;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** The mod's blocks. Their items are in {@link ModItems}. */
public final class ModBlocks {

    public static DeferredObject<Block> CRAB_POT;

    private ModBlocks() {
    }

    public static void initialize() {
        CRAB_POT = Balm.getBlocks().registerBlock(id -> new CrabPotBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(1.0F)
                .sound(SoundType.WOOD)
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY)), Crustaceans.id("crab_pot"));
    }
}
