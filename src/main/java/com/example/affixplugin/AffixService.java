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

    public static ItemStack withRolledAffix(ItemStack stack, AffixType affix) {
        String baseItemId = stack.getFromMetadataOrNull(BASE_ITEM_ID_META_KEY, Codec.STRING);
        if (baseItemId == null || baseItemId.isBlank()) {
            baseItemId = stack.getItemId();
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
}
