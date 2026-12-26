package isensehostility.crustaceans.client.item;

import isensehostility.crustaceans.Crustaceans;
import isensehostility.crustaceans.item.CrustaceanBucketItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The item property crustaceans:bucket_variant: the colour of the crab or lobster in a bucket. The bucket
 * models pick their icon by it. Item properties stay between 0 and 1, so it is half the colour's number.
 */
public final class BucketVariantProperty implements ClampedItemPropertyFunction {

    public static final ResourceLocation ID = Crustaceans.id("bucket_variant");
    public static final BucketVariantProperty INSTANCE = new BucketVariantProperty();

    private BucketVariantProperty() {
    }

    @Override
    public float unclampedCall(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
        return CrustaceanBucketItem.variantId(stack) / 2.0F;
    }
}
