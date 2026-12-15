package isensehostility.crustaceans.registry;

import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;

public final class ModBrewing {

    private ModBrewing() {
    }

    /**
     * Awkward Potion + Claw = Potion of Water Breathing. Vanilla mixes cover regular, splash and
     * lingering potions alike. Each loader calls this from its own brewing registration hook.
     */
    public static void register(PotionBrewing.Builder builder) {
        builder.addMix(Potions.AWKWARD, ModItems.CLAW.asItemLike().asItem(), Potions.WATER_BREATHING);
    }
}
