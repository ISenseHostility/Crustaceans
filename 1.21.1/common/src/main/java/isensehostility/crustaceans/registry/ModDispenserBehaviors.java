package isensehostility.crustaceans.registry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * Lets dispensers empty crab and lobster buckets the way they empty fish buckets: the creature is
 * released with its water and an empty bucket is left behind. Vanilla only does this for its own
 * buckets. Each loader calls {@link #register()} once the items exist.
 */
public final class ModDispenserBehaviors {

    private ModDispenserBehaviors() {
    }

    public static void register() {
        DispenseItemBehavior releaseCreature = new DefaultDispenseItemBehavior() {
            private final DefaultDispenseItemBehavior dropItem = new DefaultDispenseItemBehavior();

            @Override
            public ItemStack execute(BlockSource source, ItemStack stack) {
                DispensibleContainerItem bucket = (DispensibleContainerItem) stack.getItem();
                BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                Level level = source.level();
                if (bucket.emptyContents(null, level, target, null)) {
                    bucket.checkExtraContent(null, level, stack, target);
                    return consumeWithRemainder(source, stack, new ItemStack(Items.BUCKET));
                }
                return dropItem.dispense(source, stack);
            }
        };
        DispenserBlock.registerBehavior(ModItems.CRAB_BUCKET.asItemLike(), releaseCreature);
        DispenserBlock.registerBehavior(ModItems.LOBSTER_BUCKET.asItemLike(), releaseCreature);
    }
}
