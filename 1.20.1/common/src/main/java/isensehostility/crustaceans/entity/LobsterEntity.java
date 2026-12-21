package isensehostility.crustaceans.entity;

import isensehostility.crustaceans.registry.ModItems;
import isensehostility.crustaceans.registry.ModSounds;
import isensehostility.crustaceans.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class LobsterEntity extends WaterAnimal implements Bucketable {

    /**
     * Where the colour is saved, in the entity and in bucket data: its name, such as "blue". Versions
     * before 1.2.0 saved a number there, which still loads.
     */
    public static final String VARIANT_KEY = "Variant";

    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(LobsterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FROM_BUCKET = SynchedEntityData.defineId(LobsterEntity.class, EntityDataSerializers.BOOLEAN);

    public LobsterEntity(EntityType<? extends LobsterEntity> type, Level level) {
        super(type, level);
        setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
        setPathfindingMalus(BlockPathTypes.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.15);
    }

    public static boolean checkLobsterSpawnRules(EntityType<LobsterEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return pos.getY() < level.getSeaLevel() - 4 && pos.getY() > level.getSeaLevel() - 30;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(3, new TemptGoal(this, 1.25, Ingredient.of(ModTags.LOBSTER_FOOD), false));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 1.5));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_VARIANT, Variant.RED.getId());
        entityData.define(DATA_FROM_BUCKET, false);
    }

    // Lobsters walk along the sea floor but can also survive a trip onto land.
    @Override
    protected void handleAirSupply(int airSupply) {
        setAirSupply(getMaxAirSupply());
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.LOBSTER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LOBSTER_DEATH.get();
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
        return new ItemStack(ModItems.LOBSTER_BUCKET.get());
    }

    @Override
    public SoundEvent getPickupSound() {
        return ModSounds.LOBSTER_BUCKET_FILL.get();
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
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
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElseGet(() -> super.mobInteract(player, hand));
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
