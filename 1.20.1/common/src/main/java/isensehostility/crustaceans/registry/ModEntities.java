package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.entity.CrabEntity;
import isensehostility.crustaceans.entity.LobsterEntity;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {

    public static DeferredObject<EntityType<CrabEntity>> CRAB;
    public static DeferredObject<EntityType<LobsterEntity>> LOBSTER;

    private ModEntities() {
    }

    public static void initialize() {
        // Crabs are creatures, like turtles: they share the land animals' mob cap instead of the fishes',
        // also spawn as beaches generate, and stay put instead of despawning.
        CRAB = Balm.getEntities().registerEntity(Crustaceans.id("crab"),
                EntityType.Builder.of(CrabEntity::new, MobCategory.CREATURE).sized(0.8F, 0.4F).clientTrackingRange(8),
                CrabEntity::createAttributes);
        LOBSTER = Balm.getEntities().registerEntity(Crustaceans.id("lobster"),
                EntityType.Builder.of(LobsterEntity::new, MobCategory.WATER_AMBIENT).sized(0.8F, 0.3F).clientTrackingRange(8),
                LobsterEntity::createAttributes);
    }

    public static EntityType<CrabEntity> crab() {
        return CRAB.get();
    }

    public static EntityType<LobsterEntity> lobster() {
        return LOBSTER.get();
    }
}
