package com.pluginforge.copychat;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.server.BroadcastMessageEvent;

public class ChatListener implements Listener {

    /**
     * Intercepts player chat messages.
     * We use HIGHEST priority to ensure we wrap the final formatted message.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerChat(AsyncChatEvent event) {
        // We modify the renderer to wrap the result in our copy-logic
        event.renderer((source, sourceDisplayName, message, viewer) -> {
            // Default formatting: <Player> Message
            Component defaultFormat = Component.text()
                    .append(sourceDisplayName)
                    .append(Component.text(": "))
                    .append(message)
                    .build();

            return applyCopyLogic(defaultFormat);
        });
    }

    /**
     * Intercepts system broadcasts and plugin messages sent via Bukkit.broadcast().
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBroadcast(BroadcastMessageEvent event) {
        event.setMessage(applyCopyLogic(event.message()));
    }

    /**
     * Wraps a component with a ClickEvent.COPY_TO_CLIPBOARD and a HoverEvent.
     * 
     * @param component The original message component
     * @return The modified component
     */
    private Component applyCopyLogic(Component component) {
        if (component == null) return null;

        // Extract plain text for the clipboard
        String plainText = PlainTextComponentSerializer.plainText().serialize(component);

        return component
                .clickEvent(ClickEvent.copyToClipboard(plainText))
                .hoverEvent(HoverEvent.showText(Component.text("§eClick to copy to clipboard")));
    }
}
