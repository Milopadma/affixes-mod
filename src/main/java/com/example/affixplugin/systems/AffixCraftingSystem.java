package com.example.affixplugin.systems;

import com.example.affixplugin.AffixService;
import com.example.affixplugin.components.ItemAffixComponent;
import com.example.affixplugin.enums.AffixType;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.asset.type.item.config.CraftingRecipe;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.CraftRecipeEvent;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.MaterialQuantity;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.HashMap;
import java.util.Map;

public class AffixCraftingSystem extends EntityEventSystem<EntityStore, CraftRecipeEvent.Post> {
    @SuppressWarnings("unused")
    private final ComponentType<EntityStore, ItemAffixComponent> affixComponentType;

    public AffixCraftingSystem(ComponentType<EntityStore, ItemAffixComponent> affixComponentType) {
        super(CraftRecipeEvent.Post.class);
        this.affixComponentType = affixComponentType;
    }

    @Override
    public void handle(
        int index,
        ArchetypeChunk<EntityStore> chunk,
        Store<EntityStore> store,
        CommandBuffer<EntityStore> commandBuffer,
        CraftRecipeEvent.Post event
    ) {
        Player player = chunk.getComponent(index, Player.getComponentType());
        if (player == null) {
            return;
        }

        Inventory inventory = player.getInventory();
        if (inventory == null) {
            return;
        }

        Map<String, Integer> remainingByItemId = buildCraftedCounts(event.getCraftedRecipe(), event.getQuantity());
        if (remainingByItemId.isEmpty()) {
            return;
        }

        applyAffixesToContainer(player, inventory.getTools(), remainingByItemId);
        applyAffixesToContainer(player, inventory.getHotbar(), remainingByItemId);
        applyAffixesToContainer(player, inventory.getUtility(), remainingByItemId);
        applyAffixesToContainer(player, inventory.getStorage(), remainingByItemId);
        applyAffixesToContainer(player, inventory.getBackpack(), remainingByItemId);
    }

    @Override
    public Query<EntityStore> getQuery() {
        return Query.any();
    }

    private Map<String, Integer> buildCraftedCounts(CraftingRecipe recipe, int craftQuantity) {
        Map<String, Integer> counts = new HashMap<>();
        for (MaterialQuantity output : recipe.getOutputs()) {
            String itemId = output.getItemId();
            if (itemId == null || itemId.isBlank()) {
                continue;
            }
            counts.merge(itemId, output.getQuantity() * craftQuantity, Integer::sum);
        }
        return counts;
    }

    private void applyAffixesToContainer(Player player, ItemContainer container, Map<String, Integer> remainingByItemId) {
        if (container == null) {
            return;
        }

        container.forEach((slot, stack) -> {
            if (stack == null || stack.isEmpty()) {
                return;
            }

            int remaining = remainingByItemId.getOrDefault(stack.getItemId(), 0);
            if (remaining <= 0 || hasAffix(stack) || !isEligibleItem(stack)) {
                return;
            }

            AffixType affix = AffixService.rollForStack(stack);
            ItemStack updated = AffixService.withRolledAffix(stack, affix);

            container.setItemStackForSlot(slot, updated);
            player.sendMessage(Message.raw(buildAffixMessage(updated, affix)));
            remainingByItemId.put(stack.getItemId(), Math.max(0, remaining - stack.getQuantity()));
        });
    }

    private String buildAffixMessage(ItemStack stack, AffixType affix) {
        String itemName = AffixService.resolveItemName(stack);
        return "[Affix] Crafted " + affix.getDisplayPrefix() + " " + itemName
            + " (" + AffixService.describePrimaryStat(stack, affix) + ")";
    }

    private boolean hasAffix(ItemStack stack) {
        return AffixService.hasAffix(stack);
    }

    private boolean isEligibleItem(ItemStack stack) {
        return AffixService.isEligible(stack);
    }
}
