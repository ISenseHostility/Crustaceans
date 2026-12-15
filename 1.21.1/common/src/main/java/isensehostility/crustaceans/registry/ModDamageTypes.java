package isensehostility.crustaceans.registry;

import isensehostility.crustaceans.Crustaceans;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

public final class ModDamageTypes {

    /** Defined in data/crustaceans/damage_type/pinch.json. */
    public static final ResourceKey<DamageType> PINCH = ResourceKey.create(Registries.DAMAGE_TYPE, Crustaceans.id("pinch"));

    private ModDamageTypes() {
    }

    public static DamageSource pinch(Entity attacker) {
        return new DamageSource(attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(PINCH), attacker);
    }
}
