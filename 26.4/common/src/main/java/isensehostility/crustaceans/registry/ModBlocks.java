package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.block.CrabPotBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/** The mod's blocks. Their items are in {@link ModItems}. */
public final class ModBlocks {

    private static Supplier<Block> crabPot;

    private ModBlocks() {
    }

    /** Registers one block and returns a way to get it once it exists. */
    @FunctionalInterface
    public interface Registrar {
        Supplier<Block> register(String name, Function<BlockBehaviour.Properties, Block> constructor, UnaryOperator<BlockBehaviour.Properties> properties);
    }

    public static void initialize(Registrar blocks) {
        crabPot = blocks.register("crab_pot", CrabPotBlock::new, properties -> properties
                .mapColor(MapColor.WOOD)
                .strength(1.0F)
                .sound(BlockSoundSets.WOOD)
                .noOcclusion()
                .pushReaction(PushReaction.POPPED));
    }

    public static Block crabPot() {
        return crabPot.get();
    }
}
