package com.aesede.modelnpc.content

import com.typewritermc.engine.paper.plugin
import io.papermc.paper.event.player.AsyncChatEvent
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent

/**
 * Bukkit glue for the model selector GUI:
 *
 * * cancels and routes clicks inside a [ModelSelectorGui],
 * * captures the next chat message of a player who pressed the *Search* button and reopens the
 *   GUI filtered.
 *
 * Registered once for the plugin's lifetime by [com.aesede.modelnpc.ModelNpcInitializer].
 */
class ModelSelectorListener : Listener {

    @EventHandler
    fun onInventoryClick(event: InventoryClickEvent) {
        val holder = event.inventory.holder as? ModelSelectorGui ?: return
        // Always cancel so the builder can't drag the display items out.
        event.isCancelled = true
        if (event.rawSlot < ModelSelectorGui.SIZE && event.clickedInventory === event.view.topInventory) {
            holder.handleClick(event.rawSlot, event.click)
        }
    }

    @EventHandler
    fun onInventoryDrag(event: InventoryDragEvent) {
        if (event.inventory.holder is ModelSelectorGui) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    fun onChat(event: AsyncChatEvent) {
        val gui = ModelIdContentMode.pendingSearch.remove(event.player.uniqueId) ?: return
        event.isCancelled = true
        val text = PlainTextComponentSerializer.plainText().serialize(event.message()).trim()
        // GUI work must run on the main thread; chat events are async.
        Bukkit.getScheduler().runTask(plugin, Runnable {
            if (text.isEmpty() || text.equals("cancel", ignoreCase = true)) gui.open() else gui.applySearch(text)
        })
    }
}
