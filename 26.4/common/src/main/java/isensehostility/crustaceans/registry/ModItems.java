package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.platform.ItemFactory;
import net.blay09.mods.balm.platform.event.callback.CreativeModeTabCallback;
import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistration;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;


public final class ModItems {

    public static BalmItemRegistration CLAW;
    public static BalmItemRegistration CRAB;
    public static BalmItemRegistration COOKED_CRAB;
    public static BalmItemRegistration LOBSTER;
    public static BalmItemRegistration COOKED_LOBSTER;
    public static BalmItemRegistration CRAB_CAKES;
    public static BalmItemRegistration LOBSTER_STEW;
    public static BalmItemRegistration CRAB_POT;
    public static BalmItemRegistration CRAB_BUCKET;
    public static BalmItemRegistration LOBSTER_BUCKET;
    public static BalmItemRegistration CRAB_SPAWN_EGG;
    public static BalmItemRegistration LOBSTER_SPAWN_EGG;

    private ModItems() {
    }

    public static void initialize(BalmItemRegistrar items, ItemFactory factory) {
        CLAW = items.register("claw", Item::new);
        CRAB = items.register("crab", Item::new, properties -> properties.food(food(3, 0.1F)));
        COOKED_CRAB = items.register("cooked_crab", Item::new, properties -> properties.food(food(6, 0.6F)));
        LOBSTER = items.register("lobster", Item::new, properties -> properties.food(food(3, 0.1F)));
        COOKED_LOBSTER = items.register("cooked_lobster", Item::new, properties -> properties.food(food(6, 0.6F)));
        // Dishes: about what their ingredients give together, in one meal. The stew leaves its bowl.
        CRAB_CAKES = items.register("crab_cakes", Item::new, properties -> properties.food(food(9, 0.6F)));
        LOBSTER_STEW = items.register("lobster_stew", Item::new,
                properties -> properties.stacksTo(1).food(food(10, 0.6F)).usingConvertsTo(Items.BOWL));

        CRAB_POT = items.register("crab_pot", properties -> new BlockItem(ModBlocks.crabPot(), properties), Item.Properties::useBlockDescriptionPrefix);

        // Dispensers empty these like fish buckets: the creature is released and an empty bucket is left.
        CRAB_BUCKET = items.register("crab_bucket",
                properties -> factory.createMobBucket(ModEntities::crab, properties),
                properties -> properties.stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
                        .dispensed(DispenseBehaviorIds.FILLED_BUCKET));
        LOBSTER_BUCKET = items.register("lobster_bucket",
                properties -> factory.createMobBucket(ModEntities::lobster, properties),
                properties -> properties.stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
                        .dispensed(DispenseBehaviorIds.FILLED_BUCKET));

        // Spawn eggs have their own textures since 1.21.5, so they take no colours.
        CRAB_SPAWN_EGG = items.register("crab_spawn_egg",
                properties -> factory.createSpawnEgg(ModEntities::crab, properties));
        LOBSTER_SPAWN_EGG = items.register("lobster_spawn_egg",
                properties -> factory.createSpawnEgg(ModEntities::lobster, properties));
    }

    private static FoodProperties food(int nutrition, float saturationModifier) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturationModifier).build();
    }

    public static void initializeCreativeModeTabs(BalmCreativeModeTabRegistrar creativeModeTabs) {
        creativeModeTabs.register(Crustaceans.MOD_ID, builder -> builder
                .title(Component.translatable("itemGroup.crustaceans"))
                .icon(() -> new ItemStack(CRAB_BUCKET.asItemLike()))
                .displayItems((parameters, output) -> {
                    for (ItemLike item : allItems()) {
                        output.accept(item);
                    }
                }));
    }

    /** The vanilla tabs this mod adds items to. */
    private static final String[] VANILLA_TABS = {"food_and_drinks", "ingredients", "tools_and_utilities", "functional_blocks", "spawn_eggs"};

    /**
     * Adds the items to the vanilla tabs through Balm. Fabric and Forge use this; Balm's NeoForge
     * build listens for that event on the wrong bus, so NeoForge calls {@link #addToVanillaTab} itself.
     */
    public static void addToVanillaCreativeModeTabs() {
        for (String tab : VANILLA_TABS) {
            Identifier id = Identifier.withDefaultNamespace(tab);
            CreativeModeTabCallback.BuildContents.forTab(id).register((creativeModeTab, output) -> addToVanillaTab(id, output));
        }
    }

    /** Adds this mod's items for the given tab to its contents; tabs without any are left alone. */
    public static void addToVanillaTab(Identifier tab, CreativeModeTab.Output output) {
        if (!tab.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) {
            return;
        }
        ItemLike[] items = switch (tab.getPath()) {
            case "food_and_drinks" -> new ItemLike[]{CRAB.asItemLike(), COOKED_CRAB.asItemLike(), LOBSTER.asItemLike(), COOKED_LOBSTER.asItemLike(),
                    CRAB_CAKES.asItemLike(), LOBSTER_STEW.asItemLike()};
            case "ingredients" -> new ItemLike[]{CLAW.asItemLike()};
            case "tools_and_utilities" -> new ItemLike[]{CRAB_BUCKET.asItemLike(), LOBSTER_BUCKET.asItemLike()};
            case "functional_blocks" -> new ItemLike[]{CRAB_POT.asItemLike()};
            case "spawn_eggs" -> new ItemLike[]{CRAB_SPAWN_EGG.asItemLike(), LOBSTER_SPAWN_EGG.asItemLike()};
            default -> new ItemLike[0];
        };
        for (ItemLike item : items) {
            output.accept(item);
        }
    }

    private static ItemLike[] allItems() {
        return new ItemLike[]{
                CRAB_POT.asItemLike(), CRAB_BUCKET.asItemLike(), LOBSTER_BUCKET.asItemLike(),
                CRAB.asItemLike(), COOKED_CRAB.asItemLike(), LOBSTER.asItemLike(), COOKED_LOBSTER.asItemLike(),
                CRAB_CAKES.asItemLike(), LOBSTER_STEW.asItemLike(),
                CLAW.asItemLike(),
                CRAB_SPAWN_EGG.asItemLike(), LOBSTER_SPAWN_EGG.asItemLike()};
    }
}
