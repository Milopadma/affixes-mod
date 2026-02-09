package com.example.affixplugin.commands;

import com.example.affixplugin.AffixRerollService;
import com.example.affixplugin.AffixService;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;

import javax.annotation.Nonnull;

public class RollAffixCommand extends CommandBase {
    public RollAffixCommand() {
        super("rollaffix", "Reroll or apply an affix to the held tool, weapon, or armor.");
        this.setPermissionGroup(GameMode.Creative);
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

        AffixRerollService.HeldSlot heldSlot = AffixRerollService.resolveHeldSlot(inventory);
        if (heldSlot == null) {
            ctx.sendMessage(Message.raw("Hold a tool, weapon, or armor item first."));
            return;
        }

        ItemStack heldItem = heldSlot.stack;
        if (heldItem == null || heldItem.isEmpty()) {
            ctx.sendMessage(Message.raw("Your held slot is empty."));
            return;
        }

        if (!AffixService.isEligible(heldItem)) {
            ctx.sendMessage(Message.raw("That item cannot receive affixes. Hold a tool, weapon, or armor."));
            return;
        }

        AffixRerollService.RerollOutcome outcome = AffixRerollService.reroll(heldSlot.container, heldSlot.slot, heldItem);

        String action = outcome.rerolled ? "Rerolled" : "Applied";
        String itemName = AffixService.resolveItemName(outcome.updatedStack);
        String descriptionKey = resolveDescriptionKey(outcome.updatedStack);
        ctx.sendMessage(Message.raw(
            "[Affix] " + action + " " + outcome.affix.getDisplayPrefix() + " on " + itemName
                + " (" + AffixService.describePrimaryStat(outcome.updatedStack, outcome.affix) + ")"
                + " [id=" + outcome.updatedStack.getItemId() + "]"
                + " [rerolls=" + outcome.rerollCount + "]"
                + " [descKey=" + descriptionKey + "]"
        ));
    }

    private String resolveDescriptionKey(ItemStack stack) {
        if (stack.getItem() == null || stack.getItem().getTranslationProperties() == null) {
            return "null";
        }
        return stack.getItem().getTranslationProperties().getDescription();
    }
}
