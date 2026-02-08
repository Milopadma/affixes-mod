package com.example.affixplugin;

import com.example.affixplugin.components.ItemAffixComponent;
import com.example.affixplugin.commands.RollAffixCommand;
import com.example.affixplugin.systems.AffixCraftingSystem;
import com.example.affixplugin.systems.AffixDamageSystem;
import com.example.affixplugin.systems.AffixMiningSpeedSystem;
import com.hypixel.hytale.component.ComponentType;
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
        getEntityStoreRegistry().registerSystem(new AffixDamageSystem());
        getEntityStoreRegistry().registerSystem(new AffixMiningSpeedSystem());
        getEntityStoreRegistry().registerSystem(new AffixCraftingSystem(affixComponentType));
        getLogger().atInfo().log("Affix plugin initialized");
    }

    public static ComponentType<EntityStore, ItemAffixComponent> getAffixComponentType() {
        return affixComponentType;
    }
}
