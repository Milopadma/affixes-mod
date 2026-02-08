package com.example.affixplugin.systems;

import com.example.affixplugin.AffixService;
import com.example.affixplugin.components.ItemAffixComponent;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageEventSystem;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class AffixDamageSystem extends DamageEventSystem {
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
        Damage damage
    ) {
        Damage.Source source = damage.getSource();
        if (source instanceof Damage.EntitySource entitySource) {
            Player attacker = store.getComponent(entitySource.getRef(), Player.getComponentType());
            if (attacker != null) {
                Inventory inventory = attacker.getInventory();
                if (inventory != null) {
                    ItemStack inHand = inventory.getItemInHand();
                    if (inHand != null && !inHand.isEmpty() && AffixService.isEligible(inHand)) {
                        ItemAffixComponent affixData = AffixService.getAffixData(inHand);
                        if (affixData != null) {
                            float currentAmount = damage.getAmount();
                            damage.setAmount(currentAmount * affixData.getDamageMultiplier());
                            damage.putMetaObject(Damage.STAMINA_DRAIN_MULTIPLIER, affixData.getStaminaDrainMultiplier());
                        }
                    }
                }
            }
        }

        Player victim = chunk.getComponent(index, Player.getComponentType());
        if (victim == null) {
            return;
        }
        Inventory victimInventory = victim.getInventory();
        if (victimInventory == null) {
            return;
        }
        float damageTakenMultiplier = getArmorDamageTakenMultiplier(victimInventory.getArmor());
        if (damageTakenMultiplier != 1.0f) {
            damage.setAmount(damage.getAmount() * damageTakenMultiplier);
        }
    }

    private float getArmorDamageTakenMultiplier(ItemContainer armorContainer) {
        if (armorContainer == null) {
            return 1.0f;
        }
        final float[] combined = new float[] {1.0f};
        armorContainer.forEach((slot, stack) -> {
            if (stack == null || stack.isEmpty()) {
                return;
            }
            ItemAffixComponent affixData = AffixService.getAffixData(stack);
            if (affixData == null) {
                return;
            }
            combined[0] *= affixData.getDamageTakenMultiplier();
        });
        return combined[0];
    }
}
