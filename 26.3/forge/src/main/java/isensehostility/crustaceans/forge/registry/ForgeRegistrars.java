package isensehostility.crustaceans.forge.registry;

import isensehostility.crustaceans.platform.ModRegistrars;
import net.blay09.mods.balm.world.entity.BalmEntityTypeRegistrar;
import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.minecraftforge.eventbus.api.bus.BusGroup;

import java.util.function.Consumer;

/**
 * Registers the mod's entity types, items and creative tab with Forge's own deferred registers, and
 * adds its spawns with a Forge biome modifier. Balm's Forge registrars for 26.3 and later ask Forge
 * for each entry's holder as soon as it is registered, before Forge has created it, and crash; its
 * biome modifications refuse to add spawns. Forge fires its registry events in vanilla order, so
 * entity types still exist before the spawn eggs and buckets that refer to them.
 */
public final class ForgeRegistrars implements ModRegistrars {

    private final ForgeEntityTypeRegistrar entityTypes;
    private final ForgeItemRegistrar items;
    private final ForgeCreativeModeTabRegistrar creativeModeTabs;
    private final String namespace;
    private final BusGroup modBusGroup;

    public ForgeRegistrars(String namespace, BusGroup modBusGroup) {
        this.namespace = namespace;
        this.modBusGroup = modBusGroup;
        this.entityTypes = new ForgeEntityTypeRegistrar(namespace, modBusGroup);
        this.items = new ForgeItemRegistrar(namespace, modBusGroup);
        this.creativeModeTabs = new ForgeCreativeModeTabRegistrar(namespace, modBusGroup);
    }

    @Override
    public void entityTypes(Consumer<BalmEntityTypeRegistrar> initializer) {
        initializer.accept(entityTypes);
    }

    @Override
    public void items(Consumer<BalmItemRegistrar> initializer) {
        initializer.accept(items);
    }

    @Override
    public void creativeModeTabs(Consumer<BalmCreativeModeTabRegistrar> initializer) {
        initializer.accept(creativeModeTabs);
    }

    @Override
    public void naturalSpawns() {
        SpawnsBiomeModifier.register(namespace, modBusGroup);
    }
}
