package com.example.affixplugin.systems;

import com.example.affixplugin.AffixService;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.entity.LivingEntityInventoryChangeEvent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.transaction.ListTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.MoveTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.SlotTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.Transaction;

import java.util.HashSet;
import java.util.Set;

public class AffixInventoryLootSystem {
    public void handle(LivingEntityInventoryChangeEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        ItemContainer container = event.getItemContainer();
        Transaction transaction = event.getTransaction();
        if (container == null || transaction == null || !transaction.succeeded()) {
            return;
        }

        Set<Short> addedSlots = new HashSet<>();
        collectAddedSlots(transaction, addedSlots);

        for (short slot : addedSlots) {
            ItemStack stack = container.getItemStack(slot);
            ItemStack updated = AffixService.affixIfEligible(stack);
            if (updated != stack) {
                container.setItemStackForSlot(slot, updated);
            }
        }
    }

    private void collectAddedSlots(Transaction transaction, Set<Short> slots) {
        if (transaction == null || !transaction.succeeded()) {
            return;
        }

        if (transaction instanceof SlotTransaction slotTransaction) {
            if (slotTransaction.getAction().isAdd()) {
                slots.add(slotTransaction.getSlot());
            }
            return;
        }

        if (transaction instanceof MoveTransaction<?> moveTransaction) {
            collectAddedSlots(moveTransaction.getAddTransaction(), slots);
            return;
        }

        if (transaction instanceof ListTransaction<?> listTransaction) {
            for (Transaction entry : listTransaction.getList()) {
                collectAddedSlots(entry, slots);
            }
        }
    }
}
