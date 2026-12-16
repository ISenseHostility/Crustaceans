package isensehostility.crustaceans.platform;

import isensehostility.crustaceans.registry.ModSpawns;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.blay09.mods.balm.world.entity.BalmEntityTypeRegistrar;
import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;

import java.util.function.Consumer;

/**
 * Where the mod's entity types, items and creative tab are registered and its natural spawns added:
 * through Balm, except on Forge, where Balm's registrars crash and Balm adds no spawns from 26.3 on,
 * so Forge brings its own (see ForgeRegistrars).
 */
public interface ModRegistrars {

    void entityTypes(Consumer<BalmEntityTypeRegistrar> initializer);

    void items(Consumer<BalmItemRegistrar> initializer);

    void creativeModeTabs(Consumer<BalmCreativeModeTabRegistrar> initializer);

    /** Adds the natural spawns to their biomes. */
    void naturalSpawns();

    static ModRegistrars of(BalmRegistrars registrars) {
        return new ModRegistrars() {
            @Override
            public void entityTypes(Consumer<BalmEntityTypeRegistrar> initializer) {
                registrars.entityTypes(initializer);
            }

            @Override
            public void items(Consumer<BalmItemRegistrar> initializer) {
                registrars.items(initializer);
            }

            @Override
            public void creativeModeTabs(Consumer<BalmCreativeModeTabRegistrar> initializer) {
                registrars.creativeModeTabs(initializer);
            }

            @Override
            public void naturalSpawns() {
                ModSpawns.initialize();
            }
        };
    }
}
