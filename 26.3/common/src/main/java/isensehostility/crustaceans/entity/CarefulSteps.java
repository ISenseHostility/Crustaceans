package isensehostility.crustaceans.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Blocks that crabs and lobsters step on as carefully as a sneaking player does, so that nothing happens:
 * turtle eggs, which they share the beach with, and magma under water, which is all over the sea floor.
 */
final class CarefulSteps {

    private CarefulSteps() {
    }

    /** Whether the entity stands on such a block. On land, magma hurts as usual. */
    static boolean areNeeded(Entity entity) {
        BlockState ground = entity.getBlockStateOn();
        return isTurtleEgg(ground) || (ground.getBlock() instanceof MagmaBlock && entity.isInWater());
    }

    /** Turtle eggs, those of other mods included. */
    static boolean isTurtleEgg(BlockState state) {
        return state.getBlock() instanceof TurtleEggBlock;
    }
}
