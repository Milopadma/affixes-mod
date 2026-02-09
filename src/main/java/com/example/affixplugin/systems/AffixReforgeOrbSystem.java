package com.example.affixplugin.systems;

import com.example.affixplugin.AffixRerollService;
import com.example.affixplugin.AffixService;
import com.example.affixplugin.ui.AffixReforgeSelectPage;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.MouseButtonState;
import com.hypixel.hytale.protocol.MouseButtonType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerInteractEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerMouseButtonEvent;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;

public class AffixReforgeOrbSystem {
    public void handle(PlayerInteractEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (!isOrbUseAction(event.getActionType())) {
            return;
        }
        if (!isHoldingReforgeOrb(event.getPlayer(), getItemIdFromInteract(event))) {
            return;
        }

        event.setCancelled(true);
        event.getPlayer().sendMessage(Message.raw("[Affix] Reforge orb used. Opening selector..."));

        openSelectionPage(event.getPlayer(), event.getPlayerRef(), true);
    }

    public void handleMouseButton(PlayerMouseButtonEvent event) {
        if (event.getMouseButton() == null) {
            return;
        }
        if (event.getMouseButton().mouseButtonType != MouseButtonType.Right) {
            return;
        }
        if (event.getMouseButton().state != MouseButtonState.Pressed
            && event.getMouseButton().state != MouseButtonState.Released) {
            return;
        }
        if (!isHoldingReforgeOrb(event.getPlayer(), getItemIdFromMouseEvent(event))) {
            return;
        }

        event.setCancelled(true);
        event.getPlayer().sendMessage(Message.raw("[Affix] Opening reforge selector..."));
        openSelectionPage(event.getPlayer(), event.getPlayerRef(), true);
    }

    private void openSelectionPage(
        Player player,
        com.hypixel.hytale.component.Ref<com.hypixel.hytale.server.core.universe.world.storage.EntityStore> playerRef,
        boolean sendMessages
    ) {
        Inventory inventory = player.getInventory();
        if (inventory == null) {
            if (sendMessages) {
                player.sendMessage(Message.raw("[Affix] Unable to read your inventory."));
            }
            return;
        }

        if (!hasAnyEligibleTarget(inventory)) {
            if (sendMessages) {
                player.sendMessage(Message.raw("[Affix] You have no eligible weapon, tool, or armor to reroll."));
            }
            return;
        }

        AffixReforgeSelectPage.open(player, playerRef);
    }

    private boolean hasAnyEligibleTarget(Inventory inventory) {
        return AffixRerollService.resolveRerollTargetSlot(inventory, AffixService.REFORGE_ORB_ITEM_ID) != null
            || containsEligible(inventory.getUtility())
            || containsEligible(inventory.getArmor())
            || containsEligible(inventory.getStorage())
            || containsEligible(inventory.getBackpack());
    }

    private boolean containsEligible(com.hypixel.hytale.server.core.inventory.container.ItemContainer container) {
        if (container == null) {
            return false;
        }
        for (short slot = 0; slot < container.getCapacity(); slot++) {
            if (isEligible(container.getItemStack(slot))) {
                return true;
            }
        }
        return false;
    }

    private boolean isEligible(com.hypixel.hytale.server.core.inventory.ItemStack stack) {
        return stack != null
            && !stack.isEmpty()
            && !AffixService.isReforgeOrbItemId(stack.getItemId())
            && AffixService.isEligible(stack);
    }

    private boolean isOrbUseAction(InteractionType actionType) {
        return actionType == InteractionType.Use
            || actionType == InteractionType.Secondary
            || actionType == InteractionType.Ability1
            || actionType == InteractionType.Ability2
            || actionType == InteractionType.Ability3;
    }

    private String getItemIdFromInteract(PlayerInteractEvent event) {
        if (event.getItemInHand() == null || event.getItemInHand().isEmpty()) {
            return null;
        }
        return event.getItemInHand().getItemId();
    }

    private String getItemIdFromMouseEvent(PlayerMouseButtonEvent event) {
        if (event.getItemInHand() == null) {
            return null;
        }
        return event.getItemInHand().getId();
    }

    private boolean isHoldingReforgeOrb(Player player, String eventItemId) {
        if (AffixService.isReforgeOrbItemId(eventItemId)) {
            return true;
        }
        Inventory inventory = player.getInventory();
        if (inventory == null) {
            return false;
        }
        AffixRerollService.HeldSlot held = AffixRerollService.resolveHeldSlot(inventory);
        if (held == null) {
            return false;
        }
        ItemStack heldStack = held.stack;
        return heldStack != null
            && !heldStack.isEmpty()
            && AffixService.isReforgeOrbItemId(heldStack.getItemId());
    }
}
