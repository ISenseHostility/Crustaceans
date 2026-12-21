package isensehostility.crustaceans.platform;

import isensehostility.crustaceans.item.CrustaceanBucketItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

import java.util.function.Supplier;

public class VanillaItemFactory implements ItemFactory {

    public static final VanillaItemFactory INSTANCE = new VanillaItemFactory();

    @Override
    public Item createMobBucket(Supplier<? extends EntityType<? extends Mob>> entityType, Item.Properties properties) {
        return new CrustaceanBucketItem(entityType.get(), properties);
    }

    @Override
    public Item createSpawnEgg(Supplier<? extends EntityType<? extends Mob>> entityType, int backgroundColor, int highlightColor, Item.Properties properties) {
        return new SpawnEggItem(entityType.get(), backgroundColor, highlightColor, properties);
    }
}
