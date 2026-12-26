package isensehostility.crustaceans.forge;

import com.mojang.serialization.Codec;
import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.client.CrustaceansClient;
import isensehostility.crustaceans.entity.CrabEntity;
import isensehostility.crustaceans.entity.LobsterEntity;
import isensehostility.crustaceans.registry.ModBrewing;
import isensehostility.crustaceans.registry.ModDispenserBehaviors;
import isensehostility.crustaceans.registry.ModEntities;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(Crustaceans.MOD_ID)
public class ForgeCrustaceans {

    private static final DeferredRegister<Codec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, Crustaceans.MOD_ID);

    static {
        // Referenced by data/crustaceans/forge/biome_modifier/spawns.json.
        BIOME_MODIFIER_SERIALIZERS.register("spawns", () -> SpawnsBiomeModifier.CODEC);
    }

    @SuppressWarnings("removal") // The injected-context constructor is not available on every 47.x build.
    public ForgeCrustaceans() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeLoadContext context = new ForgeLoadContext(modEventBus);
        Balm.initializeMod(Crustaceans.MOD_ID, context, () -> Crustaceans.initialize(new ForgeItemFactory()));
        if (FMLEnvironment.dist.isClient()) {
            BalmClient.initializeMod(Crustaceans.MOD_ID, context, CrustaceansClient::initialize);
            modEventBus.addListener(ForgeCrustaceansClient::clientSetup);
        }

        BIOME_MODIFIER_SERIALIZERS.register(modEventBus);
        modEventBus.addListener(ForgeCrustaceans::registerSpawnPlacements);
        modEventBus.addListener(ForgeCrustaceans::commonSetup);
    }

    private static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.crab(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.WORLD_SURFACE,
                CrabEntity::checkCrabSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.lobster(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                LobsterEntity::checkLobsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModDispenserBehaviors::register);
        event.enqueueWork(() -> BrewingRecipeRegistry.addRecipe(new IBrewingRecipe() {
            @Override
            public boolean isInput(ItemStack input) {
                return ModBrewing.isInput(input);
            }

            @Override
            public boolean isIngredient(ItemStack ingredient) {
                return ModBrewing.isIngredient(ingredient);
            }

            @Override
            public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
                return ModBrewing.getOutput(input, ingredient);
            }
        }));
    }
}
