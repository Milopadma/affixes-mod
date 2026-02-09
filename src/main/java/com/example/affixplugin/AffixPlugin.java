package com.example.affixplugin;

import com.example.affixplugin.components.ItemAffixComponent;
import com.example.affixplugin.commands.OpenReforgeUiCommand;
import com.example.affixplugin.commands.RollAffixCommand;
import com.example.affixplugin.systems.AffixCraftingSystem;
import com.example.affixplugin.systems.AffixDamageSystem;
import com.example.affixplugin.systems.AffixInventoryLootSystem;
import com.example.affixplugin.systems.AffixLootPickupSystem;
import com.example.affixplugin.systems.AffixMiningSpeedSystem;
import com.example.affixplugin.systems.AffixReforgeOrbSystem;
import com.example.affixplugin.ui.AffixReforgeSelectPage;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.event.events.entity.LivingEntityInventoryChangeEvent;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerInteractEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerMouseButtonEvent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.server.OpenCustomUIInteraction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

public class AffixPlugin extends JavaPlugin {
    private static ComponentType<EntityStore, ItemAffixComponent> affixComponentType;

    public AffixPlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        getLogger().atInfo().log("Setting up affix plugin");

        affixComponentType = getEntityStoreRegistry().registerComponent(
            ItemAffixComponent.class,
            "ItemAffix",
            ItemAffixComponent.CODEC
        );

        getCommandRegistry().registerCommand(new RollAffixCommand());
        getCommandRegistry().registerCommand(new OpenReforgeUiCommand());
        OpenCustomUIInteraction.registerSimple(
            this,
            AffixPlugin.class,
            "AffixReforge",
            playerRef -> {
                Player player = playerRef.getComponent(Player.getComponentType());
                if (player == null) {
                    return null;
                }
                return new AffixReforgeSelectPage(player, playerRef.getReference());
            }
        );
        getEntityStoreRegistry().registerSystem(new AffixDamageSystem());
        getEntityStoreRegistry().registerSystem(new AffixMiningSpeedSystem());
        getEntityStoreRegistry().registerSystem(new AffixCraftingSystem(affixComponentType));
        getEntityStoreRegistry().registerSystem(new AffixLootPickupSystem());
        AffixInventoryLootSystem affixInventoryLootSystem = new AffixInventoryLootSystem();
        getEventRegistry().registerGlobal(LivingEntityInventoryChangeEvent.class, affixInventoryLootSystem::handle);
        getEventRegistry().registerUnhandled(LivingEntityInventoryChangeEvent.class, affixInventoryLootSystem::handle);
        AffixReforgeOrbSystem reforgeOrbSystem = new AffixReforgeOrbSystem();
        getEventRegistry().register(PlayerMouseButtonEvent.class, reforgeOrbSystem::handleMouseButton);
        getEventRegistry().registerGlobal(PlayerInteractEvent.class, reforgeOrbSystem::handle);
        getEventRegistry().registerGlobal(PlayerMouseButtonEvent.class, reforgeOrbSystem::handleMouseButton);
        getEventRegistry().registerUnhandled(PlayerInteractEvent.class, reforgeOrbSystem::handle);
        getEventRegistry().registerUnhandled(PlayerMouseButtonEvent.class, reforgeOrbSystem::handleMouseButton);
        getLogger().atInfo().log("[Affix] Reforge orb listeners registered (local + global + unhandled)");
        getLogger().atInfo().log("Affix plugin initialized");
    }

    public static ComponentType<EntityStore, ItemAffixComponent> getAffixComponentType() {
        return affixComponentType;
    }
}
