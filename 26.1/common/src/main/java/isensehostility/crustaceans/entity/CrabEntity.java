package isensehostility.crustaceans.entity;

import isensehostility.crustaceans.config.CrustaceansConfig;
import isensehostility.crustaceans.registry.ModDamageTypes;
import isensehostility.crustaceans.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class CrabEntity extends Animal implements Bucketable {

    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(CrabEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FROM_BUCKET = SynchedEntityData.defineId(CrabEntity.class, EntityDataSerializers.BOOLEAN);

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
        return pos.getY() < level.getSeaLevel() + 8 && TurtleEggBlock.onSand(level, pos) && isBrightEnoughToSpawn(level, pos);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(3, new TemptGoal(this, 1.25, stack -> stack.is(Items.SEAGRASS), false));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, Variant.RED.getId());
        builder.define(DATA_FROM_BUCKET, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel serverLevel && isAlive()) {
            pinchTouchingEntities(serverLevel);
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
        for (LivingEntity target : touching) {
            if (target instanceof Player || (pinching.pinchOtherMobs && target instanceof Mob)) {
                target.hurtServer(level, source, (float) pinching.damage);
            }
        }
    }

    /**
     * Whether this crab pinches at all right now. Babies never do, and neither do crabs that someone
     * has named, put on a lead or released from a bucket, unless petCrabsPinch is set.
     */
    private boolean pinchesNow(Level level, CrustaceansConfig.Pinching pinching) {
        if (pinching.damage <= 0.0 || isBaby()) {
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
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData spawnGroupData) {
        setVariant(Variant.random(level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Variant", getVariant().getId());
        output.putBoolean("FromBucket", fromBucket());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setVariant(Variant.byId(input.getIntOr("Variant", 0)));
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

    @Override
    public void saveToBucketTag(ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> tag.putInt("Variant", getVariant().getId()));
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        tag.getInt("Variant").ifPresent(id -> setVariant(Variant.byId(id)));
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(ModItems.CRAB_BUCKET.asItemLike());
    }

    @Override
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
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
        return Bucketable.bucketMobPickup(player, hand, this).orElseGet(() -> super.mobInteract(player, hand));
    }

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

        public static Variant random(RandomSource random) {
            return BY_ID[random.nextInt(BY_ID.length)];
        }
    }
}
