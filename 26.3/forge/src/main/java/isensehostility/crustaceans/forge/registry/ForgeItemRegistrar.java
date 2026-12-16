package isensehostility.crustaceans.forge.registry;

import net.blay09.mods.balm.world.item.BalmDiscriminatedItemRegistration;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistration;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Registers items with Forge directly, for the same reason as {@link ForgeEntityTypeRegistrar}:
 * Balm's Forge registrar for 26.3 and later looks an item up before Forge has registered it.
 */
final class ForgeItemRegistrar implements BalmItemRegistrar {

    private final String namespace;
    private final DeferredRegister<Item> items;

    ForgeItemRegistrar(String namespace, BusGroup modBusGroup) {
        this.namespace = namespace;
        this.items = DeferredRegister.create(Registries.ITEM, namespace);
        items.register(modBusGroup);
    }

    @Override
    public BalmItemRegistration register(String name, Function<Item.Properties, Item> constructor, Supplier<Item.Properties> properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(namespace, name));
        return new Registration(items.register(name, () -> constructor.apply(properties.get().setId(key))));
    }

    @Override
    public <T> BalmDiscriminatedItemRegistration<T> registerDiscriminated(Set<T> values, Function<T, String> nameFunction,
                                                                         BiFunction<T, Item.Properties, Item> constructor,
                                                                         BiFunction<T, Item.Properties, Item.Properties> properties) {
        throw new UnsupportedOperationException("Discriminated items are not supported");
    }

    @Override
    public void addAlias(Identifier oldId, Identifier newId) {
        throw new UnsupportedOperationException("Item aliases are not supported");
    }

    @Override
    public void addAlias(String oldName, String newName) {
        throw new UnsupportedOperationException("Item aliases are not supported");
    }

    private record Registration(RegistryObject<Item> item) implements BalmItemRegistration, DeferredItem {

        @Override
        public Holder<Item> asHolder() {
            return item.getHolder().orElseThrow(() -> new IllegalStateException(item.getId() + " is not registered yet"));
        }

        @Override
        public ResourceKey<Item> asResourceKey() {
            return item.getKey();
        }

        @Override
        public Supplier<Item> asSupplier() {
            return item;
        }

        @Override
        public DeferredItem asDeferredItem() {
            return this;
        }

        @Override
        public Item asItem() {
            return item.get();
        }

        @Override
        public ItemStack createStack(int count) {
            return new ItemStack(asItem(), count);
        }
    }
}
