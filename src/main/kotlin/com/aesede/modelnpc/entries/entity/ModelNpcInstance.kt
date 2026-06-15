package com.aesede.modelnpc.entries.entity

import com.typewritermc.core.books.pages.Colors
import com.typewritermc.core.entries.Ref
import com.typewritermc.core.entries.emptyRef
import com.typewritermc.core.extension.annotations.Entry
import com.typewritermc.core.extension.annotations.Help
import com.typewritermc.core.extension.annotations.OnlyTags
import com.typewritermc.core.extension.annotations.Tags
import com.typewritermc.core.utils.point.Position
import com.typewritermc.engine.paper.entry.entity.SimpleEntityInstance
import com.typewritermc.engine.paper.entry.entries.EntityData
import com.typewritermc.engine.paper.entry.entries.SharedEntityActivityEntry

@Entry(
    "model_npc_instance",
    "An instance of a Model NPC definition",
    Colors.YELLOW,
    "material-symbols:location-on",
)
@Tags("model_npc_instance")
/**
 * The `Model NPC Instance` places a [ModelNpcDefinition] in the world.
 * It behaves exactly like the standard Typewriter entity instances: it can hold
 * entity data overrides and run shared activities (paths, look-at-player, etc.).
 */
class ModelNpcInstance(
    override val id: String = "",
    override val name: String = "",
    @Help("The Model NPC definition this instance spawns.")
    override val definition: Ref<ModelNpcDefinition> = emptyRef(),
    @Help("Where the NPC spawns.")
    override val spawnLocation: Position = Position.ORIGIN,
    @OnlyTags("generic_entity_data", "living_entity_data", "lines", "player_data")
    @Help("Entity data overriding the definition's data for this instance.")
    override val data: List<Ref<EntityData<*>>> = emptyList(),
    @Help("What the NPC does (walk a path, look at players...).")
    override val activity: Ref<out SharedEntityActivityEntry> = emptyRef(),
) : SimpleEntityInstance
