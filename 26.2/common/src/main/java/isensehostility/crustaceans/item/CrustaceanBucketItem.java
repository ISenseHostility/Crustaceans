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
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.material.Fluids;

import java.util.Optional;
import java.util.function.Consumer;

/** A bucket of water with a crab or lobster in it. Its tooltip names the colour, like tropical fish buckets do. */
public class CrustaceanBucketItem extends MobBucketItem {

    public CrustaceanBucketItem(EntityType<? extends Mob> type, Properties properties) {
        super(type, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        variantLine(stack).ifPresent(tooltip);
    }

    /**
     * The colour of the crab or lobster in the bucket, as a grey line. Empty for a bucket that has never
     * held one (from the creative tab, for example): what comes out of it gets a random colour.
     */
    public static Optional<Component> variantLine(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
        if (data.isEmpty()) {
            return Optional.empty();
        }
        CompoundTag tag = data.copyTag();
        Optional<String> key;
        if (stack.is(ModItems.CRAB_BUCKET.asItemLike().asItem())) {
            key = tag.read(CrabEntity.VARIANT_KEY, CrabEntity.Variant.CODEC).map(variant -> "entity.crustaceans.crab.variant." + variant.getName());
        } else if (stack.is(ModItems.LOBSTER_BUCKET.asItemLike().asItem())) {
            key = tag.read(LobsterEntity.VARIANT_KEY, LobsterEntity.Variant.CODEC).map(variant -> "entity.crustaceans.lobster.variant." + variant.getName());
        } else {
            key = Optional.empty();
        }
        return key.map(it -> Component.translatable(it).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
