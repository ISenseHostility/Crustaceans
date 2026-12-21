package isensehostility.crustaceans.entity;

import isensehostility.crustaceans.config.CrustaceansConfig;
import isensehostility.crustaceans.registry.ModDamageTypes;
import isensehostility.crustaceans.registry.ModItems;
import isensehostility.crustaceans.registry.ModSounds;
import isensehostility.crustaceans.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class CrabEntity extends Animal implements Bucketable {

    /**
     * Where the colour is saved, in the entity and in bucket data: its name, such as "orange". Versions
     * before 1.2.0 saved a number there, which still loads.
     */
    public static final String VARIANT_KEY = "Variant";

    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(CrabEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FROM_BUCKET = SynchedEntityData.defineId(CrabEntity.class, EntityDataSerializers.BOOLEAN);

    public CrabEntity(EntityType<? extends CrabEntity> type, Level level) {
        super(type, level);
        setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
        setPathfindingMalus(BlockPathTypes.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.15);
    }

    public static boolean checkCrabSpawnRules(EntityType<CrabEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return pos.getY() < level.getSeaLevel() + 8 && TurtleEggBlock.onSand(level, pos) && isBrightEnoughToSpawn(level, pos);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(3, new TemptGoal(this, 1.25, Ingredient.of(ModTags.CRAB_FOOD), false));
        // Wandering crabs walk out of the water and pick sand over other ground, and a crab on sand only
        // wanders to more sand, so they stay on the beach. Food still leads them anywhere.
        goalSelector.addGoal(5, new BeachStrollGoal(this));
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
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_VARIANT, Variant.RED.getId());
        entityData.define(DATA_FROM_BUCKET, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel && isAlive()) {
            pinchTouchingEntities();
        }
    }

    /**
     * Pinches whatever stands in the crab. Runs on the server only; i-frames limit it to one hit per
     * half second. The settings are checked before anything is looked up, and unless other mobs can
     * be pinched only players are looked up.
     */
    private void pinchTouchingEntities() {
        CrustaceansConfig.Pinching pinching = CrustaceansConfig.getActive().pinching;
        if (!pinchesNow(level(), pinching)) {
            return;
        }

        Class<? extends LivingEntity> targetType = pinching.pinchOtherMobs ? LivingEntity.class : Player.class;
        List<? extends LivingEntity> touching = level().getEntitiesOfClass(targetType, getBoundingBox(), this::canPinch);
        if (touching.isEmpty()) {
            return;
        }

        DamageSource source = ModDamageTypes.pinch(this);
        boolean pinched = false;
        for (LivingEntity target : touching) {
            if (target instanceof Player || (pinching.pinchOtherMobs && target instanceof Mob)) {
                pinched |= target.hurt(source, pinching.damage());
            }
        }
        // One snap per pinch that landed, however many were pinched.
        if (pinched) {
            playSound(ModSounds.CRAB_PINCH.get(), 1.0F, getVoicePitch());
        }
    }

    /**
     * Whether this crab pinches at all right now. Babies never do, and neither do crabs that someone
     * has named, put on a lead or released from a bucket, unless petCrabsPinch is set.
     */
    private boolean pinchesNow(Level level, CrustaceansConfig.Pinching pinching) {
        if (pinching.damage() <= 0.0F || isBaby()) {
            return false;
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL && !pinching.pinchInPeaceful) {
            return false;
        }
        return pinching.petCrabsPinch || !isPet();
    }

    /** A crab that someone has named, put on a lead or released from a bucket. */
    private boolean isPet() {
        return hasCustomName() || isLeashed() || fromBucket();
    }

    private boolean canPinch(LivingEntity entity) {
        return entity != this
                && !(entity instanceof CrabEntity)
                && entity.isAlive()
                && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    // Crabs do not breed, so no item should put them in love mode (they used to eat wheat for nothing).
    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CRAB_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CRAB_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(ModSounds.CRAB_STEP.get(), 0.15F, 1.0F);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag dataTag) {
        setVariant(Variant.random(level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, dataTag);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(VARIANT_KEY, getVariant().getName());
        tag.putBoolean("FromBucket", fromBucket());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setVariant(Variant.read(tag).orElse(Variant.RED));
        setFromBucket(tag.getBoolean("FromBucket"));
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

    @Override
    public void saveToBucketTag(ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
        bucket.getOrCreateTag().putString(VARIANT_KEY, getVariant().getName());
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        Variant.read(tag).ifPresent(this::setVariant);
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(ModItems.CRAB_BUCKET.get());
    }

    @Override
    public SoundEvent getPickupSound() {
        return ModSounds.CRAB_BUCKET_FILL.get();
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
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

        /**
         * Reads a colour saved as its name, or as the number versions before 1.2.0 saved. Empty when
         * the tag holds neither.
         */
        public static Optional<Variant> read(CompoundTag tag) {
            if (tag.contains(VARIANT_KEY, Tag.TAG_STRING)) {
                return Optional.of(byName(tag.getString(VARIANT_KEY)));
            }
            if (tag.contains(VARIANT_KEY, Tag.TAG_ANY_NUMERIC)) {
                return Optional.of(byId(tag.getInt(VARIANT_KEY)));
            }
            return Optional.empty();
        }

        public static Variant random(RandomSource random) {
            return BY_ID[random.nextInt(BY_ID.length)];
        }
    }
}
