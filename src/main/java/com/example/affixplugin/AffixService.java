package com.example.affixplugin;

import com.example.affixplugin.components.ItemAffixComponent;
import com.example.affixplugin.enums.AffixType;
import com.example.affixplugin.enums.AffixType.AffixFamily;
import com.example.affixplugin.enums.AffixType.AffixTarget;
import com.example.affixplugin.tooltip.TooltipVariantService;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.inventory.ItemStack;

public final class AffixService {
    public static final KeyedCodec<ItemAffixComponent> AFFIX_DATA_CODEC =
        new KeyedCodec<>("AffixData", ItemAffixComponent.CODEC);

    public static final String PREFIX_META_KEY = "AffixDisplayPrefix";
    public static final String DAMAGE_META_KEY = "AffixDamageMultiplier";
    public static final String MINING_SPEED_META_KEY = "AffixMiningSpeedMultiplier";
    public static final String DURABILITY_META_KEY = "AffixDurabilityMultiplier";
    public static final String DAMAGE_TAKEN_META_KEY = "AffixDamageTakenMultiplier";
    public static final String STAMINA_DRAIN_META_KEY = "AffixStaminaDrainMultiplier";
    public static final String BASE_ITEM_ID_META_KEY = "AffixBaseItemId";
    public static final String REROLL_COUNT_META_KEY = "AffixRerollCount";

    public static final String REFORGE_ORB_ITEM_ID = "Affix_Reforge_Orb";
    public static final int REFORGE_ORB_COST_AFTER_FIRST = 1;

    private AffixService() {
    }

    public static boolean isEligible(ItemStack stack) {
        return getTarget(stack) != null;
    }

    public static boolean hasAffix(ItemStack stack) {
        return stack.getFromMetadataOrNull(AFFIX_DATA_CODEC) != null;
    }

    public static ItemAffixComponent getAffixData(ItemStack stack) {
        return stack.getFromMetadataOrNull(AFFIX_DATA_CODEC);
    }

    public static int getRerollCount(ItemStack stack) {
        Integer count = stack.getFromMetadataOrNull(REROLL_COUNT_META_KEY, Codec.INTEGER);
        if (count == null || count < 0) {
            return 0;
        }
        return count;
    }

    public static ItemStack incrementRerollCount(ItemStack stack) {
        return stack.withMetadata(REROLL_COUNT_META_KEY, Codec.INTEGER, getRerollCount(stack) + 1);
    }

    public static boolean requiresOrbCost(ItemStack stack) {
        return getRerollCount(stack) > 0;
    }

    public static boolean isReforgeOrbItemId(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return false;
        }
        return REFORGE_ORB_ITEM_ID.equals(itemId)
            || itemId.endsWith("/" + REFORGE_ORB_ITEM_ID);
    }

    public static ItemStack withRolledAffix(ItemStack stack, AffixType affix) {
        String baseItemId = stack.getFromMetadataOrNull(BASE_ITEM_ID_META_KEY, Codec.STRING);
        if (baseItemId == null || baseItemId.isBlank()) {
            baseItemId = stack.getItemId();
            int affixIndex = baseItemId.indexOf("_Affix_");
            if (affixIndex > 0) {
                baseItemId = baseItemId.substring(0, affixIndex);
            }
        }

        ItemAffixComponent affixData = ItemAffixComponent.fromAffixType(affix);
        ItemStack updated = stack
            .withMetadata(AFFIX_DATA_CODEC, affixData)
            .withMetadata(PREFIX_META_KEY, Codec.STRING, affix.getDisplayPrefix())
            .withMetadata(DAMAGE_META_KEY, Codec.FLOAT, affix.getDamageMultiplier())
            .withMetadata(MINING_SPEED_META_KEY, Codec.FLOAT, affix.getMiningSpeedMultiplier())
            .withMetadata(DURABILITY_META_KEY, Codec.FLOAT, affix.getDurabilityMultiplier())
            .withMetadata(DAMAGE_TAKEN_META_KEY, Codec.FLOAT, affix.getDamageTakenMultiplier())
            .withMetadata(STAMINA_DRAIN_META_KEY, Codec.FLOAT, affix.getStaminaDrainMultiplier())
            .withMetadata(BASE_ITEM_ID_META_KEY, Codec.STRING, baseItemId);

        if (updated.getMaxDurability() > 0.0d) {
            double oldMax = updated.getMaxDurability();
            double oldCurrent = updated.getDurability();
            double newMax = Math.max(1.0d, oldMax * affix.getDurabilityMultiplier());
            double ratio = oldMax > 0.0d ? oldCurrent / oldMax : 1.0d;
            double newCurrent = Math.min(newMax, Math.max(0.0d, newMax * ratio));
            updated = updated.withMaxDurability(newMax).withDurability(newCurrent);
        }

        return TooltipVariantService.convertToTooltipVariant(
            updated,
            baseItemId,
            affixData,
            affix,
            describePrimaryStat(updated, affix)
        );
    }

    public static AffixType rollForStack(ItemStack stack) {
        AffixTarget target = getTarget(stack);
        if (target == null) {
            throw new IllegalArgumentException("Item is not eligible for affixes: " + stack.getItemId());
        }
        return AffixType.roll(target, getFamily(stack, target));
    }

    public static ItemStack affixIfEligible(ItemStack stack) {
        if (stack == null || stack.isEmpty() || hasAffix(stack) || !isEligible(stack)) {
            return stack;
        }

        AffixType affix = rollForStack(stack);
        return withRolledAffix(stack, affix);
    }

    public static AffixType rollForStackDifferent(ItemStack stack) {
        AffixType current = getCurrentAffixType(stack);
        if (current == null) {
            return rollForStack(stack);
        }

        for (int attempts = 0; attempts < 64; attempts++) {
            AffixType rolled = rollForStack(stack);
            if (rolled != current) {
                return rolled;
            }
        }

        throw new IllegalStateException("Failed to roll a different affix for item: " + stack.getItemId());
    }

    public static String describePrimaryStat(ItemStack stack, AffixType affix) {
        AffixTarget target = getTarget(stack);
        if (target == AffixTarget.WEAPON) {
            return "x" + affix.getDamageMultiplier() + " damage, x"
                + affix.getStaminaDrainMultiplier() + " stamina drain";
        }
        if (target == AffixTarget.TOOL) {
            return "x" + affix.getMiningSpeedMultiplier() + " mining speed";
        }
        if (target == AffixTarget.ARMOR) {
            return "x" + affix.getDurabilityMultiplier() + " durability, x"
                + affix.getDamageTakenMultiplier() + " damage taken";
        }
        return "no stats";
    }

    public static String resolveItemName(ItemStack stack) {
        Item item = stack.getItem();
        if (item == null) {
            return stack.getItemId();
        }
        if (item.getTranslationProperties() != null && item.getTranslationProperties().getName() != null) {
            return item.getTranslationProperties().getName();
        }
        return item.getId();
    }

    public static String resolveItemTranslationKey(ItemStack stack) {
        Item item = stack.getItem();
        if (item == null) {
            return null;
        }
        return item.getTranslationKey();
    }

    public static AffixUiSummary describeAffixForUi(ItemStack stack) {
        ItemAffixComponent affixData = getAffixData(stack);
        if (affixData == null) {
            return new AffixUiSummary("", "", "No affix yet. First roll is free.");
        }

        try {
            return buildAffixUiSummary(affixData.getAffixTypeEnum());
        }
        catch (IllegalArgumentException ignored) {
            return new AffixUiSummary("", "", "Affix data unavailable.");
        }
    }

    private static AffixTarget getTarget(ItemStack stack) {
        Item item = stack.getItem();
        if (item == null) {
            return null;
        }
        if (item.getWeapon() != null) {
            return AffixTarget.WEAPON;
        }
        if (item.getTool() != null) {
            return AffixTarget.TOOL;
        }
        if (item.getArmor() != null) {
            return AffixTarget.ARMOR;
        }
        return null;
    }

    private static AffixFamily getFamily(ItemStack stack, AffixTarget target) {
        String itemId = stack.getItemId();
        if (itemId == null) {
            return AffixFamily.ANY;
        }

        String normalized = itemId.toLowerCase();
        if (target == AffixTarget.WEAPON) {
            if (containsAny(normalized, "sword", "longsword", "katana")) {
                return AffixFamily.SWORD;
            }
            if (containsAny(normalized, "bow", "crossbow")) {
                return AffixFamily.BOW;
            }
            if (normalized.contains("spear")) {
                return AffixFamily.SPEAR;
            }
            if (containsAny(normalized, "dagger", "daggers", "kunai")) {
                return AffixFamily.DAGGER;
            }
            if (containsAny(normalized, "battleaxe", "weapon_axe", "axe_")) {
                return AffixFamily.AXE_WEAPON;
            }
            if (normalized.contains("staff")) {
                return AffixFamily.STAFF;
            }
            return AffixFamily.ANY;
        }

        if (target == AffixTarget.TOOL) {
            if (normalized.contains("pickaxe")) {
                return AffixFamily.PICKAXE;
            }
            if (normalized.contains("hatchet")) {
                return AffixFamily.AXE_TOOL;
            }
            if (normalized.contains("shovel")) {
                return AffixFamily.SHOVEL;
            }
        }

        return AffixFamily.ANY;
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static AffixType getCurrentAffixType(ItemStack stack) {
        ItemAffixComponent affixData = getAffixData(stack);
        if (affixData == null) {
            return null;
        }
        try {
            return affixData.getAffixTypeEnum();
        }
        catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static AffixUiSummary buildAffixUiSummary(AffixType affix) {
        String buff = "";
        String debuff = "";
        AffixTarget target = affix.getTarget();

        if (target == AffixTarget.WEAPON) {
            buff = appendDelta(buff, "Damage", affix.getDamageMultiplier(), false, true);
            debuff = appendDelta(debuff, "Damage", affix.getDamageMultiplier(), false, false);
            buff = appendDelta(buff, "Stamina drain", affix.getStaminaDrainMultiplier(), true, true);
            debuff = appendDelta(debuff, "Stamina drain", affix.getStaminaDrainMultiplier(), true, false);
        }
        else if (target == AffixTarget.TOOL) {
            buff = appendDelta(buff, "Mining speed", affix.getMiningSpeedMultiplier(), false, true);
            debuff = appendDelta(debuff, "Mining speed", affix.getMiningSpeedMultiplier(), false, false);
        }
        else if (target == AffixTarget.ARMOR) {
            buff = appendDelta(buff, "Durability", affix.getDurabilityMultiplier(), false, true);
            debuff = appendDelta(debuff, "Durability", affix.getDurabilityMultiplier(), false, false);
            buff = appendDelta(buff, "Damage taken", affix.getDamageTakenMultiplier(), true, true);
            debuff = appendDelta(debuff, "Damage taken", affix.getDamageTakenMultiplier(), true, false);
        }

        if (buff.isEmpty()) {
            buff = "No buff";
        }
        if (debuff.isEmpty()) {
            debuff = "No debuff";
        }
        return new AffixUiSummary(buff, debuff, "Current affix: " + affix.getDisplayPrefix());
    }

    private static String appendDelta(
        String existing,
        String statName,
        float multiplier,
        boolean lowerIsBetter,
        boolean wantBuff
    ) {
        float deltaPercent = (multiplier - 1.0f) * 100.0f;
        boolean isBuff = lowerIsBetter ? deltaPercent < 0.0f : deltaPercent > 0.0f;
        if (wantBuff != isBuff || Math.abs(deltaPercent) < 0.01f) {
            return existing;
        }

        String sign = deltaPercent > 0.0f ? "+" : "-";
        String part = statName + " " + sign + trimDecimal(Math.abs(deltaPercent)) + "%";
        return existing.isEmpty() ? part : existing + ", " + part;
    }

    private static String trimDecimal(float value) {
        float rounded = Math.round(value * 10.0f) / 10.0f;
        if (Math.abs(rounded - Math.round(rounded)) < 0.01f) {
            return Integer.toString(Math.round(rounded));
        }
        return Float.toString(rounded);
    }

    public static final class AffixUiSummary {
        public final String buffLine;
        public final String debuffLine;
        public final String detailsLine;

        public AffixUiSummary(String buffLine, String debuffLine, String detailsLine) {
            this.buffLine = buffLine;
            this.debuffLine = debuffLine;
            this.detailsLine = detailsLine;
        }
    }
}
