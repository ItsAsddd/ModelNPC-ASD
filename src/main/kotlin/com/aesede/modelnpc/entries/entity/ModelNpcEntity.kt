package com.aesede.modelnpc.entries.entity

import com.aesede.modelnpc.util.Models
import com.destroystokyo.paper.profile.ProfileProperty
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot
import com.ticxo.modelengine.api.ModelEngineAPI
import com.ticxo.modelengine.api.entity.Dummy
import com.ticxo.modelengine.api.model.ActiveModel
import com.ticxo.modelengine.api.model.ModeledEntity
import com.ticxo.modelengine.api.model.bone.BoneBehaviorTypes
import com.ticxo.modelengine.api.model.bone.type.HeldItem
import com.ticxo.modelengine.api.model.bone.type.PlayerLimb
import com.typewritermc.engine.paper.entry.entity.EntityState
import com.typewritermc.engine.paper.entry.entity.FakeEntity
import com.typewritermc.engine.paper.entry.entity.PositionProperty
import com.typewritermc.engine.paper.entry.entity.SkinProperty
import com.typewritermc.engine.paper.entry.entries.EntityProperty
import com.typewritermc.engine.paper.entry.entries.Var
import com.typewritermc.engine.paper.utils.toBukkitLocation
import com.typewritermc.entity.entries.data.minecraft.GlowingEffectProperty
import com.typewritermc.entity.entries.data.minecraft.SpeedProperty
import com.typewritermc.entity.entries.data.minecraft.living.EquipmentProperty
import com.typewritermc.entity.entries.data.minecraft.living.ScaleProperty
import io.github.retrooper.packetevents.util.SpigotConversionUtil
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.entity.ItemDisplay
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicReference

/**
 * A Typewriter [FakeEntity] rendered through ModelEngine.
 *
 * The NPC is backed by a virtual ModelEngine [Dummy] (no real server entity), with
 * per-player visibility driven by `setForceViewing`, so every player gets their own
 * private view of the NPC — exactly like Typewriter's packet-based entities.
 */
class ModelNpcEntity(
    player: Player,
    val modelId: String,
    scale: Var<Double>,
    private val animations: ModelAnimationSettings,
) : FakeEntity(player) {

    private val baseScale: Double = scale.get(player)

    private val dummy: Dummy<Any?> = Dummy<Any?>().apply {
        setDetectingPlayers(false)
        bodyRotationController.setRotationDuration(0)
        bodyRotationController.setRotationDelay(0)
    }

    private var modeledEntity: ModeledEntity? = null
    var activeModel: ActiveModel? = null
        private set

    private val pendingLocations = ConcurrentLinkedQueue<Location>()
    private val lastLocation = AtomicReference<Location>()

    override val entityId: Int
        get() = dummy.entityId

    override val state: EntityState
        get() = EntityState(modelHeight(), movementSpeed())

    override fun spawn(location: PositionProperty) {
        if (!Models.exists(modelId)) {
            Models.warnUnknownModel(modelId)
            return
        }

        moveTo(location.toBukkitLocation())

        val modeled = ModelEngineAPI.createModeledEntity(dummy)
        modeled.setModelRotationLocked(false)
        modeledEntity = modeled

        val model = ModelEngineAPI.createActiveModel(modelId)
        if (baseScale != 1.0) {
            model.setScale(baseScale)
            model.setHitboxScale(baseScale)
        }
        modeled.addModel(model, true)
        activeModel = model

        dummy.setForceViewing(player, true)

        if (animations.spawnAnimation.isNotBlank()) {
            model.animationHandler.playAnimation(animations.spawnAnimation, 0.0, 0.0, 1.0, true)
        }

        super.spawn(location)
    }

    override fun applyProperties(properties: List<EntityProperty>) {
        properties.forEach { property ->
            when (property) {
                is PositionProperty -> pendingLocations.add(property.toBukkitLocation())
                is ScaleProperty -> activeModel?.let {
                    it.setScale(property.scale)
                    it.setHitboxScale(property.scale)
                }
                is GlowingEffectProperty -> {
                    dummy.setGlowing(property.glowing)
                    dummy.setGlowColor(property.color.color)
                }
                is SkinProperty -> applySkin(property)
                is EquipmentProperty -> applyEquipment(property)
                else -> {}
            }
        }
    }

    // Typewriter ticks entities from its own scheduler. The dummy is virtual, so
    // feeding it the next queued location here is what actually moves the model.
    override fun tick() {
        val next = pendingLocations.poll() ?: return
        val previous = lastLocation.get()
        if (animations.walkAnimation) {
            val moving = previous != null && previous.world == next.world &&
                    previous.distanceSquared(next) > MOVING_THRESHOLD_SQUARED
            dummy.setWalking(moving)
        }
        moveTo(next)
    }

    // Models cannot carry packet entities; nametags follow via position updates instead.
    override fun addPassenger(entity: FakeEntity) {}
    override fun removePassenger(entity: FakeEntity) {}

    override fun contains(entityId: Int): Boolean = this.entityId == entityId

    override fun dispose() {
        activeModel?.setRemoved(true)
        activeModel = null
        modeledEntity = null
        dummy.setRemoved(true)
    }

    fun modelHeight(): Double {
        val blueprint = ModelEngineAPI.getBlueprint(modelId) ?: return 0.0
        val scale = property(ScaleProperty::class)?.scale ?: baseScale
        return blueprint.mainHitbox.height * scale
    }

    private fun movementSpeed(): Float = property(SpeedProperty::class)?.speed ?: DEFAULT_SPEED

    private fun moveTo(location: Location) {
        lastLocation.set(location)
        dummy.syncLocation(location)
    }

    private fun applySkin(property: SkinProperty) {
        val model = activeModel ?: return
        val profile = Bukkit.createProfile(UUID.randomUUID()).apply {
            setProperty(ProfileProperty("textures", property.texture, property.signature))
        }
        model.bones.values.forEach { bone ->
            bone.getBoneBehavior(BoneBehaviorTypes.PLAYER_LIMB).ifPresent { behavior ->
                (behavior as? PlayerLimb)?.setTexture(profile)
            }
        }
    }

    private fun applyEquipment(property: EquipmentProperty) {
        val model = activeModel ?: return
        val head = property.data[EquipmentSlot.HELMET]?.toBukkit()
        val mainHand = property.data[EquipmentSlot.MAIN_HAND]?.toBukkit()
        val offHand = property.data[EquipmentSlot.OFF_HAND]?.toBukkit()
        model.bones.values.forEach { bone ->
            bone.getBoneBehavior(BoneBehaviorTypes.ITEM).ifPresent { behavior ->
                val heldItem = behavior as? HeldItem ?: return@ifPresent
                val item = when (heldItem.display) {
                    ItemDisplay.ItemDisplayTransform.HEAD -> head
                    ItemDisplay.ItemDisplayTransform.THIRDPERSON_RIGHTHAND -> mainHand
                    ItemDisplay.ItemDisplayTransform.THIRDPERSON_LEFTHAND -> offHand
                    else -> null
                } ?: return@ifPresent
                heldItem.setItemProvider { item }
            }
        }
    }

    private fun com.github.retrooper.packetevents.protocol.item.ItemStack.toBukkit(): ItemStack =
        SpigotConversionUtil.toBukkitItemStack(this)

    private companion object {
        const val MOVING_THRESHOLD_SQUARED = 0.0001
        const val DEFAULT_SPEED = 0.2085f
    }
}
