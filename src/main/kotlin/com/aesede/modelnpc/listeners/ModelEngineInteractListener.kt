package com.aesede.modelnpc.listeners

import com.github.retrooper.packetevents.protocol.player.InteractionHand
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity.InteractAction
import com.ticxo.modelengine.api.events.BaseEntityInteractEvent
import com.typewritermc.engine.paper.entry.AudienceManager
import com.typewritermc.engine.paper.entry.entity.AudienceEntityDisplay
import com.typewritermc.engine.paper.events.AsyncEntityDefinitionInteract
import com.typewritermc.engine.paper.events.AsyncFakeEntityInteract
import com.typewritermc.engine.paper.plugin
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.EquipmentSlot
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Bridges ModelEngine hitbox interactions into Typewriter's entity interaction
 * events, so clicking a Model NPC behaves exactly like clicking a standard
 * Typewriter NPC (dialogues, quest interactions, etc.).
 */
class ModelEngineInteractListener : Listener, KoinComponent {

    private val audienceManager: AudienceManager by inject()

    @EventHandler
    fun onBaseEntityInteract(event: BaseEntityInteractEvent) {
        val player = event.player
        val entityId = event.baseEntity.entityId

        val hand = when (event.slot) {
            EquipmentSlot.OFF_HAND -> InteractionHand.OFF_HAND
            else -> InteractionHand.MAIN_HAND
        }
        val action = when (event.action) {
            BaseEntityInteractEvent.Action.ATTACK -> InteractAction.ATTACK
            BaseEntityInteractEvent.Action.INTERACT_ON -> InteractAction.INTERACT_AT
            else -> InteractAction.INTERACT
        }

        Bukkit.getScheduler().runTaskAsynchronously(plugin, Runnable {
            AsyncFakeEntityInteract(player, entityId, hand, action).callEvent()
        })

        val display = audienceManager.findDisplays(AudienceEntityDisplay::class)
            .firstOrNull { it.playerSeesEntity(player.uniqueId, entityId) } ?: return
        val definition = display.definition ?: return
        val instance = display.instanceEntryRef.get() ?: return

        Bukkit.getScheduler().runTaskAsynchronously(plugin, Runnable {
            AsyncEntityDefinitionInteract(
                player, entityId, definition, instance, hand, action, player.isSneaking,
            ).callEvent()
        })
    }
}
