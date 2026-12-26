package isensehostility.crustaceans.forge.registry;

import isensehostility.crustaceans.platform.ModRegistrars;
import isensehostility.crustaceans.registry.ModBlocks;
import isensehostility.crustaceans.registry.ModSounds;
import net.blay09.mods.balm.world.entity.BalmEntityTypeRegistrar;
import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Consumer;

/**
 * Registers the mod's sound events, blocks, entity types, items and creative tab with Forge's own deferred
 * registers, and adds its spawns with a Forge biome modifier. Balm's Forge registrars for 26.3 and
 * later ask Forge for each entry's holder as soon as it is registered, before Forge has created it,
 * and crash; its biome modifications refuse to add spawns. Forge fires its registry events in
 * vanilla order, so blocks and entity types still exist before the items that refer to them.
 */
public final class ForgeRegistrars implements ModRegistrars {

    private final DeferredRegister<SoundEvent> soundEvents;
    private final DeferredRegister<Block> blocks;
    private final ForgeEntityTypeRegistrar entityTypes;
    private final ForgeItemRegistrar items;
    private final ForgeCreativeModeTabRegistrar creativeModeTabs;
    private final String namespace;
    private final BusGroup modBusGroup;

    public ForgeRegistrars(String namespace, BusGroup modBusGroup) {
        this.namespace = namespace;
        this.modBusGroup = modBusGroup;
        this.soundEvents = DeferredRegister.create(Registries.SOUND_EVENT, namespace);
        soundEvents.register(modBusGroup);
        this.blocks = DeferredRegister.create(Registries.BLOCK, namespace);
        blocks.register(modBusGroup);
        this.entityTypes = new ForgeEntityTypeRegistrar(namespace, modBusGroup);
        this.items = new ForgeItemRegistrar(namespace, modBusGroup);
        this.creativeModeTabs = new ForgeCreativeModeTabRegistrar(namespace, modBusGroup);
    }

    @Override
    public void soundEvents(Consumer<ModSounds.Registrar> initializer) {
        initializer.accept((name, sound) -> soundEvents.register(name, () -> sound));
    }

    @Override
    public void blocks(Consumer<ModBlocks.Registrar> initializer) {
        initializer.accept((name, constructor, properties) -> {
            ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(namespace, name));
            return blocks.register(name, () -> constructor.apply(properties.apply(BlockBehaviour.Properties.of()).setId(key)));
        });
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
