package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * The advancements for things no vanilla trigger notices. Their one criterion can't be met by itself
 * (minecraft:impossible); the mod grants it when the thing happens.
 */
public final class ModAdvancements {

    /** Taking a catch out of a crab pot. */
    public static final ResourceLocation CRAB_POT_CATCH = Crustaceans.id("husbandry/crab_pot_catch");
    /** Being near a crab that dances to a jukebox. */
    public static final ResourceLocation DANCING_CRAB = Crustaceans.id("husbandry/dancing_crab");

    /** The name of the criterion in those advancements. */
    private static final String CRITERION = "done";

    private ModAdvancements() {
    }

    /** Grants the advancement. Nothing happens if the player has it already or a data pack removed it. */
    public static void award(ServerPlayer player, ResourceLocation id) {
        AdvancementHolder advancement = player.server.getAdvancements().get(id);
        if (advancement != null) {
            player.getAdvancements().award(advancement, CRITERION);
        }
    }
}
