package com.example.affixplugin.enums;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public enum AffixType {
    BLUNT("Blunt", AffixTarget.WEAPON, AffixFamily.ANY, 0.20f, 1.00f, 1.00f, 1.00f, 0.85f, 30),
    SHARP("Sharp", AffixTarget.WEAPON, AffixFamily.ANY, 2.50f, 1.00f, 1.00f, 1.00f, 1.15f, 24),
    TITANIC("Titanic", AffixTarget.WEAPON, AffixFamily.ANY, 22.00f, 1.00f, 1.00f, 1.00f, 1.60f, 2),
    CURSED_EDGE("Cursed", AffixTarget.WEAPON, AffixFamily.ANY, 0.60f, 1.00f, 0.80f, 1.10f, 1.40f, 12),

    DUELIST("Duelist", AffixTarget.WEAPON, AffixFamily.SWORD, 1.75f, 1.00f, 1.10f, 1.00f, 0.90f, 16),
    EXECUTIONER("Executioner", AffixTarget.WEAPON, AffixFamily.SWORD, 3.50f, 1.00f, 0.90f, 1.05f, 1.25f, 8),
    CRACKSHOT("Crackshot", AffixTarget.WEAPON, AffixFamily.BOW, 2.20f, 1.00f, 1.00f, 1.00f, 0.90f, 14),
    SNIPER("Sniper", AffixTarget.WEAPON, AffixFamily.BOW, 4.20f, 1.00f, 0.85f, 1.10f, 1.20f, 6),
    SKIRMISHER("Skirmisher's", AffixTarget.WEAPON, AffixFamily.BOW, 1.85f, 1.00f, 1.00f, 1.00f, 0.70f, 8),
    PIERCING("Piercing", AffixTarget.WEAPON, AffixFamily.SPEAR, 2.00f, 1.00f, 1.00f, 1.00f, 0.90f, 14),
    IMPALING("Impaling", AffixTarget.WEAPON, AffixFamily.SPEAR, 3.80f, 1.00f, 0.90f, 1.10f, 1.20f, 7),
    ASSASSINS("Assassin's", AffixTarget.WEAPON, AffixFamily.DAGGER, 2.90f, 1.00f, 0.95f, 1.00f, 0.75f, 10),
    BUTCHERS("Butcher's", AffixTarget.WEAPON, AffixFamily.AXE_WEAPON, 3.20f, 1.00f, 0.95f, 1.05f, 1.15f, 10),
    ARCANE("Arcane", AffixTarget.WEAPON, AffixFamily.STAFF, 2.40f, 1.00f, 1.00f, 1.00f, 0.95f, 10),

    RUSTED("Rusted", AffixTarget.TOOL, AffixFamily.ANY, 1.00f, 0.20f, 1.00f, 1.00f, 1.00f, 30),
    SWIFT("Swift", AffixTarget.TOOL, AffixFamily.ANY, 1.00f, 3.50f, 1.00f, 1.00f, 1.00f, 24),
    HYPERDRIVE("Hyperdrive", AffixTarget.TOOL, AffixFamily.ANY, 1.00f, 22.00f, 1.00f, 1.00f, 1.00f, 2),
    STICKY("Sticky", AffixTarget.TOOL, AffixFamily.ANY, 1.00f, 0.55f, 0.95f, 1.00f, 1.00f, 12),
    MINERS("Miner's", AffixTarget.TOOL, AffixFamily.PICKAXE, 1.00f, 4.60f, 1.00f, 1.00f, 1.00f, 11),
    LUMBERJACKS("Lumberjack's", AffixTarget.TOOL, AffixFamily.AXE_TOOL, 1.00f, 4.20f, 1.00f, 1.00f, 1.00f, 11),
    DELVERS("Delver's", AffixTarget.TOOL, AffixFamily.SHOVEL, 1.00f, 4.00f, 1.00f, 1.00f, 1.00f, 11),

    FRAGILE("Fragile", AffixTarget.ARMOR, AffixFamily.ANY, 1.00f, 1.00f, 0.20f, 1.35f, 1.00f, 30),
    FORTIFIED("Fortified", AffixTarget.ARMOR, AffixFamily.ANY, 1.00f, 1.00f, 4.00f, 0.75f, 1.00f, 24),
    MYTHIC_PLATE("Mythic", AffixTarget.ARMOR, AffixFamily.ANY, 1.00f, 1.00f, 22.00f, 0.35f, 1.00f, 2),
    WARPED("Warped", AffixTarget.ARMOR, AffixFamily.ANY, 1.00f, 1.00f, 0.65f, 1.15f, 1.00f, 12);

    private final String displayPrefix;
    private final AffixTarget target;
    private final AffixFamily family;
    private final float damageMultiplier;
    private final float miningSpeedMultiplier;
    private final float durabilityMultiplier;
    private final float damageTakenMultiplier;
    private final float staminaDrainMultiplier;
    private final int rarityWeight;

    AffixType(
        String displayPrefix,
        AffixTarget target,
        AffixFamily family,
        float damageMultiplier,
        float miningSpeedMultiplier,
        float durabilityMultiplier,
        float damageTakenMultiplier,
        float staminaDrainMultiplier,
        int rarityWeight
    ) {
        this.displayPrefix = displayPrefix;
        this.target = target;
        this.family = family;
        this.damageMultiplier = damageMultiplier;
        this.miningSpeedMultiplier = miningSpeedMultiplier;
        this.durabilityMultiplier = durabilityMultiplier;
        this.damageTakenMultiplier = damageTakenMultiplier;
        this.staminaDrainMultiplier = staminaDrainMultiplier;
        this.rarityWeight = rarityWeight;
    }

    public String getDisplayPrefix() {
        return displayPrefix;
    }

    public float getDamageMultiplier() {
        return damageMultiplier;
    }

    public float getMiningSpeedMultiplier() {
        return miningSpeedMultiplier;
    }

    public float getDurabilityMultiplier() {
        return durabilityMultiplier;
    }

    public float getDamageTakenMultiplier() {
        return damageTakenMultiplier;
    }

    public float getStaminaDrainMultiplier() {
        return staminaDrainMultiplier;
    }

    public int getRarityWeight() {
        return rarityWeight;
    }

    public AffixTarget getTarget() {
        return target;
    }

    public AffixFamily getFamily() {
        return family;
    }

    public static AffixType roll(AffixTarget target, AffixFamily family) {
        List<AffixType> eligibleAffixes = getEligibleAffixes(target, family);
        int totalWeight = 0;
        for (AffixType affixType : eligibleAffixes) {
            totalWeight += affixType.rarityWeight;
        }

        if (totalWeight <= 0) {
            throw new IllegalStateException("No affixes configured for target " + target);
        }

        int roll = ThreadLocalRandom.current().nextInt(totalWeight);
        int cumulative = 0;
        for (AffixType affixType : eligibleAffixes) {
            cumulative += affixType.rarityWeight;
            if (roll < cumulative) {
                return affixType;
            }
        }

        return eligibleAffixes.get(0);
    }

    private static List<AffixType> getEligibleAffixes(AffixTarget target, AffixFamily requestedFamily) {
        List<AffixType> eligible = new ArrayList<>();
        for (AffixType affixType : values()) {
            if (affixType.target == target && matchesFamily(affixType.family, requestedFamily)) {
                eligible.add(affixType);
            }
        }
        return eligible;
    }

    private static boolean matchesFamily(AffixFamily affixFamily, AffixFamily requestedFamily) {
        return affixFamily == AffixFamily.ANY || requestedFamily == AffixFamily.ANY || affixFamily == requestedFamily;
    }

    public enum AffixTarget {
        WEAPON,
        TOOL,
        ARMOR
    }

    public enum AffixFamily {
        ANY,
        SWORD,
        BOW,
        SPEAR,
        DAGGER,
        AXE_WEAPON,
        STAFF,
        PICKAXE,
        AXE_TOOL,
        SHOVEL
    }
}
