package com.aesede.modelnpc.preview

import com.aesede.modelnpc.util.Models
import com.ticxo.modelengine.api.ModelEngineAPI
import com.ticxo.modelengine.api.entity.Dummy
import com.typewritermc.engine.paper.plugin
import com.typewritermc.engine.paper.utils.msg
import org.bukkit.Bukkit
import org.bukkit.entity.Player

/**
 * Spawns a throwaway ModelEngine model in front of a player so builders can *see* a model
 * before committing to its id. The preview is private to the requesting player and removes
 * itself automatically.
 */
object ModelPreview {

    private const val DURATION_TICKS = 200L // ~10 seconds

    fun show(player: Player, modelId: String) {
        if (!Models.exists(modelId)) {
            Models.warnUnknownModel(modelId)
            val hint = Models.closest(modelId)
                .takeIf { it.isNotEmpty() }
                ?.let { " <gray>Did you mean: <yellow>${it.joinToString(", ")}</yellow>?" }
                ?: ""
            player.msg("<red>Model '<yellow>$modelId</yellow>' is not registered.$hint")
            return
        }

        val location = player.location.clone()
        val forward = location.direction.setY(0.0)
        if (forward.lengthSquared() > 0) location.add(forward.normalize().multiply(3.0))
        location.y = player.location.y
        location.yaw = player.location.yaw + 180f
        location.pitch = 0f

        val dummy = Dummy<Any?>().apply { setDetectingPlayers(false) }
        dummy.syncLocation(location)

        val modeled = ModelEngineAPI.createModeledEntity(dummy)
        val model = ModelEngineAPI.createActiveModel(modelId)
        modeled.addModel(model, true)
        dummy.setForceViewing(player, true)

        player.msg("<green>Previewing <yellow>$modelId</yellow> <green>for ${DURATION_TICKS / 20}s…")

        Bukkit.getScheduler().runTaskLater(plugin, Runnable {
            model.setRemoved(true)
            dummy.setRemoved(true)
        }, DURATION_TICKS)
    }
}
