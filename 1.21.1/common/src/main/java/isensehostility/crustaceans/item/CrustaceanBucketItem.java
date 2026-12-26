package isensehostility.crustaceans.item;

import isensehostility.crustaceans.entity.CrabEntity;
import isensehostility.crustaceans.entity.LobsterEntity;
import isensehostility.crustaceans.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluids;

import java.util.List;
import java.util.Optional;

/** A bucket of water with a crab or lobster in it. Its tooltip names the colour, like tropical fish buckets do. */
public class CrustaceanBucketItem extends MobBucketItem {

    public CrustaceanBucketItem(EntityType<? extends Mob> type, Properties properties) {
        super(type, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        variantLine(stack).ifPresent(tooltip::add);
    }

    /**
     * The colour of the crab or lobster in the bucket, as a grey line. Empty for a bucket that has never
     * held one (from the creative tab, for example): what comes out of it gets a random colour.
     */
    public static Optional<Component> variantLine(ItemStack stack) {
        Optional<String> key = crabVariant(stack).map(variant -> "entity.crustaceans.crab.variant." + variant.getName())
                .or(() -> lobsterVariant(stack).map(variant -> "entity.crustaceans.lobster.variant." + variant.getName()));
        return key.map(it -> Component.translatable(it).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }

    /** The number of that colour, which picks the bucket's icon. 0 (red) for a bucket that has never held anything. */
    public static int variantId(ItemStack stack) {
        return crabVariant(stack).map(CrabEntity.Variant::getId)
                .or(() -> lobsterVariant(stack).map(LobsterEntity.Variant::getId))
                .orElse(0);
    }

    private static Optional<CrabEntity.Variant> crabVariant(ItemStack stack) {
        return stack.is(ModItems.CRAB_BUCKET.asItemLike().asItem()) ? data(stack).flatMap(CrabEntity.Variant::read) : Optional.empty();
    }

    private static Optional<LobsterEntity.Variant> lobsterVariant(ItemStack stack) {
        return stack.is(ModItems.LOBSTER_BUCKET.asItemLike().asItem()) ? data(stack).flatMap(LobsterEntity.Variant::read) : Optional.empty();
    }

    private static Optional<CompoundTag> data(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
        return data.isEmpty() ? Optional.empty() : Optional.of(data.copyTag());
    }
}
