package com.example.affixplugin.commands;

import com.example.affixplugin.AffixService;
import com.example.affixplugin.enums.AffixType;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;

import javax.annotation.Nonnull;

public class RollAffixCommand extends CommandBase {
    public RollAffixCommand() {
        super("rollaffix", "Reroll or apply an affix to the held tool, weapon, or armor.");
        this.setPermissionGroup(GameMode.Adventure);
    }

    @Override
    protected void executeSync(@Nonnull CommandContext ctx) {
        if (!ctx.isPlayer()) {
            ctx.sendMessage(Message.raw("This command can only be used by a player."));
            return;
        }

        Player player = ctx.senderAs(Player.class);
        Inventory inventory = player.getInventory();
        if (inventory == null) {
            ctx.sendMessage(Message.raw("Unable to read your inventory."));
            return;
        }

        HeldSlot heldSlot = resolveHeldSlot(inventory);
        if (heldSlot == null) {
            ctx.sendMessage(Message.raw("Hold a tool, weapon, or armor item first."));
            return;
        }

        ItemStack heldItem = heldSlot.container.getItemStack(heldSlot.slot);
        if (heldItem == null || heldItem.isEmpty()) {
            ctx.sendMessage(Message.raw("Your held slot is empty."));
            return;
        }

        if (!AffixService.isEligible(heldItem)) {
            ctx.sendMessage(Message.raw("That item cannot receive affixes. Hold a tool, weapon, or armor."));
            return;
        }

        boolean rerolled = AffixService.hasAffix(heldItem);
        AffixType affix = AffixService.rollForStack(heldItem);
        ItemStack updated = AffixService.withRolledAffix(heldItem, affix);
        heldSlot.container.setItemStackForSlot(heldSlot.slot, updated);

        String action = rerolled ? "Rerolled" : "Applied";
        String itemName = AffixService.resolveItemName(updated);
        String descriptionKey = resolveDescriptionKey(updated);
        ctx.sendMessage(Message.raw(
            "[Affix] " + action + " " + affix.getDisplayPrefix() + " on " + itemName
                + " (" + AffixService.describePrimaryStat(updated, affix) + ")"
                + " [id=" + updated.getItemId() + "]"
                + " [descKey=" + descriptionKey + "]"
        ));
    }

    private String resolveDescriptionKey(ItemStack stack) {
        if (stack.getItem() == null || stack.getItem().getTranslationProperties() == null) {
            return "null";
        }
        return stack.getItem().getTranslationProperties().getDescription();
    }

    private HeldSlot resolveHeldSlot(Inventory inventory) {
        if (inventory.usingToolsItem()) {
            byte toolsSlot = inventory.getActiveToolsSlot();
            if (toolsSlot >= 0) {
                return new HeldSlot(inventory.getTools(), (short) toolsSlot);
            }
        }

        byte hotbarSlot = inventory.getActiveHotbarSlot();
        if (hotbarSlot >= 0) {
            return new HeldSlot(inventory.getHotbar(), (short) hotbarSlot);
        }

        return null;
    }

    private static final class HeldSlot {
        private final ItemContainer container;
        private final short slot;

        private HeldSlot(ItemContainer container, short slot) {
            this.container = container;
            this.slot = slot;
        }
    }
}
