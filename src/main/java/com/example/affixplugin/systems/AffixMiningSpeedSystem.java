package com.example.affixplugin.systems;

import com.example.affixplugin.AffixService;
import com.example.affixplugin.components.ItemAffixComponent;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.event.events.ecs.DamageBlockEvent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class AffixMiningSpeedSystem extends EntityEventSystem<EntityStore, DamageBlockEvent> {
    public AffixMiningSpeedSystem() {
        super(DamageBlockEvent.class);
    }

    @Override
    public Query<EntityStore> getQuery() {
        return Query.any();
    }

    @Override
    public void handle(
        int index,
        ArchetypeChunk<EntityStore> chunk,
        Store<EntityStore> store,
        CommandBuffer<EntityStore> commandBuffer,
        DamageBlockEvent event
    ) {
        ItemStack inHand = event.getItemInHand();
        if (inHand == null || inHand.isEmpty() || !AffixService.isEligible(inHand)) {
            return;
        }

        ItemAffixComponent affixData = AffixService.getAffixData(inHand);
        if (affixData == null) {
            return;
        }

        event.setDamage(event.getDamage() * affixData.getMiningSpeedMultiplier());
    }
}
