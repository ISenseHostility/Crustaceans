package isensehostility.crustaceans.config;

import isensehostility.crustaceans.Crustaceans;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.config.reflection.Comment;
import net.blay09.mods.balm.api.config.reflection.Config;
import net.minecraft.util.Mth;

/**
 * The mod's settings. Option names in the in-game config screen come from the config.crustaceans.*
 * keys in the language files. Balm for this Minecraft version cannot declare ranges, so each comment
 * states its range and the code keeps values within it.
 */
@Config(Crustaceans.MOD_ID)
public class CrustaceansConfig {

    @Comment("How crabs pinch whatever walks into them, and lobsters whoever hits them.")
    public Pinching pinching = new Pinching();

    @Comment("Natural spawning. Biomes are set by the crustaceans:spawns_crabs and crustaceans:spawns_lobsters biome tags. Changes apply after a world restart.")
    public Spawning spawning = new Spawning();

    @Comment("Baby crabs and lobsters growing up.")
    public Growing growing = new Growing();

    @Comment("How crab pots catch.")
    public CrabPot crabPot = new CrabPot();

    public static class Pinching {
        @Comment("Damage dealt by one pinch (in half-hearts), from 0 to 100. Set to 0 to turn pinching off.")
        public double damage = 2.0;

        @Comment("If true, crabs and lobsters also pinch on Peaceful difficulty.")
        public boolean pinchInPeaceful = false;

        @Comment("If true, crabs and lobsters also pinch other mobs (turtles, villagers, pets...), not just players.")
        public boolean pinchOtherMobs = false;

        @Comment("If true, crabs that were bred, have a name, are on a lead or were released from a bucket also pinch. Baby crabs never pinch.")
        public boolean petCrabsPinch = false;

        @Comment("If true, sneaking players don't get pinched by crabs.")
        public boolean sneakingAvoidsPinches = true;

        @Comment("If true, lobsters pinch whoever hits them from 2 blocks away or closer.")
        public boolean lobstersPinchBack = true;

        /** The damage, kept within its range in case the file was edited by hand. */
        public float damage() {
            return (float) Mth.clamp(damage, 0.0, 100.0);
        }
    }

    public static class Spawning {
        @Comment("If true, crabs spawn naturally.")
        public boolean crabs = true;

        @Comment("Spawn weight of crabs, from 0 to 1000. Higher is more common.")
        public int crabWeight = 12;

        @Comment("Smallest crab group, from 1 to 16.")
        public int crabMinGroupSize = 2;

        @Comment("Largest crab group, from 1 to 16.")
        public int crabMaxGroupSize = 4;

        @Comment("If true, lobsters spawn naturally.")
        public boolean lobsters = true;

        @Comment("Spawn weight of lobsters, from 0 to 1000. Higher is more common.")
        public int lobsterWeight = 12;

        @Comment("Smallest lobster group, from 1 to 16.")
        public int lobsterMinGroupSize = 3;

        @Comment("Largest lobster group, from 1 to 16.")
        public int lobsterMaxGroupSize = 6;

        @Comment("How many lobsters in 100 are blue, from 0 to 100. The others are red or brown. Counts for lobsters that spawn from now on, without a restart.")
        public double blueLobsterChance = 2.0;

        /** The chance of a blue lobster, from 0 to 1. */
        public double blueLobsterChance() {
            return Mth.clamp(blueLobsterChance, 0.0, 100.0) / 100.0;
        }

        /** A spawn weight, kept within its range in case the file was edited by hand. */
        public static int weight(int weight) {
            return Mth.clamp(weight, 0, 1000);
        }

        /** A group size, kept within its range in case the file was edited by hand. */
        public static int groupSize(int size) {
            return Mth.clamp(size, 1, 16);
        }
    }

    public static class Growing {
        @Comment("If true, a baby crab drops a claw when it grows up.")
        public boolean growingCrabsDropClaws = true;

        @Comment("If true, a baby lobster drops a claw when it grows up.")
        public boolean growingLobstersDropClaws = true;
    }

    public static class CrabPot {
        @Comment("How many minutes a baited crab pot under water takes to catch something, on average, from 0.05 to 1440. Each catch takes between half and one and a half times this long.")
        public double minutesPerCatch = 5.0;

        /** The average wait in ticks, with the option kept within its range in case the file was edited by hand. */
        public double ticksPerCatch() {
            return Mth.clamp(minutesPerCatch, 0.05, 1440.0) * 60.0 * 20.0;
        }
    }

    public static CrustaceansConfig getActive() {
        return Balm.getConfig().getActiveConfig(CrustaceansConfig.class);
    }
}
