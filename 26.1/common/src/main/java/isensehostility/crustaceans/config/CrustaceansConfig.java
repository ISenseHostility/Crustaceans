package isensehostility.crustaceans.config;

import isensehostility.crustaceans.Crustaceans;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.config.reflection.Comment;
import net.blay09.mods.balm.platform.config.reflection.Config;

@Config(Crustaceans.MOD_ID)
public class CrustaceansConfig {

    @Comment("How crabs pinch whatever walks into them.")
    public Pinching pinching = new Pinching();

    @Comment("Natural spawning. Biomes are set by the crustaceans:spawns_crabs and crustaceans:spawns_lobsters biome tags. Changes apply after a world restart.")
    public Spawning spawning = new Spawning();

    public static class Pinching {
        @Comment("Damage dealt by one pinch (in half-hearts). Set to 0 to turn pinching off.")
        public double damage = 2.0;

        @Comment("If true, crabs also pinch on Peaceful difficulty.")
        public boolean pinchInPeaceful = false;

        @Comment("If true, crabs also pinch other mobs (turtles, villagers, pets...), not just players.")
        public boolean pinchOtherMobs = false;

        @Comment("If true, crabs that have a name, are on a lead or were released from a bucket also pinch. Baby crabs never pinch.")
        public boolean petCrabsPinch = false;
    }

    public static class Spawning {
        @Comment("If true, crabs spawn naturally.")
        public boolean crabs = true;

        @Comment("Spawn weight of crabs. Higher is more common.")
        public int crabWeight = 12;

        @Comment("Smallest crab group.")
        public int crabMinGroupSize = 2;

        @Comment("Largest crab group.")
        public int crabMaxGroupSize = 4;

        @Comment("If true, lobsters spawn naturally.")
        public boolean lobsters = true;

        @Comment("Spawn weight of lobsters. Higher is more common.")
        public int lobsterWeight = 12;

        @Comment("Smallest lobster group.")
        public int lobsterMinGroupSize = 3;

        @Comment("Largest lobster group.")
        public int lobsterMaxGroupSize = 6;
    }

    private static final CrustaceansConfig DEFAULTS = new CrustaceansConfig();

    /** The loaded config, or the defaults if Balm has not loaded it (yet). */
    public static CrustaceansConfig getActive() {
        CrustaceansConfig active = Balm.config().getActiveConfig(CrustaceansConfig.class);
        return active != null ? active : DEFAULTS;
    }
}
