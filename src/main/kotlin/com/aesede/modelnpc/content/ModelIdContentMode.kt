package com.aesede.modelnpc.content

import com.aesede.modelnpc.preview.ModelPreview
import com.aesede.modelnpc.util.Models
import com.typewritermc.core.entries.Entry
import com.typewritermc.core.entries.Ref
import com.typewritermc.core.interaction.context
import com.typewritermc.core.utils.failure
import com.typewritermc.core.utils.ok
import com.typewritermc.engine.paper.content.ContentComponent
import com.typewritermc.engine.paper.content.ContentContext
import com.typewritermc.engine.paper.content.ContentMode
import com.typewritermc.engine.paper.content.entryId
import com.typewritermc.engine.paper.content.fieldPath
import com.typewritermc.engine.paper.content.components.IntractableItem
import com.typewritermc.engine.paper.content.components.ItemsComponent
import com.typewritermc.engine.paper.content.components.bossBar
import com.typewritermc.engine.paper.content.components.exit
import com.typewritermc.engine.paper.content.components.onInteract
import com.typewritermc.engine.paper.entry.entries.InteractionEndTrigger
import com.typewritermc.engine.paper.entry.fieldValue
import com.typewritermc.engine.paper.entry.triggerFor
import com.typewritermc.engine.paper.utils.asMini
import com.typewritermc.engine.paper.utils.msg
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil
import kotlin.math.max

/**
 * The in-game picker that backs the `modelId` field of a Model NPC Definition.
 *
 * Instead of cramming models into the hotbar, this presents a small **3-button menu** in the
 * hotbar — and each button leads to a richer way of finding a model:
 *
 * 1. **Model Selector** — opens a paged chest GUI (left-click = pick, right-click = preview)
 *    with a chat-driven search button.
 * 2. **Cancel** — leaves the field unchanged.
 * 3. **Chat List** — prints a paged, clickable list of model ids in chat.
 */
class ModelIdContentMode(context: ContentContext, player: Player) : ContentMode(context, player) {

    private lateinit var entryId: String
    private lateinit var fieldPath: String

    override suspend fun setup(): Result<Unit> {
        entryId = context.entryId ?: return failure("No entry id found in the content context")
        fieldPath = context.fieldPath ?: return failure("No field path found in the content context")
        if (Models.allIds().isEmpty()) return failure("No ModelEngine models are registered on this server")

        active[player.uniqueId] = this
        +MenuComponent(this)
        bossBar { title = "<gold>Model picker · <gray>pick a button: <yellow>Selector · Cancel · Chat List" }
        exit()
        return ok(Unit)
    }

    override suspend fun dispose() {
        active.remove(player.uniqueId)
        pendingSearch.remove(player.uniqueId)
        super.dispose()
    }

    /** Writes [id] into the Typewriter field and closes the editor. */
    fun applyModel(id: String) {
        player.closeInventory()
        Ref(entryId, Entry::class).fieldValue(fieldPath, id, String::class.java)
        end()
    }

    /** Leaves the field untouched and closes the editor. */
    fun cancel() {
        player.closeInventory()
        player.msg("<gray>Model selection cancelled.")
        end()
    }

    /** Spawns a throw-away copy of [id] in front of the player for a few seconds. */
    fun preview(id: String) = ModelPreview.show(player, id)

    private var lastClickAt = 0L

    /**
     * Debounce for the hotbar buttons: a single physical click can deliver the interact action
     * more than once, which would (visibly) double the chat list. Accept at most one click per
     * 250 ms.
     */
    fun acceptClick(): Boolean {
        val now = System.currentTimeMillis()
        if (now - lastClickAt < 250L) return false
        lastClickAt = now
        return true
    }

    /** Opens the paged model chest GUI. */
    fun openSelector() = ModelSelectorGui(player, this).open()

    /** Closes the GUI and waits for the player's next chat message to use as a search filter. */
    fun promptSearch(gui: ModelSelectorGui) {
        pendingSearch[player.uniqueId] = gui
        player.closeInventory()
        player.msg("<aqua>Type a model name in chat to search <gray>(or type <white>cancel<gray>):")
    }

    /** Sends a paged, clickable list of model ids in chat. */
    fun sendChatList(page: Int) {
        val all = Models.allIds().sorted()
        if (all.isEmpty()) {
            player.msg("<red>No ModelEngine models are registered on this server.")
            return
        }
        val pageCount = max(1, ceil(all.size / CHAT_PAGE_SIZE.toDouble()).toInt())
        val p = page.coerceIn(0, pageCount - 1)

        player.msg("<gold><bold>──────── Models ────────</bold> <gray>(${p + 1}/$pageCount)")
        all.drop(p * CHAT_PAGE_SIZE).take(CHAT_PAGE_SIZE).forEachIndexed { index, id ->
            val number = p * CHAT_PAGE_SIZE + index + 1
            val add = "<green><click:run_command:'/tw modelnpc apply $id'><hover:show_text:'<green>Set this model on the field'>[+]</hover></click>"
            val eye = "<aqua><click:run_command:'/tw modelnpc preview $id'><hover:show_text:'<aqua>Preview this model for 10s'>[👁]</hover></click>"
            player.msg("<gray>$number- <yellow>$id <gray>$add $eye")
        }
        val prev = if (p > 0) "<green><click:run_command:'/tw modelnpc chatlist ${p - 1}'><hover:show_text:'Previous page'>[◀]</hover></click>" else "<dark_gray>[◀]"
        val next = if (p < pageCount - 1) "<green><click:run_command:'/tw modelnpc chatlist ${p + 1}'><hover:show_text:'Next page'>[▶]</hover></click>" else "<dark_gray>[▶]"
        player.msg("<gold>──────── $prev <gray>|</gray> $next <gold>────────")
    }

    private fun end() = InteractionEndTrigger.triggerFor(player, context { })

    companion object {
        /** The content mode currently open per player (used by the chat-list commands and search). */
        val active = ConcurrentHashMap<UUID, ModelIdContentMode>()

        /** Players whose next chat message should be captured as a selector search filter. */
        val pendingSearch = ConcurrentHashMap<UUID, ModelSelectorGui>()

        const val CHAT_PAGE_SIZE = 10
    }
}

/** The 3-button hotbar menu shown while the picker is open. */
private class MenuComponent(private val mode: ModelIdContentMode) : ItemsComponent, ContentComponent {

    override fun items(player: Player): Map<Int, IntractableItem> = mapOf(
        SELECTOR_SLOT to menuItem(Material.ENDER_CHEST, "<gold>Model Selector", "<gray>Open a paged model GUI")
            .onInteract { if (it.type.isClick && mode.acceptClick()) mode.openSelector() },
        CANCEL_SLOT to menuItem(Material.BARRIER, "<red>Cancel", "<gray>Close without changing the field")
            .onInteract { if (it.type.isClick && mode.acceptClick()) mode.cancel() },
        CHATLIST_SLOT to menuItem(Material.BOOK, "<aqua>Chat List", "<gray>List models in chat (clickable)")
            .onInteract { if (it.type.isClick && mode.acceptClick()) mode.sendChatList(0) },
    )

    override suspend fun initialize(player: Player) {}
    override suspend fun tick(player: Player) {}
    override suspend fun dispose(player: Player) {}

    private fun menuItem(material: Material, name: String, vararg lore: String): ItemStack =
        ItemStack(material).also { item ->
            item.editMeta { meta ->
                meta.displayName(name.asMini().decoration(TextDecoration.ITALIC, false))
                meta.lore(lore.map { it.asMini().decoration(TextDecoration.ITALIC, false) })
            }
        }

    private companion object {
        const val SELECTOR_SLOT = 3
        const val CANCEL_SLOT = 4
        const val CHATLIST_SLOT = 5
    }
}
