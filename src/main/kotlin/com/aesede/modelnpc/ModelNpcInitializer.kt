package com.aesede.modelnpc

import com.aesede.modelnpc.content.ModelSelectorListener
import com.aesede.modelnpc.listeners.ModelEngineInteractListener
import com.aesede.modelnpc.util.Models
import com.ticxo.modelengine.api.events.BaseEntityInteractEvent
import com.typewritermc.core.extension.Initializable
import com.typewritermc.core.extension.annotations.Singleton
import com.typewritermc.engine.paper.plugin
import org.bukkit.Bukkit
import org.bukkit.event.HandlerList

@Singleton
object ModelNpcInitializer : Initializable {

    private var interactListener: ModelEngineInteractListener? = null
    private var selectorListener: ModelSelectorListener? = null

    override suspend fun initialize() {
        if (!Bukkit.getPluginManager().isPluginEnabled("ModelEngine")) {
            plugin.logger.warning("[ModelNPC] ModelEngine is not enabled; Model NPCs will not work.")
            return
        }
        interactListener = ModelEngineInteractListener().also { Bukkit.getPluginManager().registerEvents(it, plugin) }
        selectorListener = ModelSelectorListener().also { Bukkit.getPluginManager().registerEvents(it, plugin) }
        plugin.logger.info("[ModelNPC] Initialized. ${Models.allIds().size} ModelEngine models available.")
    }

    override suspend fun shutdown() {
        interactListener?.let { BaseEntityInteractEvent.getHandlerList().unregister(it) }
        selectorListener?.let { HandlerList.unregisterAll(it) }
        interactListener = null
        selectorListener = null
    }
}
