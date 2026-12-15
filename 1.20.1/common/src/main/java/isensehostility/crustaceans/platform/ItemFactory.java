package isensehostility.crustaceans.platform;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

/**
 * Creates the items that need an entity type. Fabric and NeoForge register entity types before
 * items, so the vanilla constructors work there; Forge registers items first and passes its own
 * supplier-based constructors instead.
 */
public interface ItemFactory {

    Item createMobBucket(Supplier<? extends EntityType<? extends Mob>> entityType, Item.Properties properties);

    Item createSpawnEgg(Supplier<? extends EntityType<? extends Mob>> entityType, int backgroundColor, int highlightColor, Item.Properties properties);
}
