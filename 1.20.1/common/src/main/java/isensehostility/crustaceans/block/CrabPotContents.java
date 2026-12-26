package isensehostility.crustaceans.block;

import isensehostility.crustaceans.Crustaceans;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

/** What is in a crab pot. The names are the values of the block's "contents" property. */
public enum CrabPotContents implements StringRepresentable {
    EMPTY("empty"),
    BAIT("bait"),
    CRAB("crab"),
    LOBSTER("lobster");

    private final String name;

    CrabPotContents(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** Whether something got caught. */
    public boolean isCatch() {
        return this == CRAB || this == LOBSTER;
    }

    /** What this catch gives. Only catches have such a table. */
    public ResourceLocation lootTable() {
        return Crustaceans.id("gameplay/crab_pot/" + name);
    }
}
