package com.aesede.modelnpc.entries.action

import com.aesede.modelnpc.entries.entity.ModelNpcInstance
import com.ticxo.modelengine.api.ModelEngineAPI
import com.typewritermc.core.books.pages.Colors
import com.typewritermc.core.entries.Ref
import com.typewritermc.core.entries.emptyRef
import com.typewritermc.core.extension.annotations.Default
import com.typewritermc.core.extension.annotations.Entry
import com.typewritermc.core.extension.annotations.Help
import com.typewritermc.engine.paper.entry.AudienceManager
import com.typewritermc.engine.paper.entry.Criteria
import com.typewritermc.engine.paper.entry.Modifier
import com.typewritermc.engine.paper.entry.TriggerableEntry
import com.typewritermc.engine.paper.entry.entity.AudienceEntityDisplay
import com.typewritermc.engine.paper.entry.entries.ActionEntry
import com.typewritermc.engine.paper.entry.entries.ActionTrigger
import com.typewritermc.engine.paper.entry.entries.ConstVar
import com.typewritermc.engine.paper.entry.entries.Var
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.Duration

@Entry(
    "play_model_npc_animation",
    "Play an animation on a Model NPC",
    Colors.GREEN,
    "material-symbols:play-circle",
)
/**
 * Plays a ModelEngine animation on a Model NPC instance, only for the
 * triggering player's view of the NPC.
 *
 * ## How could this be used?
 * Make an NPC wave when greeting the player, swing a hammer while a quest is
 * turned in, or play a roar before a boss fight starts.
 */
class PlayModelNpcAnimationEntry(
    override val id: String = "",
    override val name: String = "",
    override val criteria: List<Criteria> = emptyList(),
    override val modifiers: List<Modifier> = emptyList(),
    override val triggers: List<Ref<TriggerableEntry>> = emptyList(),
    @Help("The Model NPC instance to play the animation on.")
    val npc: Ref<ModelNpcInstance> = emptyRef(),
    @Help("The name of the animation defined in the model.")
    val animation: Var<String> = ConstVar(""),
    val settings: AnimationSettings = AnimationSettings(),
) : ActionEntry, KoinComponent {

    private val audienceManager: AudienceManager by inject()

    override fun ActionTrigger.execute() {
        val display = audienceManager.get(npc) as? AudienceEntityDisplay ?: return
        val modeled = ModelEngineAPI.getModeledEntity(display.entityId(player.uniqueId)) ?: return
        val animationName = animation.get(player)
        modeled.models.values.forEach { model ->
            model.animationHandler.playAnimation(
                animationName,
                settings.lerpIn.toMillis() / 1000.0,
                settings.lerpOut.toMillis() / 1000.0,
                settings.speed,
                settings.force,
            )
        }
    }
}

@Entry(
    "stop_model_npc_animation",
    "Stop an animation on a Model NPC",
    Colors.RED,
    "material-symbols:stop-circle",
)
/**
 * Stops a ModelEngine animation on a Model NPC instance for the triggering
 * player. Leave the animation empty to stop every running animation.
 */
class StopModelNpcAnimationEntry(
    override val id: String = "",
    override val name: String = "",
    override val criteria: List<Criteria> = emptyList(),
    override val modifiers: List<Modifier> = emptyList(),
    override val triggers: List<Ref<TriggerableEntry>> = emptyList(),
    @Help("The Model NPC instance to stop the animation on.")
    val npc: Ref<ModelNpcInstance> = emptyRef(),
    @Help("The animation to stop. Leave empty to stop all animations.")
    val animation: Var<String> = ConstVar(""),
    @Help("Stop immediately, without the lerp-out transition.")
    val force: Var<Boolean> = ConstVar(false),
) : ActionEntry, KoinComponent {

    private val audienceManager: AudienceManager by inject()

    override fun ActionTrigger.execute() {
        val display = audienceManager.get(npc) as? AudienceEntityDisplay ?: return
        val modeled = ModelEngineAPI.getModeledEntity(display.entityId(player.uniqueId)) ?: return
        val animationName = animation.get(player)
        val forceStop = force.get(player)
        modeled.models.values.forEach { model ->
            val handler = model.animationHandler
            when {
                animationName.isBlank() -> handler.forceStopAllAnimations()
                forceStop -> handler.forceStopAnimation(animationName)
                else -> handler.stopAnimation(animationName)
            }
        }
    }
}

data class AnimationSettings(
    @Help("Fade-in time of the animation.")
    @Default("250")
    val lerpIn: Duration = Duration.ofMillis(250),
    @Help("Fade-out time of the animation.")
    @Default("250")
    val lerpOut: Duration = Duration.ofMillis(250),
    @Help("Playback speed multiplier.")
    @Default("1.0")
    val speed: Double = 1.0,
    @Help("Force the animation to play even if another one is playing.")
    val force: Boolean = false,
)
