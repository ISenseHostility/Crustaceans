package isensehostility.crustaceans.forge.registry;

import net.blay09.mods.balm.world.entity.BalmEntityTypeRegistrar;
import net.blay09.mods.balm.world.entity.BalmEntityTypeRegistration;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Registers entity types, their attributes and spawn placements with Forge directly. Balm's Forge
 * registrar for 26.3 and later asks Forge for an entity type's holder before Forge has registered the
 * type, which crashes; the registrations made here only ask for it once it is used.
 */
final class ForgeEntityTypeRegistrar implements BalmEntityTypeRegistrar {

    private final String namespace;
    private final DeferredRegister<EntityType<?>> entityTypes;
    private final List<Consumer<EntityAttributeCreationEvent>> attributes = new ArrayList<>();
    private final List<Consumer<SpawnPlacementRegisterEvent>> spawnPlacements = new ArrayList<>();

    ForgeEntityTypeRegistrar(String namespace, BusGroup modBusGroup) {
        this.namespace = namespace;
        this.entityTypes = DeferredRegister.create(Registries.ENTITY_TYPE, namespace);
        entityTypes.register(modBusGroup);
        EntityAttributeCreationEvent.BUS.addListener(event -> attributes.forEach(it -> it.accept(event)));
        SpawnPlacementRegisterEvent.BUS.addListener(event -> spawnPlacements.forEach(it -> it.accept(event)));
    }

    @Override
    public <T extends Entity> BalmEntityTypeRegistration<T> register(String name, Supplier<EntityType.Builder<T>> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(namespace, name));
        return new Registration<>(entityTypes.register(name, () -> builder.get().build(key)));
    }

    @Override
    public void addAlias(Identifier oldId, Identifier newId) {
        throw new UnsupportedOperationException("Entity type aliases are not supported");
    }

    @Override
    public void addAlias(String oldName, String newName) {
        throw new UnsupportedOperationException("Entity type aliases are not supported");
    }

    private final class Registration<T extends Entity> implements BalmEntityTypeRegistration<T> {

        private final RegistryObject<EntityType<T>> entityType;

        private Registration(RegistryObject<EntityType<T>> entityType) {
            this.entityType = entityType;
        }

        @Override
        public Holder<EntityType<T>> asHolder() {
            return entityType.getHolder().orElseThrow(() -> new IllegalStateException(entityType.getId() + " is not registered yet"));
        }

        @Override
        public ResourceKey<EntityType<T>> asResourceKey() {
            return entityType.getKey();
        }

        @Override
        public Supplier<EntityType<T>> asSupplier() {
            return entityType;
        }

        @Override
        @SuppressWarnings("unchecked")
        public BalmEntityTypeRegistration<T> withDefaultAttributes(Supplier<AttributeSupplier.Builder> builder) {
            attributes.add(event -> event.put((EntityType<? extends LivingEntity>) (EntityType<?>) entityType.get(), builder.get().build()));
            return this;
        }

        @Override
        public BalmEntityTypeRegistration<T> withDefaultAttributes(Function<AttributeSupplier.Builder, AttributeSupplier.Builder> builder) {
            return withDefaultAttributes(() -> builder.apply(AttributeSupplier.builder()));
        }

        @Override
        public BalmEntityTypeRegistration<T> withSpawnPlacement(SpawnPlacementType placementType, Heightmap.Types heightmap, Supplier<SpawnPlacements.SpawnPredicate<T>> predicate) {
            spawnPlacements.add(event -> event.register(entityType.get(), placementType, heightmap, predicate.get(), SpawnPlacementRegisterEvent.Operation.REPLACE));
            return this;
        }
    }
}
