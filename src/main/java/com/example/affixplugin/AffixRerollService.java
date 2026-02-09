package com.example.affixplugin;

import com.example.affixplugin.enums.AffixType;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;

import javax.annotation.Nullable;

public final class AffixRerollService {
    private AffixRerollService() {
    }

    @Nullable
    public static HeldSlot resolveHeldSlot(Inventory inventory) {
        if (inventory.usingToolsItem()) {
            byte toolsSlot = inventory.getActiveToolsSlot();
            if (toolsSlot >= 0) {
                ItemContainer tools = inventory.getTools();
                ItemStack stack = tools.getItemStack((short) toolsSlot);
                return new HeldSlot(tools, (short) toolsSlot, stack);
            }
        }

        byte hotbarSlot = inventory.getActiveHotbarSlot();
        if (hotbarSlot >= 0) {
            ItemContainer hotbar = inventory.getHotbar();
            ItemStack stack = hotbar.getItemStack((short) hotbarSlot);
            return new HeldSlot(hotbar, (short) hotbarSlot, stack);
        }

        return null;
    }

    @Nullable
    public static HeldSlot resolveRerollTargetSlot(Inventory inventory, String excludedItemId) {
        HeldSlot held = resolveHeldSlot(inventory);
        if (held == null) {
            return null;
        }
        if (isEligibleTarget(held.stack, excludedItemId)) {
            return held;
        }

        if (!inventory.usingToolsItem()) {
            byte toolsSlot = inventory.getActiveToolsSlot();
            if (toolsSlot >= 0) {
                ItemContainer tools = inventory.getTools();
                ItemStack toolsStack = tools.getItemStack((short) toolsSlot);
                if (isEligibleTarget(toolsStack, excludedItemId)) {
                    return new HeldSlot(tools, (short) toolsSlot, toolsStack);
                }
            }
        }

        return null;
    }

    public static boolean hasItem(Inventory inventory, String itemId, int quantity) {
        return countItem(inventory, itemId) >= quantity;
    }

    public static boolean consumeItem(Inventory inventory, String itemId, int quantity) {
        if (!hasItem(inventory, itemId, quantity)) {
            return false;
        }

        int remaining = quantity;
        for (ItemContainer container : allContainers(inventory)) {
            if (container == null || remaining <= 0) {
                continue;
            }

            for (short slot = 0; slot < container.getCapacity() && remaining > 0; slot++) {
                ItemStack stack = container.getItemStack(slot);
                if (stack == null || stack.isEmpty() || !itemIdMatches(itemId, stack.getItemId())) {
                    continue;
                }

                int remove = Math.min(remaining, stack.getQuantity());
                int newQuantity = stack.getQuantity() - remove;
                if (newQuantity > 0) {
                    container.setItemStackForSlot(slot, stack.withQuantity(newQuantity));
                }
                else {
                    container.removeItemStackFromSlot(slot);
                }
                remaining -= remove;
            }
        }

        return remaining <= 0;
    }

    public static RerollOutcome reroll(ItemContainer container, short slot, ItemStack original) {
        boolean rerolled = AffixService.hasAffix(original);
        AffixType affix = AffixService.rollForStackDifferent(original);

        ItemStack updated = AffixService.withRolledAffix(original, affix);
        updated = AffixService.incrementRerollCount(updated);
        container.setItemStackForSlot(slot, updated);

        return new RerollOutcome(updated, affix, rerolled, AffixService.getRerollCount(updated));
    }

    private static int countItem(Inventory inventory, String itemId) {
        int total = 0;
        for (ItemContainer container : allContainers(inventory)) {
            if (container == null) {
                continue;
            }

            for (short slot = 0; slot < container.getCapacity(); slot++) {
                ItemStack stack = container.getItemStack(slot);
                if (stack != null && !stack.isEmpty() && itemIdMatches(itemId, stack.getItemId())) {
                    total += stack.getQuantity();
                }
            }
        }
        return total;
    }

    private static ItemContainer[] allContainers(Inventory inventory) {
        return new ItemContainer[] {
            inventory.getTools(),
            inventory.getHotbar(),
            inventory.getUtility(),
            inventory.getArmor(),
            inventory.getStorage(),
            inventory.getBackpack()
        };
    }

    private static boolean isEligibleTarget(ItemStack stack, String excludedItemId) {
        return stack != null
            && !stack.isEmpty()
            && !itemIdMatches(excludedItemId, stack.getItemId())
            && AffixService.isEligible(stack);
    }

    private static boolean itemIdMatches(String expectedItemId, String actualItemId) {
        if (expectedItemId == null || actualItemId == null) {
            return false;
        }
        if (AffixService.REFORGE_ORB_ITEM_ID.equals(expectedItemId)) {
            return AffixService.isReforgeOrbItemId(actualItemId);
        }
        return expectedItemId.equals(actualItemId);
    }

    public static final class HeldSlot {
        public final ItemContainer container;
        public final short slot;
        public final ItemStack stack;

        public HeldSlot(ItemContainer container, short slot, ItemStack stack) {
            this.container = container;
            this.slot = slot;
            this.stack = stack;
        }
    }

    public static final class RerollOutcome {
        public final ItemStack updatedStack;
        public final AffixType affix;
        public final boolean rerolled;
        public final int rerollCount;

        public RerollOutcome(ItemStack updatedStack, AffixType affix, boolean rerolled, int rerollCount) {
            this.updatedStack = updatedStack;
            this.affix = affix;
            this.rerolled = rerolled;
            this.rerollCount = rerollCount;
        }
    }
}
