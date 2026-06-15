package com.aesede.modelnpc.commands

import com.aesede.modelnpc.content.ModelIdContentMode
import com.aesede.modelnpc.preview.ModelPreview
import com.aesede.modelnpc.util.Models
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import com.typewritermc.core.extension.annotations.TypewriterCommand
import io.papermc.paper.command.brigadier.argument.CustomArgumentType
import com.typewritermc.engine.paper.command.dsl.DslCommandTree
import com.typewritermc.engine.paper.command.dsl.int
import com.typewritermc.engine.paper.command.dsl.requiresPlayer
import com.typewritermc.engine.paper.command.dsl.sender
import com.typewritermc.engine.paper.command.dsl.withPermission
import com.typewritermc.engine.paper.utils.msg
import io.papermc.paper.command.brigadier.CommandSourceStack
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.util.concurrent.CompletableFuture

/**
 * Lists model ids to [target], optionally narrowed to those containing [filter] (case‑insensitive).
 * Each id is click‑to‑copy. This is the scalable way to find an id on servers with hundreds of models.
 */
private fun listModels(target: CommandSender, filter: String?) {
    val all = Models.allIds().sorted()
    if (all.isEmpty()) {
        target.msg("<red>No ModelEngine models are registered on this server.")
        return
    }
    val ids = if (filter.isNullOrBlank()) all else all.filter { it.contains(filter, ignoreCase = true) }
    if (ids.isEmpty()) {
        target.msg("<red>No models match '<yellow>$filter</yellow>'. <gray>Try <white>/tw modelnpc models</white> for the full list.")
        return
    }
    val header = if (filter.isNullOrBlank()) {
        "<gold><b>ModelEngine models</b> <gray>(${ids.size})"
    } else {
        "<gold><b>Models matching</b> '<yellow>$filter</yellow>' <gray>(${ids.size}/${all.size})"
    }
    target.msg("$header <gray>— click to copy:")
    ids.forEach { id ->
        target.msg("<gray>• <click:copy_to_clipboard:'$id'><hover:show_text:'<gray>Click to copy <yellow>$id'><yellow>$id</yellow></hover></click>")
    }
}

/**
 * Registers the `/typewriter modelnpc ...` (alias `/tw modelnpc ...`) helper commands.
 *
 * Typewriter discovers this via `@TypewriterCommand` and grafts it onto its own command tree,
 * so the commands live next to the rest of the Typewriter tooling builders already use.
 *
 * - `models` — lists every registered model id, each click-to-copy.
 * - `preview <model>` — spawns the model in front of you for a few seconds (tab-completes ids).
 * - `animations <model>` — lists the model's animations, click-to-copy (tab-completes ids).
 */
@TypewriterCommand
fun DslCommandTree<CommandSourceStack, *>.modelNpcCommands() {
    literal("modelnpc") {
        withPermission("typewriter.modelnpc")

        literal("models") {
            executes { listModels(sender, null) }
            argument("filter", ModelArgumentType, String::class) { filterRef ->
                executes { listModels(sender, filterRef()) }
            }
        }

        literal("preview") {
            requiresPlayer()
            argument("model", ModelArgumentType, String::class) { modelRef ->
                executes {
                    val player = sender as? Player ?: return@executes
                    ModelPreview.show(player, modelRef())
                }
            }
        }

        literal("animations") {
            argument("model", ModelArgumentType, String::class) { modelRef ->
                executes {
                    val target = sender
                    val id = modelRef()
                    if (!Models.exists(id)) {
                        target.msg("<red>Model '<yellow>$id</yellow>' is not registered.")
                        return@executes
                    }
                    val animations = Models.animations(id)
                    if (animations.isEmpty()) {
                        target.msg("<gold>$id <gray>has no animations defined.")
                        return@executes
                    }
                    target.msg("<gold>Animations of <yellow>$id</yellow> <gray>(${animations.size}):")
                    animations.forEach { animation ->
                        target.msg("<gray>• <click:copy_to_clipboard:'$animation'><hover:show_text:'<gray>Click to copy'><aqua>$animation</aqua></hover></click>")
                    }
                }
            }
        }

        // Internal — driven by the clickable buttons of the picker's chat list. They act on the
        // model picker the player currently has open (if any).
        literal("apply") {
            requiresPlayer()
            argument("model", ModelArgumentType, String::class) { modelRef ->
                executes {
                    val player = sender as? Player ?: return@executes
                    val picker = ModelIdContentMode.active[player.uniqueId]
                    if (picker == null) player.msg("<red>The model picker is not open.") else picker.applyModel(modelRef())
                }
            }
        }

        literal("chatlist") {
            requiresPlayer()
            int("page", 0, 100000) { pageRef ->
                executes {
                    val player = sender as? Player ?: return@executes
                    ModelIdContentMode.active[player.uniqueId]?.sendChatList(pageRef())
                }
            }
        }
    }
}

/**
 * A single-word argument that tab-completes against the registered ModelEngine model ids.
 *
 * Paper 1.21+ rejects raw brigadier argument types, so this is wrapped as a Paper
 * [CustomArgumentType] over the native `word()` type (which the server recognises).
 */
object ModelArgumentType : CustomArgumentType.Converted<String, String> {

    override fun convert(nativeType: String): String = nativeType

    override fun getNativeType(): ArgumentType<String> = StringArgumentType.word()

    override fun <S> listSuggestions(
        context: CommandContext<S>,
        builder: SuggestionsBuilder,
    ): CompletableFuture<Suggestions> {
        val remaining = builder.remaining.lowercase()
        Models.allIds().sorted()
            .filter { it.lowercase().startsWith(remaining) }
            .forEach { builder.suggest(it) }
        return builder.buildFuture()
    }
}
