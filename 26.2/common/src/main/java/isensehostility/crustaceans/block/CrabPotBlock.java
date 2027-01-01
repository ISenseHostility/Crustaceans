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
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A pot that catches crabs and lobsters. Once it is baited and under water (waterlogged) it catches
 * something after a while: a lobster in the biomes lobsters spawn in, a crab anywhere else. What is in
 * the pot is part of the block state, so it needs no block entity, and what a catch gives comes from a
 * loot table.
 *
 * <p>Hoppers work a pot too: one that points into it baits it, and one underneath gets the catch, as does
 * a minecart with hopper that comes by there. A comparator reads whether a pot is empty (0), baited (1) or holds a catch (15).
 */
public class CrabPotBlock extends Block implements SimpleWaterloggedBlock, WorldlyContainerHolder {

    public static final MapCodec<CrabPotBlock> CODEC = simpleCodec(CrabPotBlock::new);

    public static final EnumProperty<CrabPotContents> CONTENTS = EnumProperty.create("contents", CrabPotContents.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    /** How often a pot with a catch tries the hopper underneath, in ticks: as often as hoppers move things. */
    private static final int HOPPER_DELAY = 8;
    /** The same with a rail underneath. A minecart at full speed passes a block in 2.5 ticks. */
    private static final int RAIL_DELAY = 2;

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
        // Once the catch is gone, a try at the hopper may still be pending. With new bait in the pot that
        // tick would count as the end of the wait, so drop it.
        if (level instanceof ServerLevel serverLevel && oldState.is(this) && oldState.getValue(CONTENTS).isCatch() && !state.getValue(CONTENTS).isCatch()) {
            serverLevel.getBlockTicks().clearArea(new BoundingBox(pos));
        }
        if (isFishing(state)) {
            level.scheduleTick(pos, this, catchDelay(level.getRandom()));
        } else if (state.getValue(CONTENTS).isCatch()) {
            int delay = emptyDelay(level.getBlockState(pos.below()));
            if (delay > 0) {
                level.scheduleTick(pos, this, delay);
            }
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
        // For a hopper or a rail that is put under a pot with a catch.
        if (state.getValue(CONTENTS).isCatch() && direction == Direction.DOWN && emptyDelay(neighborState) > 0) {
            ticks.scheduleTick(pos, this, emptyDelay(neighborState));
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    /** How often a pot with a catch tries to empty itself into what is underneath, in ticks, or 0 if nothing there can take it. */
    private static int emptyDelay(BlockState below) {
        return below.getBlock() instanceof HopperBlock ? HOPPER_DELAY : below.getBlock() instanceof BaseRailBlock ? RAIL_DELAY : 0;
    }

    /**
     * Whether a pot takes this as bait: what crustaceans:crab_pot_bait lists, and as long as cod is in there,
     * the raw fish of other mods too. Their tags for that also have crab and lobster in them, which are not bait.
     */
    private static boolean isBait(ItemStack stack) {
        return stack.is(ModTags.CRAB_POT_BAIT)
                || (stack.is(ModTags.CRAB_POT_BAIT_FISH) && !stack.is(ModTags.NOT_CRAB_POT_BAIT) && new ItemStack(Items.COD).is(ModTags.CRAB_POT_BAIT));
    }

    /** Between half and one and a half times the configured wait, in ticks. */
    private static int catchDelay(RandomSource random) {
        double average = CrustaceansConfig.getActive().crabPot.ticksPerCatch();
        return Math.max(1, (int) (average * (0.5 + random.nextDouble())));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(CONTENTS).isCatch()) {
            emptyIntoHopper(level, pos, state);
            return;
        }
        if (!isFishing(state)) {
            return;
        }
        boolean lobster = level.getBiome(pos).is(ModTags.SPAWNS_LOBSTERS);
        setContents(level, pos, state, lobster ? CrabPotContents.LOBSTER : CrabPotContents.CRAB, null, ModSounds.CRAB_POT_CATCH);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        CrabPotContents contents = state.getValue(CONTENTS);
        if (contents.isCatch() || !isBait(stack)) {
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
        List<ItemStack> loot = rollCatch(level, pos, state, player);
        setContents(level, pos, state, CrabPotContents.EMPTY, player, ModSounds.CRAB_POT_COLLECT);
        for (ItemStack stack : loot) {
            if (!player.addItem(stack)) {
                popResource(level, pos, stack);
            }
        }
        ModAdvancements.award(player, ModAdvancements.CRAB_POT_CATCH);
    }

    /** What the catch in the pot gives, from its loot table. */
    private static List<ItemStack> rollCatch(ServerLevel level, BlockPos pos, BlockState state, @Nullable Player player) {
        LootTable loot = level.getServer().reloadableRegistries().getLootTable(state.getValue(CONTENTS).lootTable());
        LootParams.Builder params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos));
        if (player != null) {
            params.withParameter(LootContextParams.THIS_ENTITY, player).withLuck(player.getLuck());
        }
        return loot.getRandomItems(params.create(LootContextParamSets.CHEST));
    }

    /**
     * Puts the catch in the hopper or the minecart with hopper underneath, if there is one. A catch is one
     * block state and can't be taken out item by item, so it goes in whole: while the hopper is locked or too
     * full, or there is only a rail, the pot keeps the catch and tries again.
     */
    private void emptyIntoHopper(ServerLevel level, BlockPos pos, BlockState state) {
        BlockPos below = pos.below();
        int delay = emptyDelay(level.getBlockState(below));
        if (delay == 0) {
            return;
        }
        for (Container hopper : openHoppers(level, below)) {
            List<ItemStack> loot = rollCatch(level, pos, state, null);
            if (fits(loot, hopper)) {
                setContents(level, pos, state, CrabPotContents.EMPTY, null, ModSounds.CRAB_POT_COLLECT);
                for (ItemStack stack : loot) {
                    HopperBlockEntity.addItem(null, hopper, stack, Direction.UP);
                }
                return;
            }
        }
        level.scheduleTick(pos, this, delay);
    }

    /** The hopper at a spot, or the minecarts with hoppers there, without those that redstone has locked. */
    private static List<Container> openHoppers(ServerLevel level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof HopperBlockEntity hopper) {
            return level.getBlockState(pos).getValue(HopperBlock.ENABLED) ? List.of(hopper) : List.of();
        }
        return new ArrayList<>(level.getEntitiesOfClass(MinecartHopper.class, new AABB(pos),
                cart -> cart.isAlive() && cart.isEnabled() && cart.blockPosition().equals(pos)));
    }

    /** Whether the hopper has room for all of the loot, tried out on a copy of what it holds. */
    private static boolean fits(List<ItemStack> loot, Container hopper) {
        SimpleContainer copy = new SimpleContainer(hopper.getContainerSize());
        for (int slot = 0; slot < copy.getContainerSize(); slot++) {
            copy.setItem(slot, hopper.getItem(slot).copy());
        }
        for (ItemStack stack : loot) {
            if (!HopperBlockEntity.addItem(null, copy, stack.copy(), Direction.UP).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** What hoppers, and other mods' pipes, see of a pot: a place for one bait, if there is nothing in it yet. */
    @Override
    public WorldlyContainer getContainer(BlockState state, LevelAccessor level, BlockPos pos) {
        return new BaitContainer(state, level, pos);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        CrabPotContents contents = state.getValue(CONTENTS);
        return contents.isCatch() ? 15 : contents == CrabPotContents.BAIT ? 1 : 0;
    }

    /** Tells comparators that read a pot through a block that the pot is gone, as vanilla's containers do. */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        Containers.updateNeighboursAfterDestroy(state, level, pos);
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

    /** Takes one bait, from any side but the bottom, and passes it on to the pot. Nothing comes out this way. */
    private static class BaitContainer extends SimpleContainer implements WorldlyContainer {

        private final BlockState state;
        private final LevelAccessor level;
        private final BlockPos pos;
        private boolean open;

        BaitContainer(BlockState state, LevelAccessor level, BlockPos pos) {
            super(1);
            this.state = state;
            this.level = level;
            this.pos = pos;
            this.open = state.getValue(CONTENTS) == CrabPotContents.EMPTY;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return open && isBait(stack);
        }

        @Override
        public int[] getSlotsForFace(Direction side) {
            return open && side != Direction.DOWN ? new int[]{0} : new int[0];
        }

        @Override
        public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
            return side != Direction.DOWN && canPlaceItem(slot, stack);
        }

        @Override
        public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
            return false;
        }

        @Override
        public void setChanged() {
            if (open && !getItem(0).isEmpty() && level instanceof ServerLevel serverLevel) {
                open = false;
                removeItemNoUpdate(0);
                setContents(serverLevel, pos, state, CrabPotContents.BAIT, null, ModSounds.CRAB_POT_BAIT);
            }
        }
    }
}
