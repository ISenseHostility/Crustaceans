package isensehostility.crustaceans.entity;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import isensehostility.crustaceans.config.CrustaceansConfig;
import isensehostility.crustaceans.registry.ModDamageTypes;
import isensehostility.crustaceans.registry.ModEntities;
import isensehostility.crustaceans.registry.ModItems;
import isensehostility.crustaceans.registry.ModSounds;
import isensehostility.crustaceans.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Lobsters live on the sea floor. They are animals rather than vanilla water animals, because only animals
 * can breed; what water animals do differently is at the end of this class.
 */
public class LobsterEntity extends Animal implements Bucketable {

    /**
     * Where the colour is saved, in the entity and in bucket data: its name, such as "blue". Versions
     * before 1.2.0 saved a number there, which still loads.
     */
    public static final String VARIANT_KEY = "Variant";

    /** Where buckets keep a lobster's age (negative for babies), as axolotl buckets do. Since 1.5.0. */
    public static final String AGE_KEY = "Age";

    /** Where buckets keep whether a golden dandelion stopped the baby from growing up, as axolotl buckets do. Since 1.6.0. */
    public static final String AGE_LOCKED_KEY = "AgeLocked";

    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(LobsterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FROM_BUCKET = SynchedEntityData.defineId(LobsterEntity.class, EntityDataSerializers.BOOLEAN);

    /** Entity events that start the claw animations on clients. Vanilla uses neither number. */
    private static final byte PINCH_EVENT = 101;
    private static final byte CLACK_EVENT = 102;

    /** How close, in blocks, whoever hits a lobster must be for it to pinch back. */
    private static final double PINCH_BACK_REACH = 2.0;

    /** Client side: the claw animations, started by the entity events above. */
    public final AnimationState pinchAnimationState = new AnimationState();
    public final AnimationState clackAnimationState = new AnimationState();

    public LobsterEntity(EntityType<? extends LobsterEntity> type, Level level) {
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

    public static boolean checkLobsterSpawnRules(EntityType<LobsterEntity> type, ServerLevelAccessor level, EntitySpawnReason spawnReason, BlockPos pos, RandomSource random) {
        return pos.getY() < level.getSeaLevel() - 4 && pos.getY() > level.getSeaLevel() - 30;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        goalSelector.addGoal(3, new TemptGoal(this, 1.25, stack -> stack.is(ModTags.LOBSTER_FOOD), false));
        goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        goalSelector.addGoal(5, new BackToSeaGoal(this));
        goalSelector.addGoal(6, new SeaStrollGoal(this));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, Variant.RED.getId());
        builder.define(DATA_FROM_BUCKET, false);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && isAlive()) {
            pinchBack(level, source);
        }
        return hurt;
    }

    /**
     * Pinches whoever just hit this lobster, if they did it by hand from close by: arrows, tridents
     * and blows from further than PINCH_BACK_REACH go unanswered. Follows the crabs' rules for
     * damage, Peaceful and other mobs, and pinches back once per hit (the attacker's i-frames). Babies
     * never pinch.
     */
    private void pinchBack(ServerLevel level, DamageSource source) {
        CrustaceansConfig.Pinching pinching = CrustaceansConfig.getActive().pinching;
        if (!pinching.lobstersPinchBack || pinching.damage() <= 0.0F || isBaby()) {
            return;
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL && !pinching.pinchInPeaceful) {
            return;
        }
        if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker
                || attacker instanceof LobsterEntity || !attacker.isAlive()
                || !EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(attacker)
                || distanceToSqr(attacker) > PINCH_BACK_REACH * PINCH_BACK_REACH) {
            return;
        }
        if (!(attacker instanceof Player || (pinching.pinchOtherMobs && attacker instanceof Mob))) {
            return;
        }
        if (attacker.hurtServer(level, ModDamageTypes.pinch(this), pinching.damage())) {
            playSound(ModSounds.LOBSTER_PINCH, 1.0F, getVoicePitch());
            level.broadcastEntityEvent(this, PINCH_EVENT);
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
        return ModSounds.LOBSTER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LOBSTER_DEATH;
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
        playSound(ModSounds.LOBSTER_STEP, 0.15F, 1.0F);
    }

    // The idle clack. Lobsters come in larger groups than crabs, so each one clacks less often.
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.LOBSTER_AMBIENT;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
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
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData spawnGroupData) {
        setVariant(Variant.random(level.getRandom(), CrustaceansConfig.getActive().spawning.blueLobsterChance()));
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString(VARIANT_KEY, getVariant().getName());
        output.putBoolean("FromBucket", fromBucket());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setVariant(input.read(VARIANT_KEY, Variant.CODEC).orElse(Variant.RED));
        setFromBucket(input.getBooleanOr("FromBucket", false));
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

    /** Buckets keep the colour, and the age like axolotl buckets do, so a baby lobster stays a baby, for good if it got a golden dandelion. */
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
        return new ItemStack(ModItems.LOBSTER_BUCKET.asItemLike());
    }

    @Override
    public SoundEvent getPickupSound() {
        return ModSounds.LOBSTER_BUCKET_FILL;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToPlayer) {
        return !fromBucket() && !hasCustomName();
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || fromBucket();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElseGet(() -> {
            InteractionResult result = super.mobInteract(player, hand);
            // Wild lobsters despawn like fish. One that someone has fed stays, as hoglins do.
            if (result.consumesAction()) {
                setPersistenceRequired();
            }
            return result;
        });
    }

    /** Lobsters breed on what they follow: the crustaceans:lobster_food tag (seagrass). */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModTags.LOBSTER_FOOD);
    }

    /** A baby lobster takes the colour of one of its parents, so two blue ones have blue babies. */
    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        LobsterEntity baby = ModEntities.lobster().create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            boolean fromPartner = partner instanceof LobsterEntity && getRandom().nextBoolean();
            baby.setVariant(fromPartner ? ((LobsterEntity) partner).getVariant() : getVariant());
        }
        return baby;
    }

    /** Lobsters that someone bred stay, and so do their parents. */
    @Override
    public void finalizeSpawnChildFromBreeding(ServerLevel level, Animal partner, @Nullable AgeableMob baby) {
        super.finalizeSpawnChildFromBreeding(level, partner, baby);
        setPersistenceRequired();
        partner.setPersistenceRequired();
        if (baby != null) {
            baby.setPersistenceRequired();
        }
    }

    /** Lobsters moult as they grow: a baby that grows up leaves a claw behind, as a baby crab does. */
    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (!isBaby() && level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.MOB_DROPS)
                && CrustaceansConfig.getActive().growing.growingLobstersDropClaws) {
            spawnAtLocation(serverLevel, ModItems.CLAW.asItemLike());
        }
    }

    // What vanilla's water animals do and land animals don't. Lobsters breathe under water through the
    // minecraft:can_breathe_under_water entity tag, and survive a trip onto land.

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    /**
     * How much a lobster wants to go to a spot. Land animals like grass and light, which would lead
     * lobsters out of the sea; lobsters like water, also when they flee and when they are on land.
     */
    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return leadsToWater(level, pos) ? 10.0F : 0.0F;
    }

    /**
     * Whether a lobster that heads for the given spot ends up in water. Spots are picked at random and
     * may be inside the ground; the path then goes to the first free block above, so look there.
     */
    private static boolean leadsToWater(LevelReader level, BlockPos pos) {
        BlockPos.MutableBlockPos spot = pos.mutable();
        for (int i = 0; i < 16 && level.getBlockState(spot).isSolid(); i++) {
            spot.move(Direction.UP);
        }
        return level.getFluidState(spot).is(FluidTags.WATER);
    }

    /** Takes a lobster on land to the nearest water it can walk into. Turtles find the sea the same way. */
    private static class BackToSeaGoal extends MoveToBlockGoal {

        /** How far to look, in blocks: to the sides, and up and down. */
        private static final int RANGE = 12;
        private static final int VERTICAL_RANGE = 4;

        BackToSeaGoal(LobsterEntity lobster) {
            super(lobster, 1.5, RANGE, VERTICAL_RANGE);
        }

        @Override
        public boolean canUse() {
            return !mob.isInWater() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !mob.isInWater() && super.canContinueToUse();
        }

        /** Looks again every 3 to 6 seconds. */
        @Override
        protected int nextStartTick(PathfinderMob mob) {
            return reducedTickDelay(60 + mob.getRandom().nextInt(60));
        }

        /** Lobsters walk on the bottom, so the water has to have one right there. */
        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            return level.getFluidState(pos).is(FluidTags.WATER) && !level.getBlockState(pos).isSolid()
                    && level.getBlockState(pos.below()).isSolid();
        }

        /** Into the water, not onto the block as other mobs do. */
        @Override
        protected BlockPos getMoveToTarget() {
            return blockPos;
        }
    }

    /**
     * Wanders like other animals, but looks for a spot in the water. If it finds none, a lobster in the
     * water stays where it is, and one on land goes anywhere, which may bring it closer to the sea.
     */
    private static class SeaStrollGoal extends RandomStrollGoal {

        /** How often to look. One look compares ten random spots, and on a shore few of them are in the water. */
        private static final int LOOKS = 4;

        SeaStrollGoal(LobsterEntity lobster) {
            super(lobster, 1.5);
        }

        @Nullable
        @Override
        protected Vec3 getPosition() {
            Vec3 target = null;
            for (int i = 0; i < LOOKS; i++) {
                target = super.getPosition();
                if (target != null && leadsToWater(mob.level(), BlockPos.containing(target))) {
                    return target;
                }
            }
            return mob.isInWater() ? null : target;
        }
    }

    /**
     * A lobster's colour. Saves use the name; the id is only sent to clients, so new colours can go
     * anywhere in the list.
     */
    public enum Variant {
        RED(0, "red"),
        BLUE(1, "blue"),
        BROWN(2, "brown");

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

        /** Blue with the given chance (0 to 1), since blue lobsters are a rare find; red or brown otherwise. */
        public static Variant random(RandomSource random, double blueChance) {
            if (random.nextDouble() < blueChance) {
                return BLUE;
            }
            return random.nextBoolean() ? RED : BROWN;
        }
    }
}
