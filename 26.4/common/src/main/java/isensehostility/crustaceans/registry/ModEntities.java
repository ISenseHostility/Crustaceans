package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.entity.CrabEntity;
import isensehostility.crustaceans.entity.LobsterEntity;
import net.blay09.mods.balm.world.entity.BalmEntityTypeRegistrar;
import net.blay09.mods.balm.world.entity.BalmEntityTypeRegistration;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntities {

    public static BalmEntityTypeRegistration<CrabEntity> CRAB;
    public static BalmEntityTypeRegistration<LobsterEntity> LOBSTER;

    private ModEntities() {
    }

    public static void initialize(BalmEntityTypeRegistrar entityTypes) {
        // Crabs are creatures, like turtles: they share the land animals' mob cap instead of the fishes',
        // also spawn as beaches generate, and stay put instead of despawning.
        CRAB = entityTypes.register("crab", () -> EntityType.Builder.of(CrabEntity::new, MobCategory.CREATURE)
                        .sized(0.8F, 0.4F)
                        .clientTrackingRange(8))
                .withDefaultAttributes(() -> CrabEntity.createAttributes())
                .withSpawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.WORLD_SURFACE, () -> CrabEntity::checkCrabSpawnRules);

        LOBSTER = entityTypes.register("lobster", () -> EntityType.Builder.of(LobsterEntity::new, MobCategory.WATER_AMBIENT)
                        .sized(0.8F, 0.3F)
                        .clientTrackingRange(8))
                .withDefaultAttributes(() -> LobsterEntity.createAttributes())
                .withSpawnPlacement(SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, () -> LobsterEntity::checkLobsterSpawnRules);
    }

    public static EntityType<CrabEntity> crab() {
        return CRAB.asHolder().value();
    }

    public static EntityType<LobsterEntity> lobster() {
        return LOBSTER.asHolder().value();
    }
}
