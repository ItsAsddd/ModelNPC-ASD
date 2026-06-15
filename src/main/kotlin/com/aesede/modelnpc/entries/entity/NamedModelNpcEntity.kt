package com.aesede.modelnpc.entries.entity

import com.typewritermc.core.entries.Ref
import com.typewritermc.core.utils.point.Vector
import com.typewritermc.engine.paper.entry.entity.DisplayNameProperty
import com.typewritermc.engine.paper.entry.entity.EntityState
import com.typewritermc.engine.paper.entry.entity.FakeEntity
import com.typewritermc.engine.paper.entry.entity.PositionProperty
import com.typewritermc.engine.paper.entry.entries.EntityDefinitionEntry
import com.typewritermc.engine.paper.entry.entries.EntityProperty
import com.typewritermc.engine.paper.entry.entries.LinesProperty
import com.typewritermc.engine.paper.entry.entries.Var
import com.typewritermc.engine.paper.extensions.placeholderapi.parsePlaceholders
import com.typewritermc.engine.paper.utils.Color
import com.typewritermc.engine.paper.utils.asMini
import com.typewritermc.engine.paper.utils.asMiniWithResolvers
import com.typewritermc.engine.paper.utils.isFloodgate
import com.typewritermc.entity.entries.data.minecraft.display.BillboardConstraintProperty
import com.typewritermc.entity.entries.data.minecraft.display.TranslationProperty
import com.typewritermc.entity.entries.data.minecraft.display.text.BackgroundColorProperty
import com.typewritermc.entity.entries.data.minecraft.living.ScaleProperty
import com.typewritermc.entity.entries.entity.custom.InteractionIndicatorEntity
import com.typewritermc.entity.entries.entity.custom.namePlate
import com.typewritermc.entity.entries.entity.custom.namePlateColor
import com.typewritermc.entity.entries.entity.custom.namePlateOffset
import com.typewritermc.entity.entries.entity.minecraft.TextDisplayEntity
import me.tofaa.entitylib.meta.display.AbstractDisplayMeta
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.entity.Player

/**
 * A [ModelNpcEntity] with a floating nametag and an interaction indicator above the
 * model, matching the look and behaviour of Typewriter's named entities.
 */
class NamedModelNpcEntity(
    player: Player,
    private var displayName: Var<String>,
    modelId: String,
    scale: Var<Double>,
    animations: ModelAnimationSettings,
    definition: Ref<out EntityDefinitionEntry>,
) : FakeEntity(player) {

    private val base = ModelNpcEntity(player, modelId, scale, animations)
    private val hologram = TextDisplayEntity(player)
    private val indicator = InteractionIndicatorEntity(player, definition)

    init {
        val text = hologramText()
        hologram.consumeProperties(
            listOf(
                LinesProperty(text),
                TranslationProperty(Vector(0.0, namePlateOffset, 0.0)),
                BillboardConstraintProperty(AbstractDisplayMeta.BillboardConstraints.CENTER),
                BackgroundColorProperty(Color.fromHex(namePlateColor)),
            )
        )
        indicator.consumeProperties(
            listOf(
                TranslationProperty(indicatorOffset(text)),
                BillboardConstraintProperty(AbstractDisplayMeta.BillboardConstraints.CENTER),
                BackgroundColorProperty(Color.fromHex(namePlateColor)),
            )
        )
    }

    override val entityId: Int
        get() = base.entityId

    override val state: EntityState
        get() = base.state

    override fun applyProperties(properties: List<EntityProperty>) {
        base.consumeProperties(properties)
        properties.forEach { property ->
            when (property) {
                is DisplayNameProperty -> displayName = property.displayName
                is PositionProperty -> moveAttachments(property)
                is ScaleProperty -> {
                    val position = base.property(PositionProperty::class) ?: return@forEach
                    moveAttachments(position)
                }
                else -> {}
            }
        }
    }

    override fun tick() {
        base.tick()
        val text = hologramText()
        hologram.consumeProperties(listOf(LinesProperty(text)))
        hologram.tick()
        indicator.consumeProperties(listOf(TranslationProperty(indicatorOffset(text))))
        indicator.tick()
    }

    override fun spawn(location: PositionProperty) {
        base.spawn(location)
        val above = location.add(0.0, base.modelHeight(), 0.0)
        hologram.spawn(above)
        if (!player.isFloodgate) {
            indicator.spawn(above)
        }
    }

    override fun addPassenger(entity: FakeEntity) = base.addPassenger(entity)
    override fun removePassenger(entity: FakeEntity) = base.removePassenger(entity)

    override fun contains(entityId: Int): Boolean =
        base.contains(entityId) || hologram.contains(entityId) || indicator.contains(entityId)

    override fun dispose() {
        base.dispose()
        hologram.dispose()
        indicator.dispose()
    }

    private fun moveAttachments(position: PositionProperty) {
        val above = position.add(0.0, base.modelHeight(), 0.0)
        hologram.consumeProperties(listOf(above))
        indicator.consumeProperties(listOf(above))
    }

    private fun hologramText(): String {
        val lines = property(LinesProperty::class)?.lines ?: ""
        return namePlate.parsePlaceholders(player)
            .asMiniWithResolvers(
                Placeholder.parsed("other", lines),
                Placeholder.parsed("display_name", displayName.get(player).parsePlaceholders(player)),
            )
            .asMini()
            .trim()
    }

    private fun indicatorOffset(text: String): Vector {
        val lines = text.count { it == '\n' } + 1
        return Vector(0.0, lines * 0.3 + namePlateOffset, 0.0)
    }
}
