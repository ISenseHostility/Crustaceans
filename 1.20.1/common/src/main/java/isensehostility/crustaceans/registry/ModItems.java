package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.platform.ItemFactory;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowlFoodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.function.Supplier;

public final class ModItems {

    public static DeferredObject<Item> CLAW;
    public static DeferredObject<Item> CRAB;
    public static DeferredObject<Item> COOKED_CRAB;
    public static DeferredObject<Item> LOBSTER;
    public static DeferredObject<Item> COOKED_LOBSTER;
    public static DeferredObject<Item> CRAB_CAKES;
    public static DeferredObject<Item> LOBSTER_STEW;
    public static DeferredObject<Item> CRAB_POT;
    public static DeferredObject<Item> CRAB_BUCKET;
    public static DeferredObject<Item> LOBSTER_BUCKET;
    public static DeferredObject<Item> CRAB_SPAWN_EGG;
    public static DeferredObject<Item> LOBSTER_SPAWN_EGG;

    private ModItems() {
    }

    public static void initialize(ItemFactory factory) {
        CLAW = register("claw", () -> new Item(new Item.Properties()));
        CRAB = register("crab", () -> new Item(new Item.Properties().food(food(3, 0.1F))));
        COOKED_CRAB = register("cooked_crab", () -> new Item(new Item.Properties().food(food(6, 0.6F))));
        LOBSTER = register("lobster", () -> new Item(new Item.Properties().food(food(3, 0.1F))));
        COOKED_LOBSTER = register("cooked_lobster", () -> new Item(new Item.Properties().food(food(6, 0.6F))));
        // Dishes: about what their ingredients give together, in one meal. The stew leaves its bowl.
        CRAB_CAKES = register("crab_cakes", () -> new Item(new Item.Properties().food(dish(9, 0.6F))));
        LOBSTER_STEW = register("lobster_stew", () -> new BowlFoodItem(new Item.Properties().stacksTo(1).food(dish(10, 0.6F))));
        CRAB_POT = register("crab_pot", () -> new BlockItem(ModBlocks.CRAB_POT.get(), new Item.Properties()));
        CRAB_BUCKET = register("crab_bucket", () -> factory.createMobBucket(ModEntities::crab, new Item.Properties().stacksTo(1)));
        LOBSTER_BUCKET = register("lobster_bucket", () -> factory.createMobBucket(ModEntities::lobster, new Item.Properties().stacksTo(1)));
        CRAB_SPAWN_EGG = register("crab_spawn_egg", () -> factory.createSpawnEgg(ModEntities::crab, 0xD15656, 0xF0B27A, new Item.Properties()));
        LOBSTER_SPAWN_EGG = register("lobster_spawn_egg", () -> factory.createSpawnEgg(ModEntities::lobster, 0x9E3B3B, 0x5D74C5, new Item.Properties()));

        ResourceLocation tab = Crustaceans.id(Crustaceans.MOD_ID);
        Balm.getItems().registerCreativeModeTab(() -> new ItemStack(CRAB_BUCKET.get()), tab);
        Balm.getItems().addToCreativeModeTab(tab, () -> items(CRAB_POT, CRAB_BUCKET, LOBSTER_BUCKET, CRAB, COOKED_CRAB, LOBSTER, COOKED_LOBSTER, CRAB_CAKES, LOBSTER_STEW, CLAW, CRAB_SPAWN_EGG, LOBSTER_SPAWN_EGG));
        Balm.getItems().addToCreativeModeTab(new ResourceLocation("food_and_drinks"), () -> items(CRAB, COOKED_CRAB, LOBSTER, COOKED_LOBSTER, CRAB_CAKES, LOBSTER_STEW));
        Balm.getItems().addToCreativeModeTab(new ResourceLocation("ingredients"), () -> items(CLAW));
        Balm.getItems().addToCreativeModeTab(new ResourceLocation("tools_and_utilities"), () -> items(CRAB_BUCKET, LOBSTER_BUCKET));
        Balm.getItems().addToCreativeModeTab(new ResourceLocation("functional_blocks"), () -> items(CRAB_POT));
        Balm.getItems().addToCreativeModeTab(new ResourceLocation("spawn_eggs"), () -> items(CRAB_SPAWN_EGG, LOBSTER_SPAWN_EGG));
    }

    private static DeferredObject<Item> register(String name, Supplier<Item> item) {
        // No automatic tab: the mod tab is filled in a fixed order below.
        return Balm.getItems().registerItem(id -> item.get(), Crustaceans.id(name), null);
    }

    // Wolves eat crab and lobster, like any other meat.
    private static FoodProperties food(int nutrition, float saturationModifier) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturationModifier).meat().build();
    }

    private static FoodProperties dish(int nutrition, float saturationModifier) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturationModifier).build();
    }

    @SafeVarargs
    private static ItemLike[] items(DeferredObject<Item>... items) {
        ItemLike[] result = new ItemLike[items.length];
        for (int i = 0; i < items.length; i++) {
            result[i] = items[i].get();
        }
        return result;
    }
}
