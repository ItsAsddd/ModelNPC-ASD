package com.aesede.modelnpc.entries.entity

import com.aesede.modelnpc.content.ModelIdContentMode
import com.typewritermc.core.books.pages.Colors
import com.typewritermc.core.entries.Ref
import com.typewritermc.core.entries.ref
import com.typewritermc.core.extension.annotations.ContentEditor
import com.typewritermc.core.extension.annotations.Default
import com.typewritermc.core.extension.annotations.Entry
import com.typewritermc.core.extension.annotations.Help
import com.typewritermc.core.extension.annotations.OnlyTags
import com.typewritermc.core.extension.annotations.Tags
import com.typewritermc.engine.paper.entry.entity.FakeEntity
import com.typewritermc.engine.paper.entry.entity.SimpleEntityDefinition
import com.typewritermc.engine.paper.entry.entries.ConstVar
import com.typewritermc.engine.paper.entry.entries.EntityData
import com.typewritermc.engine.paper.entry.entries.Var
import com.typewritermc.engine.paper.utils.Sound
import org.bukkit.entity.Player

@Entry(
    "model_npc_definition",
    "An NPC definition backed by a ModelEngine model",
    Colors.ORANGE,
    "material-symbols:smart-toy",
)
@Tags("model_npc_definition")
/**
 * The `Model NPC Definition` defines an NPC whose appearance is a ModelEngine model
 * instead of a vanilla entity type. It is managed exactly like any other Typewriter
 * entity definition: it supports entity data, activities, dialogues and interactions.
 *
 * ## How could this be used?
 * Bring custom Blockbench models to life as quest NPCs: shopkeepers, bosses,
 * companions or any character that needs a unique look beyond vanilla entities.
 */
class ModelNpcDefinition(
    override val id: String = "",
    override val name: String = "",
    @Help("Name shown in chat when this NPC speaks (e.g. in dialogues).")
    override val displayName: Var<String> = ConstVar(""),
    @Help("Sound played when this NPC speaks.")
    override val sound: Sound = Sound.EMPTY,
    @OnlyTags("generic_entity_data", "living_entity_data", "lines", "player_data")
    @Help("Entity data applied to this NPC (scale, glow, equipment, hologram lines...).")
    override val data: List<Ref<EntityData<*>>> = emptyList(),
    @Help("The id of the model, as registered in ModelEngine (the blueprint name).")
    @ContentEditor(ModelIdContentMode::class)
    val modelId: String = "",
    @Help("Base scale of the model. Can still be overridden with Scale entity data.")
    @Default("1.0")
    val scale: Var<Double> = ConstVar(1.0),
    @Help("Show a floating nametag with the display name above the model.")
    @Default("true")
    val showNametag: Var<Boolean> = ConstVar(true),
    @Help("Default animation behaviour of the model.")
    val animations: ModelAnimationSettings = ModelAnimationSettings(),
) : SimpleEntityDefinition {

    override fun create(player: Player): FakeEntity {
        if (showNametag.get(player)) {
            return NamedModelNpcEntity(player, displayName, modelId, scale, animations, ref())
        }
        return ModelNpcEntity(player, modelId, scale, animations)
    }
}

data class ModelAnimationSettings(
    @Help("Drive the model's walk state while the NPC is moving.")
    @Default("true")
    val walkAnimation: Boolean = true,
    @Help("Optional animation played once when the NPC appears to a player.")
    val spawnAnimation: String = "",
)
