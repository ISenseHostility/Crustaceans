package isensehostility.crustaceans.entity;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import isensehostility.crustaceans.config.CrustaceansConfig;
import isensehostility.crustaceans.registry.ModAdvancements;
import isensehostility.crustaceans.registry.ModDamageTypes;
import isensehostility.crustaceans.registry.ModEntities;
import isensehostility.crustaceans.registry.ModItems;
import isensehostility.crustaceans.registry.ModSounds;
import isensehostility.crustaceans.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.function.BiConsumer;

public class CrabEntity extends Animal implements Bucketable {

    /**
     * Where the colour is saved, in the entity and in bucket data: its name, such as "orange". Versions
     * before 1.2.0 saved a number there, which still loads.
     */
    public static final String VARIANT_KEY = "Variant";

    /** Where buckets keep a crab's age (negative for babies), as axolotl buckets do. Since 1.3.0. */
    public static final String AGE_KEY = "Age";

    /** Where buckets keep whether a golden dandelion stopped the baby from growing up, as axolotl buckets do. Since 1.6.0. */
    public static final String AGE_LOCKED_KEY = "AgeLocked";

    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(CrabEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FROM_BUCKET = SynchedEntityData.defineId(CrabEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Boolean> DATA_DANCING = SynchedEntityData.defineId(CrabEntity.class, EntityDataSerializers.BOOLEAN);

    /** Set on crabs that crabs had together, which makes them pets. Since 1.4.0. */
    private static final String BRED_KEY = "Bred";

    /** Entity events that start the claw animations on clients. Vanilla uses neither number. */
    private static final byte PINCH_EVENT = 101;
    private static final byte CLACK_EVENT = 102;

    /** How long a crab dances on after it last heard a jukebox, in ticks. Jukeboxes are heard every 20 while they play. */
    private static final int DANCE_TICKS = 30;
    /** How close, in blocks, players must be to a dancing crab to get the advancement for it. */
    private static final double DANCE_AUDIENCE_RANGE = 16.0;

    /** Client side: the claw animations, started by the entity events above. */
    public final AnimationState pinchAnimationState = new AnimationState();
    public final AnimationState clackAnimationState = new AnimationState();
    /** Client side: the dance, which runs for as long as the crab dances. */
    public final AnimationState danceAnimationState = new AnimationState();

    /** Whether this crab was bred. Only the server needs to know. */
    private boolean bred;

    /** Server side: how many ticks of dancing are left, unless the jukebox is heard again. */
    private int danceTicks;

    /** Tells the crab about jukeboxes nearby. */
    private final DynamicGameEventListener<JukeboxListener> jukeboxListener = new DynamicGameEventListener<>(new JukeboxListener());

    public CrabEntity(EntityType<? extends CrabEntity> type, Level level) {
        super(type, level);
        setPathfindingMalus(PathType.WATER, 0.0F);
        setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        // Animal attributes include the tempt range that TemptGoal reads.
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.15);
    }

    public static boolean checkCrabSpawnRules(EntityType<CrabEntity> type, ServerLevelAccessor level, EntitySpawnReason spawnReason, BlockPos pos, RandomSource random) {
        return pos.getY() < level.getSeaLevel() + 8 && level.getBlockState(pos.below()).is(ModTags.CRABS_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        goalSelector.addGoal(3, new TemptGoal(this, 1.25, stack -> stack.is(ModTags.CRAB_FOOD), false));
        goalSelector.addGoal(4, new DanceGoal());
        goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
        // Wandering crabs walk out of the water and pick sand over other ground, and a crab on sand only
        // wanders to more sand, so they stay on the beach. Food still leads them anywhere.
        goalSelector.addGoal(6, new BeachStrollGoal(this));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    /**
     * How much a crab wants to wander to a spot. Animals rate grass highest, which drew crabs inland;
     * crabs rate the blocks in crustaceans:crab_preferred_ground (sand) highest instead.
     */
    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return isPreferredGround(level, pos) ? 10.0F : level.getPathfindingCostFromLightLevels(pos);
    }

    /** Whether the block under the given spot is in crustaceans:crab_preferred_ground. */
    private static boolean isPreferredGround(LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).is(ModTags.CRAB_PREFERRED_GROUND);
    }

    /**
     * Wanders like other land animals, but a crab standing on its preferred ground only sets off for a
     * spot on the same kind of ground. A wander picks the best of a few random spots, and on a narrow
     * beach none of them may be sand: without this, crabs would still drift inland, only more slowly.
     */
    private static class BeachStrollGoal extends WaterAvoidingRandomStrollGoal {

        BeachStrollGoal(CrabEntity crab) {
            super(crab, 1.0);
        }

        @Nullable
        @Override
        protected Vec3 getPosition() {
            Vec3 target = super.getPosition();
            if (target != null && !mob.isInWater() && isPreferredGround(mob.level(), mob.blockPosition())
                    && !isPreferredGround(mob.level(), BlockPos.containing(target))) {
                return null;
            }
            return target;
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, Variant.RED.getId());
        builder.define(DATA_FROM_BUCKET, false);
        builder.define(DATA_DANCING, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel serverLevel) {
            if (danceTicks > 0) {
                danceTicks--;
            }
            if (isAlive()) {
                pinchTouchingEntities(serverLevel);
            }
        } else {
            danceAnimationState.animateWhen(isDancing(), tickCount);
        }
    }

    /** Whether this crab is dancing to a jukebox. */
    public boolean isDancing() {
        return entityData.get(DATA_DANCING);
    }

    @Override
    public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> action) {
        if (level() instanceof ServerLevel serverLevel) {
            action.accept(jukeboxListener, serverLevel);
        }
    }

    /** Hears jukeboxes as far away as allays do. A playing jukebox makes itself heard once a second. */
    private class JukeboxListener implements GameEventListener {

        private final PositionSource source = new EntityPositionSource(CrabEntity.this, 0.0F);

        @Override
        public PositionSource getListenerSource() {
            return source;
        }

        @Override
        public int getListenerRadius() {
            return GameEvent.JUKEBOX_PLAY.value().notificationRadius();
        }

        @Override
        public boolean handleGameEvent(ServerLevel level, Holder<GameEvent> event, GameEvent.Context context, Vec3 pos) {
            if (event.is(GameEvent.JUKEBOX_PLAY)) {
                danceTicks = DANCE_TICKS;
                if (isDancing()) {
                    for (ServerPlayer player : level.getPlayers(it -> !it.isSpectator() && it.distanceToSqr(CrabEntity.this) < DANCE_AUDIENCE_RANGE * DANCE_AUDIENCE_RANGE)) {
                        ModAdvancements.award(player, ModAdvancements.DANCING_CRAB);
                    }
                }
                return true;
            }
            if (event.is(GameEvent.JUKEBOX_STOP_PLAY)) {
                danceTicks = 0;
                return true;
            }
            return false;
        }
    }

    /** Dances on the spot while there is music. Fleeing, breeding and food come first. */
    private class DanceGoal extends Goal {

        DanceGoal() {
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return danceTicks > 0;
        }

        @Override
        public void start() {
            getNavigation().stop();
            entityData.set(DATA_DANCING, true);
        }

        @Override
        public void stop() {
            entityData.set(DATA_DANCING, false);
        }
    }

    /**
     * Pinches whatever stands in the crab. Runs on the server only; i-frames limit it to one hit per
     * half second. The settings are checked before anything is looked up, and unless other mobs can
     * be pinched only players are looked up.
     */
    private void pinchTouchingEntities(ServerLevel level) {
        CrustaceansConfig.Pinching pinching = CrustaceansConfig.getActive().pinching;
        if (!pinchesNow(level, pinching)) {
            return;
        }

        Class<? extends LivingEntity> targetType = pinching.pinchOtherMobs ? LivingEntity.class : Player.class;
        List<? extends LivingEntity> touching = level.getEntitiesOfClass(targetType, getBoundingBox(), this::canPinch);
        if (touching.isEmpty()) {
            return;
        }

        DamageSource source = ModDamageTypes.pinch(this);
        boolean pinched = false;
        for (LivingEntity target : touching) {
            // Players who sneak step carefully, as on magma blocks, and get past without a pinch.
            if (target instanceof Player player && pinching.sneakingAvoidsPinches && player.isSteppingCarefully()) {
                continue;
            }
            if (target instanceof Player || (pinching.pinchOtherMobs && target instanceof Mob)) {
                pinched |= target.hurtServer(level, source, pinching.damage());
            }
        }
        // One snap per pinch that landed, however many were pinched.
        if (pinched) {
            playSound(ModSounds.CRAB_PINCH, 1.0F, getVoicePitch());
            level.broadcastEntityEvent(this, PINCH_EVENT);
        }
    }

    /**
     * Whether this crab pinches at all right now. Babies and dancing crabs never do, and neither do crabs that someone
     * has bred, named, put on a lead or released from a bucket, unless petCrabsPinch is set.
     */
    private boolean pinchesNow(Level level, CrustaceansConfig.Pinching pinching) {
        if (pinching.damage() <= 0.0F || isBaby() || isDancing()) {
            return false;
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL && !pinching.pinchInPeaceful) {
            return false;
        }
        return pinching.petCrabsPinch || !isPet();
    }

    /** A crab that someone has bred, named, put on a lead or released from a bucket. */
    private boolean isPet() {
        return bred || hasCustomName() || isLeashed() || fromBucket();
    }

    private boolean canPinch(LivingEntity entity) {
        return entity != this
                && !(entity instanceof CrabEntity)
                && entity.isAlive()
                && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity);
    }

    /** Crabs breed on what they follow: the crustaceans:crab_food tag (seagrass). */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModTags.CRAB_FOOD);
    }

    /** A baby crab takes the colour of one of its parents. */
    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        CrabEntity baby = ModEntities.crab().create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            boolean fromPartner = partner instanceof CrabEntity && getRandom().nextBoolean();
            baby.setVariant(fromPartner ? ((CrabEntity) partner).getVariant() : getVariant());
        }
        return baby;
    }

    /** Remembers that the baby was bred. Babies from spawn eggs do not come through here: they stay wild. */
    @Override
    public void finalizeSpawnChildFromBreeding(ServerLevel level, Animal partner, @Nullable AgeableMob baby) {
        super.finalizeSpawnChildFromBreeding(level, partner, baby);
        if (baby instanceof CrabEntity crab) {
            crab.bred = true;
        }
    }

    /** A crab outgrows its shell: a baby that grows up leaves a claw behind, as turtles leave a scute. */
    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (!isBaby() && level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.MOB_DROPS)
                && CrustaceansConfig.getActive().growing.growingCrabsDropClaws) {
            spawnAtLocation(serverLevel, ModItems.CLAW.asItemLike());
        }
    }

    // The idle clack. Crabs clack less often than most mobs make their idle sound.
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CRAB_AMBIENT;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    /** Plays the clack, and on the server also tells clients to move the claws along. */
    @Override
    public void playAmbientSound() {
        super.playAmbientSound();
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.broadcastEntityEvent(this, CLACK_EVENT);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == PINCH_EVENT) {
            clackAnimationState.stop();
            pinchAnimationState.start(tickCount);
        } else if (id == CLACK_EVENT) {
            clackAnimationState.start(tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CRAB_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CRAB_DEATH;
    }

    /** Keeps turtle eggs whole and feet unburnt, see {@link CarefulSteps}. */
    @Override
    public boolean isSteppingCarefully() {
        return super.isSteppingCarefully() || CarefulSteps.areNeeded(this);
    }

    /** Dropping onto turtle eggs doesn't break them either: they never notice the fall. */
    @Override
    protected void checkFallDamage(double movedY, boolean onGround, BlockState ground, BlockPos pos) {
        if (onGround && CarefulSteps.isTurtleEgg(ground)) {
            // And leave out the last bit of the fall, which some versions add to that on landing.
            resetFallDistance();
            movedY = 0.0;
        }
        super.checkFallDamage(movedY, onGround, ground, pos);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(ModSounds.CRAB_STEP, 0.15F, 1.0F);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData spawnGroupData) {
        setVariant(Variant.random(level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString(VARIANT_KEY, getVariant().getName());
        output.putBoolean("FromBucket", fromBucket());
        output.putBoolean(BRED_KEY, bred);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setVariant(input.read(VARIANT_KEY, Variant.CODEC).orElse(Variant.RED));
        setFromBucket(input.getBooleanOr("FromBucket", false));
        bred = input.getBooleanOr(BRED_KEY, false);
    }

    public Variant getVariant() {
        return Variant.byId(entityData.get(DATA_VARIANT));
    }

    public void setVariant(Variant variant) {
        entityData.set(DATA_VARIANT, variant.getId());
    }

    @Override
    public boolean fromBucket() {
        return entityData.get(DATA_FROM_BUCKET);
    }

    @Override
    public void setFromBucket(boolean fromBucket) {
        entityData.set(DATA_FROM_BUCKET, fromBucket);
    }

    /** Buckets keep the colour, and the age like axolotl buckets do, so a baby crab stays a baby, for good if it got a golden dandelion. */
    @Override
    public void saveToBucketTag(ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> {
            tag.putString(VARIANT_KEY, getVariant().getName());
            tag.putInt(AGE_KEY, getAge());
            tag.putBoolean(AGE_LOCKED_KEY, isAgeLocked());
        });
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        tag.read(VARIANT_KEY, Variant.CODEC).ifPresent(this::setVariant);
        tag.getInt(AGE_KEY).ifPresent(this::setAge);
        setAgeLocked(tag.getBooleanOr(AGE_LOCKED_KEY, false));
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(ModItems.CRAB_BUCKET.asItemLike());
    }

    @Override
    public SoundEvent getPickupSound() {
        return ModSounds.CRAB_BUCKET_FILL;
    }

    // Crabs are creatures, like turtles: they do not despawn (Animal says so), and the ones released
    // from a bucket do not count towards the creature mob cap either.

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || fromBucket();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElseGet(() -> super.mobInteract(player, hand));
    }

    /**
     * A crab's colour. Saves use the name; the id is only sent to clients, so new colours can go
     * anywhere in the list.
     */
    public enum Variant {
        RED(0, "red"),
        ORANGE(1, "orange"),
        YELLOW(2, "yellow");

        private static final Variant[] BY_ID = values();

        /** Reads a colour saved as its name, or as the number versions before 1.2.0 saved. */
        public static final Codec<Variant> CODEC = Codec.either(Codec.STRING, Codec.INT)
                .xmap(saved -> saved.map(Variant::byName, Variant::byId), variant -> Either.left(variant.getName()));

        private final int id;
        private final String name;

        Variant(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        /** Unknown ids (old or hand-edited NBT) fall back to red instead of crashing. */
        public static Variant byId(int id) {
            return id >= 0 && id < BY_ID.length ? BY_ID[id] : RED;
        }

        /** Unknown names fall back to red, like unknown ids. */
        public static Variant byName(String name) {
            for (Variant variant : BY_ID) {
                if (variant.name.equalsIgnoreCase(name)) {
                    return variant;
                }
            }
            return RED;
        }

        public static Variant random(RandomSource random) {
            return BY_ID[random.nextInt(BY_ID.length)];
        }
    }
}
