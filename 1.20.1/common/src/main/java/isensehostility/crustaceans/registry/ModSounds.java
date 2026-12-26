package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.sounds.SoundEvent;

/**
 * The mod's sound events, registered through Balm. assets/crustaceans/sounds.json gives each one its
 * subtitle and the sounds it plays; resource packs can replace those without touching the code.
 */
public final class ModSounds {

    public static DeferredObject<SoundEvent> CRAB_HURT;
    public static DeferredObject<SoundEvent> CRAB_DEATH;
    public static DeferredObject<SoundEvent> CRAB_STEP;
    public static DeferredObject<SoundEvent> CRAB_PINCH;
    public static DeferredObject<SoundEvent> CRAB_AMBIENT;
    public static DeferredObject<SoundEvent> LOBSTER_HURT;
    public static DeferredObject<SoundEvent> LOBSTER_DEATH;
    public static DeferredObject<SoundEvent> LOBSTER_STEP;
    public static DeferredObject<SoundEvent> LOBSTER_PINCH;
    public static DeferredObject<SoundEvent> LOBSTER_AMBIENT;
    public static DeferredObject<SoundEvent> CRAB_POT_BAIT;
    public static DeferredObject<SoundEvent> CRAB_POT_CATCH;
    public static DeferredObject<SoundEvent> CRAB_POT_COLLECT;
    public static DeferredObject<SoundEvent> CRAB_BUCKET_FILL;
    public static DeferredObject<SoundEvent> LOBSTER_BUCKET_FILL;

    private ModSounds() {
    }

    public static void initialize() {
        CRAB_HURT = register("entity.crab.hurt");
        CRAB_DEATH = register("entity.crab.death");
        CRAB_STEP = register("entity.crab.step");
        CRAB_PINCH = register("entity.crab.pinch");
        CRAB_AMBIENT = register("entity.crab.ambient");
        LOBSTER_HURT = register("entity.lobster.hurt");
        LOBSTER_DEATH = register("entity.lobster.death");
        LOBSTER_STEP = register("entity.lobster.step");
        LOBSTER_PINCH = register("entity.lobster.pinch");
        LOBSTER_AMBIENT = register("entity.lobster.ambient");
        CRAB_POT_BAIT = register("block.crab_pot.bait");
        CRAB_POT_CATCH = register("block.crab_pot.catch");
        CRAB_POT_COLLECT = register("block.crab_pot.collect");
        CRAB_BUCKET_FILL = register("item.bucket.fill_crab");
        LOBSTER_BUCKET_FILL = register("item.bucket.fill_lobster");
    }

    private static DeferredObject<SoundEvent> register(String name) {
        return Balm.getSounds().register(Crustaceans.id(name));
    }
}
