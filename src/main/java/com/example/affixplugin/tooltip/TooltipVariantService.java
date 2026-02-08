package com.example.affixplugin.tooltip;

import com.example.affixplugin.components.ItemAffixComponent;
import com.example.affixplugin.enums.AffixType;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.inventory.ItemStack;

public final class TooltipVariantService {
    private TooltipVariantService() {
    }

    public static ItemStack convertToTooltipVariant(
        ItemStack stack,
        String baseItemId,
        ItemAffixComponent affixData,
        AffixType affix,
        String primaryStatText
    ) {
        String variantId = buildVariantId(baseItemId, affix.name());
        Item variantItem = Item.getAssetMap().getAsset(variantId);
        if (variantItem == null || variantItem == Item.UNKNOWN) {
            return new ItemStack(
                stack.getItemId(),
                stack.getQuantity(),
                stack.getDurability(),
                stack.getMaxDurability(),
                stack.getMetadata()
            );
        }
        return new ItemStack(
            variantId,
            stack.getQuantity(),
            stack.getDurability(),
            stack.getMaxDurability(),
            stack.getMetadata()
        );
    }

    private static String buildVariantId(String baseItemId, String affixName) {
        return baseItemId + "_Affix_" + affixName;
    }
}
