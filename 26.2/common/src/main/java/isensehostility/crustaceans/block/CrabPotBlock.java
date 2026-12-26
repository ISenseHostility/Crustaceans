package isensehostility.crustaceans.block;

import com.mojang.serialization.MapCodec;
import isensehostility.crustaceans.config.CrustaceansConfig;
import isensehostility.crustaceans.registry.ModAdvancements;
import isensehostility.crustaceans.registry.ModSounds;
import isensehostility.crustaceans.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A pot that catches crabs and lobsters. Once it is baited and under water (waterlogged) it catches
 * something after a while: a lobster in the biomes lobsters spawn in, a crab anywhere else. What is in
 * the pot is part of the block state, so it needs no block entity, and what a catch gives comes from a
 * loot table.
 */
public class CrabPotBlock extends Block implements SimpleWaterloggedBlock {

    public static final MapCodec<CrabPotBlock> CODEC = simpleCodec(CrabPotBlock::new);

    public static final EnumProperty<CrabPotContents> CONTENTS = EnumProperty.create("contents", CrabPotContents.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 10.0, 15.0);

    public CrabPotBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CONTENTS, CrabPotContents.EMPTY).setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<CrabPotBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONTENTS, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    /** Baited and under water, so something will get caught. */
    private static boolean isFishing(BlockState state) {
        return state.getValue(CONTENTS) == CrabPotContents.BAIT && state.getValue(WATERLOGGED);
    }

    // The wait starts as soon as the pot is both baited and under water, whichever comes last. It is a
    // scheduled tick, which is saved with the chunk; asking for one while one is pending changes nothing,
    // so taking the water away and putting it back does not start the wait again.

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (isFishing(state)) {
            level.scheduleTick(pos, this, catchDelay(level.getRandom()));
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        // For baited pots that were not placed by hand, such as ones in a structure.
        if (isFishing(state)) {
            ticks.scheduleTick(pos, this, catchDelay(random));
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    /** Between half and one and a half times the configured wait, in ticks. */
    private static int catchDelay(RandomSource random) {
        double average = CrustaceansConfig.getActive().crabPot.ticksPerCatch();
        return Math.max(1, (int) (average * (0.5 + random.nextDouble())));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!isFishing(state)) {
            return;
        }
        boolean lobster = level.getBiome(pos).is(ModTags.SPAWNS_LOBSTERS);
        setContents(level, pos, state, lobster ? CrabPotContents.LOBSTER : CrabPotContents.CRAB, null, ModSounds.CRAB_POT_CATCH);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        CrabPotContents contents = state.getValue(CONTENTS);
        if (contents.isCatch() || !stack.is(ModTags.CRAB_POT_BAIT)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (contents == CrabPotContents.BAIT) {
            // One bait is enough. This also keeps a player who holds the button down from eating the next one.
            return InteractionResult.CONSUME;
        }
        if (level instanceof ServerLevel serverLevel) {
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            stack.consume(1, player);
            setContents(serverLevel, pos, state, CrabPotContents.BAIT, player, ModSounds.CRAB_POT_BAIT);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(CONTENTS).isCatch()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            collect(serverLevel, pos, state, serverPlayer);
        }
        return InteractionResult.SUCCESS;
    }

    /** Hands the catch to the player and leaves the pot empty, ready for new bait. */
    private static void collect(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player) {
        LootTable loot = level.getServer().reloadableRegistries().getLootTable(state.getValue(CONTENTS).lootTable());
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .withLuck(player.getLuck())
                .create(LootContextParamSets.CHEST);
        setContents(level, pos, state, CrabPotContents.EMPTY, player, ModSounds.CRAB_POT_COLLECT);
        for (ItemStack stack : loot.getRandomItems(params)) {
            if (!player.addItem(stack)) {
                popResource(level, pos, stack);
            }
        }
        ModAdvancements.award(player, ModAdvancements.CRAB_POT_CATCH);
    }

    private static void setContents(ServerLevel level, BlockPos pos, BlockState state, CrabPotContents contents, @Nullable Player player, SoundEvent sound) {
        BlockState newState = state.setValue(CONTENTS, contents);
        level.setBlock(pos, newState, Block.UPDATE_ALL);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 0.9F + level.getRandom().nextFloat() * 0.2F);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
    }

    /** Breaking a pot drops the catch (see its loot table), so that counts as well. */
    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (state.getValue(CONTENTS).isCatch() && player instanceof ServerPlayer serverPlayer) {
            ModAdvancements.award(serverPlayer, ModAdvancements.CRAB_POT_CATCH);
        }
    }
}
