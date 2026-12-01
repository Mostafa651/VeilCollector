// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.paper.command;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Formats prefixed chat messages from {@code config.yml}.
 */
public final class MessageFormatter {
    private final JavaPlugin plugin;

    public MessageFormatter(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void send(CommandSender recipient, String text) {
        recipient.sendMessage(format(text));
    }

    @SuppressWarnings("deprecation")
    public String format(String text) {
        String prefix = plugin.getConfig().getString("messages.prefix", "&8[&bVeilCollector&8] &r");
        return ChatColor.translateAlternateColorCodes('&', prefix + text);
    }
}
