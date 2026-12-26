package isensehostility.crustaceans.client.item;

import com.mojang.serialization.MapCodec;
import isensehostility.crustaceans.item.CrustaceanBucketItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The item model property crustaceans:bucket_variant: the number of the colour of the crab or lobster in a
 * bucket. The item models in assets/crustaceans/items pick the bucket's icon by it.
 */
public record BucketVariantProperty() implements RangeSelectItemModelProperty {

    public static final MapCodec<BucketVariantProperty> CODEC = MapCodec.unit(new BucketVariantProperty());

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        return CrustaceanBucketItem.variantId(stack);
    }

    @Override
    public MapCodec<BucketVariantProperty> type() {
        return CODEC;
    }
}
