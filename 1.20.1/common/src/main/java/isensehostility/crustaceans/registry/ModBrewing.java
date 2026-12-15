package isensehostility.crustaceans.registry;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;

/** Awkward Potion + Claw = Potion of Water Breathing, for regular, splash and lingering potions. */
public final class ModBrewing {

    private ModBrewing() {
    }

    public static boolean isInput(ItemStack stack) {
        return (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION))
                && PotionUtils.getPotion(stack) == Potions.AWKWARD;
    }

    public static boolean isIngredient(ItemStack stack) {
        return stack.is(ModItems.CLAW.get());
    }

    /** Keeps the bottle type of the input, so splash stays splash and lingering stays lingering. */
    public static ItemStack getOutput(ItemStack input, ItemStack ingredient) {
        if (!isInput(input) || !isIngredient(ingredient)) {
            return ItemStack.EMPTY;
        }
        return PotionUtils.setPotion(new ItemStack(input.getItem()), Potions.WATER_BREATHING);
    }
}
