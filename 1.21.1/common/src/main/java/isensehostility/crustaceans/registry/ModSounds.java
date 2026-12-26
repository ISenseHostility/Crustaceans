package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import net.minecraft.sounds.SoundEvent;

import java.util.List;

/**
 * The mod's sound events. assets/crustaceans/sounds.json gives each one its subtitle and the sounds
 * it plays; resource packs can replace those without touching the code.
 */
public final class ModSounds {

    public static final SoundEvent CRAB_HURT = create("entity.crab.hurt");
    public static final SoundEvent CRAB_DEATH = create("entity.crab.death");
    public static final SoundEvent CRAB_STEP = create("entity.crab.step");
    public static final SoundEvent CRAB_PINCH = create("entity.crab.pinch");
    public static final SoundEvent CRAB_AMBIENT = create("entity.crab.ambient");
    public static final SoundEvent LOBSTER_HURT = create("entity.lobster.hurt");
    public static final SoundEvent LOBSTER_DEATH = create("entity.lobster.death");
    public static final SoundEvent LOBSTER_STEP = create("entity.lobster.step");
    public static final SoundEvent LOBSTER_PINCH = create("entity.lobster.pinch");
    public static final SoundEvent LOBSTER_AMBIENT = create("entity.lobster.ambient");
    public static final SoundEvent CRAB_POT_BAIT = create("block.crab_pot.bait");
    public static final SoundEvent CRAB_POT_CATCH = create("block.crab_pot.catch");
    public static final SoundEvent CRAB_POT_COLLECT = create("block.crab_pot.collect");
    public static final SoundEvent CRAB_BUCKET_FILL = create("item.bucket.fill_crab");
    public static final SoundEvent LOBSTER_BUCKET_FILL = create("item.bucket.fill_lobster");

    private static final List<SoundEvent> ALL = List.of(
            CRAB_HURT, CRAB_DEATH, CRAB_STEP, CRAB_PINCH, CRAB_AMBIENT,
            LOBSTER_HURT, LOBSTER_DEATH, LOBSTER_STEP, LOBSTER_PINCH, LOBSTER_AMBIENT,
            CRAB_POT_BAIT, CRAB_POT_CATCH, CRAB_POT_COLLECT,
            CRAB_BUCKET_FILL, LOBSTER_BUCKET_FILL);

    private ModSounds() {
    }

    /** Receives each sound event with its name (the path of its id). */
    @FunctionalInterface
    public interface Registrar {
        void register(String name, SoundEvent sound);
    }

    public static void initialize(Registrar registrar) {
        for (SoundEvent sound : ALL) {
            registrar.register(sound.getLocation().getPath(), sound);
        }
    }

    private static SoundEvent create(String name) {
        return SoundEvent.createVariableRangeEvent(Crustaceans.id(name));
    }
}
