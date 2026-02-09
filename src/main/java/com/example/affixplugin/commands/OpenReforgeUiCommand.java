package com.example.affixplugin.commands;

import com.example.affixplugin.ui.AffixReforgeSelectPage;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.entity.entities.Player;

import javax.annotation.Nonnull;

public class OpenReforgeUiCommand extends CommandBase {
    public OpenReforgeUiCommand() {
        super("reforgeui", "Debug: open the affix reforge selector page.");
        this.setPermissionGroup(GameMode.Creative);
    }

    @Override
    protected void executeSync(@Nonnull CommandContext ctx) {
        if (!ctx.isPlayer()) {
            ctx.sendMessage(Message.raw("This command can only be used by a player."));
            return;
        }

        Player player = ctx.senderAs(Player.class);
        AffixReforgeSelectPage.open(player, ctx.senderAsPlayerRef());
        ctx.sendMessage(Message.raw("[Affix] Attempted to open reforge selector page."));
    }
}
