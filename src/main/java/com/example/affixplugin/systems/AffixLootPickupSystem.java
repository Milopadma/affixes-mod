package com.example.affixplugin.systems;

import com.example.affixplugin.AffixService;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.event.events.ecs.InteractivelyPickupItemEvent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class AffixLootPickupSystem extends EntityEventSystem<EntityStore, InteractivelyPickupItemEvent> {
    public AffixLootPickupSystem() {
        super(InteractivelyPickupItemEvent.class);
    }

    @Override
    public void handle(
        int index,
        ArchetypeChunk<EntityStore> chunk,
        Store<EntityStore> store,
        CommandBuffer<EntityStore> commandBuffer,
        InteractivelyPickupItemEvent event
    ) {
        ItemStack original = event.getItemStack();
        ItemStack updated = AffixService.affixIfEligible(original);
        if (updated != original) {
            event.setItemStack(updated);
        }
    }

    @Override
    public Query<EntityStore> getQuery() {
        return Query.any();
    }
}
