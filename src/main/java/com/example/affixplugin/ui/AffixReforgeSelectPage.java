package com.example.affixplugin.ui;

import com.example.affixplugin.AffixRerollService;
import com.example.affixplugin.AffixService;
import com.example.affixplugin.enums.AffixType;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.ArrayList;
import java.util.List;

public class AffixReforgeSelectPage extends InteractiveCustomUIPage<AffixReforgeSelectPage.SelectionEventData> {
    private static final int GRID_COLUMNS = 2;

    private final Player player;
    private final Ref<EntityStore> playerRef;

    public AffixReforgeSelectPage(Player player, Ref<EntityStore> playerRef) {
        super(player.getPlayerRef(), CustomPageLifetime.CanDismiss, SelectionEventData.CODEC);
        this.player = player;
        this.playerRef = playerRef;
    }

    @Override
    public void build(
        Ref<EntityStore> ref,
        UICommandBuilder commands,
        UIEventBuilder events,
        Store<EntityStore> store
    ) {
        commands.append("Pages/AffixReforgeSelectPage.ui");
        commands.clear("#ItemRows");

        Inventory inventory = player.getInventory();
        if (inventory == null) {
            commands.set("#Hint.Text", "Unable to read inventory.");
            return;
        }

        List<SelectableItem> options = collectSelectableItems(inventory);
        if (options.isEmpty()) {
            commands.set("#Hint.Text", "No eligible weapon, tool, or armor found.");
            return;
        }

        commands.set("#Hint.Text", "Select an item to reroll.");
        for (int i = 0; i < options.size(); i++) {
            SelectableItem option = options.get(i);
            int row = i / GRID_COLUMNS;
            int column = i % GRID_COLUMNS;

            String rowSelector = "#ItemRows[" + row + "]";
            if (column == 0) {
                commands.append("#ItemRows", "Pages/AffixReforgeGridRow.ui");
            }

            commands.append(rowSelector + " #Columns", "Pages/AffixReforgeGridCell.ui");
            String cellSelector = rowSelector + " #Columns[" + column + "]";
            commands.set(cellSelector + " #Icon.ItemId", option.stack.getItemId());
            String translationKey = AffixService.resolveItemTranslationKey(option.stack);
            if (translationKey != null && !translationKey.isBlank()) {
                commands.set(cellSelector + " #Name.TextSpans", Message.translation(translationKey));
            }
            else {
                commands.set(cellSelector + " #Name.TextSpans", Message.raw(AffixService.resolveItemName(option.stack)));
            }
            commands.set(cellSelector + " #Cost.TextSpans", Message.raw(buildCostText(option.stack)));
            AffixService.AffixUiSummary summary = AffixService.describeAffixForUi(option.stack);
            commands.set(cellSelector + " #Buff.TextSpans", Message.raw(summary.buffLine));
            commands.set(cellSelector + " #Debuff.TextSpans", Message.raw(summary.debuffLine));
            commands.set(cellSelector + " #Description.TextSpans", Message.raw(summary.detailsLine));

            EventData eventData = new EventData()
                .append(SelectionEventData.KEY_CONTAINER, option.containerKey)
                .append(SelectionEventData.KEY_SLOT, Short.toString(option.slot));
            events.addEventBinding(
                CustomUIEventBindingType.Activating,
                cellSelector,
                eventData,
                false
            );
        }
    }

    @Override
    public void handleDataEvent(
        Ref<EntityStore> ref,
        Store<EntityStore> store,
        SelectionEventData eventData
    ) {
        Inventory inventory = player.getInventory();
        if (inventory == null) {
            player.sendMessage(Message.raw("[Affix] Unable to read your inventory."));
            close();
            return;
        }

        ItemContainer container = resolveContainer(inventory, eventData.getContainerKey());
        short slot = parseSlot(eventData.getSlotText());
        if (container == null || slot < 0 || slot >= container.getCapacity()) {
            player.sendMessage(Message.raw("[Affix] That selection is no longer valid."));
            close();
            return;
        }

        ItemStack stack = container.getItemStack(slot);
        if (stack == null || stack.isEmpty()) {
            player.sendMessage(Message.raw("[Affix] That slot is empty."));
            close();
            return;
        }
        if (AffixService.isReforgeOrbItemId(stack.getItemId()) || !AffixService.isEligible(stack)) {
            player.sendMessage(Message.raw("[Affix] That item cannot be rerolled."));
            close();
            return;
        }

        boolean requiresCost = AffixService.requiresOrbCost(stack);
        if (requiresCost) {
            boolean consumed = AffixRerollService.consumeItem(
                inventory,
                AffixService.REFORGE_ORB_ITEM_ID,
                AffixService.REFORGE_ORB_COST_AFTER_FIRST
            );
            if (!consumed) {
                player.sendMessage(Message.raw("[Affix] You need 1 Reforge Orb for additional rerolls."));
                close();
                return;
            }
        }

        AffixRerollService.RerollOutcome outcome = AffixRerollService.reroll(container, slot, stack);
        sendResult(outcome, requiresCost);
        close();
    }

    private List<SelectableItem> collectSelectableItems(Inventory inventory) {
        List<SelectableItem> options = new ArrayList<>();
        appendSelectableItems(options, "tools", inventory.getTools());
        appendSelectableItems(options, "hotbar", inventory.getHotbar());
        appendSelectableItems(options, "utility", inventory.getUtility());
        appendSelectableItems(options, "armor", inventory.getArmor());
        appendSelectableItems(options, "storage", inventory.getStorage());
        appendSelectableItems(options, "backpack", inventory.getBackpack());
        return options;
    }

    private void appendSelectableItems(List<SelectableItem> options, String key, ItemContainer container) {
        if (container == null) {
            return;
        }
        for (short slot = 0; slot < container.getCapacity(); slot++) {
            ItemStack stack = container.getItemStack(slot);
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            if (AffixService.isReforgeOrbItemId(stack.getItemId()) || !AffixService.isEligible(stack)) {
                continue;
            }
            options.add(new SelectableItem(key, slot, stack));
        }
    }

    private ItemContainer resolveContainer(Inventory inventory, String containerKey) {
        if (containerKey == null) {
            return null;
        }
        return switch (containerKey) {
            case "tools" -> inventory.getTools();
            case "hotbar" -> inventory.getHotbar();
            case "utility" -> inventory.getUtility();
            case "armor" -> inventory.getArmor();
            case "storage" -> inventory.getStorage();
            case "backpack" -> inventory.getBackpack();
            default -> null;
        };
    }

    private short parseSlot(String slotText) {
        if (slotText == null) {
            return -1;
        }
        try {
            return Short.parseShort(slotText);
        }
        catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private String buildCostText(ItemStack stack) {
        String cost = AffixService.requiresOrbCost(stack) ? "Cost: 1 Orb" : "Cost: Free";
        return cost;
    }

    private void sendResult(AffixRerollService.RerollOutcome outcome, boolean consumedOrb) {
        String action = outcome.rerolled ? "Rerolled" : "Applied";
        String itemName = AffixService.resolveItemName(outcome.updatedStack);
        AffixType affix = outcome.affix;
        String costText = consumedOrb ? "Cost: 1 Orb" : "Cost: Free";

        player.sendMessage(Message.raw(
            "[Affix] " + action + " " + affix.getDisplayPrefix() + " on " + itemName
                + " (" + AffixService.describePrimaryStat(outcome.updatedStack, affix) + ")"
                + " [" + costText + "]"
        ));
    }

    public static void open(Player player, Ref<EntityStore> playerRef) {
        @SuppressWarnings("unchecked")
        Store<EntityStore> store = (Store<EntityStore>) playerRef.getStore();
        player.getPageManager().openCustomPage(playerRef, store, new AffixReforgeSelectPage(player, playerRef));
    }

    private static final class SelectableItem {
        private final String containerKey;
        private final short slot;
        private final ItemStack stack;

        private SelectableItem(String containerKey, short slot, ItemStack stack) {
            this.containerKey = containerKey;
            this.slot = slot;
            this.stack = stack;
        }
    }

    public static final class SelectionEventData {
        static final String KEY_CONTAINER = "Container";
        static final String KEY_SLOT = "Slot";

        public static final BuilderCodec<SelectionEventData> CODEC = BuilderCodec
            .builder(SelectionEventData.class, SelectionEventData::new)
            .append(new KeyedCodec<>(KEY_CONTAINER, Codec.STRING),
                (data, value) -> data.containerKey = value,
                data -> data.containerKey)
            .add()
            .append(new KeyedCodec<>(KEY_SLOT, Codec.STRING),
                (data, value) -> data.slotText = value,
                data -> data.slotText)
            .add()
            .build();

        private String containerKey;
        private String slotText;

        public String getContainerKey() {
            return containerKey;
        }

        public String getSlotText() {
            return slotText;
        }
    }
}
