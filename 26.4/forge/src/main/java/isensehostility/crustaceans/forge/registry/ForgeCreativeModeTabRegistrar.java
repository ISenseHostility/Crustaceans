package isensehostility.crustaceans.forge.registry;

import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistration;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Registers creative tabs with Forge directly, for the same reason as {@link ForgeEntityTypeRegistrar}:
 * Balm's Forge registrar for 26.3 and later looks the tab up while the registry is still frozen.
 */
final class ForgeCreativeModeTabRegistrar implements BalmCreativeModeTabRegistrar {

    private final String namespace;
    private final DeferredRegister<CreativeModeTab> tabs;

    ForgeCreativeModeTabRegistrar(String namespace, BusGroup modBusGroup) {
        this.namespace = namespace;
        this.tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, namespace);
        tabs.register(modBusGroup);
    }

    @Override
    public BalmCreativeModeTabRegistration register(String name, BiFunction<Identifier, CreativeModeTab.Builder, CreativeModeTab.Builder> tab) {
        Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
        return new Registration(tabs.register(name, () -> tab.apply(id, createBuilder()).build()));
    }

    @Override
    public CreativeModeTab.Builder createBuilder() {
        return CreativeModeTab.builder();
    }

    private record Registration(RegistryObject<CreativeModeTab> tab) implements BalmCreativeModeTabRegistration {

        @Override
        public Holder<CreativeModeTab> asHolder() {
            return tab.getHolder().orElseThrow(() -> new IllegalStateException(tab.getId() + " is not registered yet"));
        }

        @Override
        public ResourceKey<CreativeModeTab> asResourceKey() {
            return tab.getKey();
        }

        @Override
        public Supplier<CreativeModeTab> asSupplier() {
            return tab;
        }
    }
}
