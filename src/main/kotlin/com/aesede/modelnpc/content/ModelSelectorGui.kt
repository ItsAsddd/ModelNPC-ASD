package com.aesede.modelnpc.content

import com.aesede.modelnpc.util.Models
import com.typewritermc.engine.paper.utils.asMini
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack
import kotlin.math.ceil
import kotlin.math.max

/**
 * A paged chest GUI that lists ModelEngine models for the [ModelIdContentMode] picker.
 *
 * * **Left-click** a model → set it on the Typewriter field (and close the editor).
 * * **Right-click** a model → preview it in the world for ~10s.
 * * **Search** button → type a name in chat; the GUI reopens filtered.
 * * **◀ / ▶** → page through the (optionally filtered) results.
 */
class ModelSelectorGui(
    val player: Player,
    val mode: ModelIdContentMode,
) : InventoryHolder {

    var filter: String = ""
    private var page = 0
    private val slotModels = HashMap<Int, String>()
    private val inventory: Inventory = Bukkit.createInventory(this, SIZE, "Model Selector".asMini())

    override fun getInventory(): Inventory = inventory

    /** (Re)render and show the GUI to the player. */
    fun open() {
        render()
        player.openInventory(inventory)
    }

    /** Apply a fresh [filter] from chat search, jump to the first page and reopen. */
    fun applySearch(search: String) {
        filter = search
        page = 0
        open()
    }

    private fun matches(): List<String> {
        val all = Models.allIds().sorted()
        return if (filter.isBlank()) all else all.filter { it.contains(filter, ignoreCase = true) }
    }

    private fun render() {
        inventory.clear()
        slotModels.clear()
        val ids = matches()
        val pageCount = max(1, ceil(ids.size / MODELS_PER_PAGE.toDouble()).toInt())
        page = page.coerceIn(0, pageCount - 1)

        ids.drop(page * MODELS_PER_PAGE).take(MODELS_PER_PAGE).forEachIndexed { index, id ->
            slotModels[index] = id
            inventory.setItem(index, modelItem(id))
        }

        if (page > 0) inventory.setItem(PREV, control(Material.ARROW, "<yellow>◀ Previous page", "<gray>Page ${page}/${pageCount - 1}"))
        if (page < pageCount - 1) inventory.setItem(NEXT, control(Material.SPECTRAL_ARROW, "<yellow>Next page ▶", "<gray>Page ${page + 2}/$pageCount"))
        inventory.setItem(
            SEARCH,
            control(
                Material.OAK_SIGN,
                "<aqua>Search",
                "<gray>Click to type a name in chat",
                if (filter.isNotBlank()) "<gray>Current filter: <white>$filter" else "<dark_gray>No filter",
            ),
        )
        inventory.setItem(
            INFO,
            control(
                Material.BOOK,
                "<gold>${ids.size} model(s)",
                "<green>Left-click <gray>a model to select it",
                "<aqua>Right-click <gray>a model to preview it",
            ),
        )
        inventory.setItem(BACK, control(Material.BARRIER, "<red>Back", "<gray>Return to the picker menu"))
    }

    /** Routes a top-inventory click (already cancelled by the listener). */
    fun handleClick(rawSlot: Int, click: ClickType) {
        val modelId = slotModels[rawSlot]
        if (modelId != null) {
            when {
                click.isRightClick -> mode.preview(modelId)
                click.isLeftClick -> mode.applyModel(modelId)
            }
            return
        }
        when (rawSlot) {
            PREV -> { page--; render() }
            NEXT -> { page++; render() }
            SEARCH -> mode.promptSearch(this)
            BACK -> player.closeInventory()
        }
    }

    private fun modelItem(id: String): ItemStack = ItemStack(Material.ARMOR_STAND).also { item ->
        item.editMeta { meta ->
            meta.displayName("<yellow>$id".asMini().decoration(TextDecoration.ITALIC, false))
            meta.lore(
                listOf(
                    "<green>Left-click <gray>to select".asMini().decoration(TextDecoration.ITALIC, false),
                    "<aqua>Right-click <gray>to preview".asMini().decoration(TextDecoration.ITALIC, false),
                ),
            )
        }
    }

    private fun control(material: Material, name: String, vararg lore: String): ItemStack = ItemStack(material).also { item ->
        item.editMeta { meta ->
            meta.displayName(name.asMini().decoration(TextDecoration.ITALIC, false))
            meta.lore(lore.map { it.asMini().decoration(TextDecoration.ITALIC, false) })
        }
    }

    companion object {
        const val SIZE = 54
        const val MODELS_PER_PAGE = 45 // top 5 rows
        const val PREV = 45
        const val INFO = 47
        const val SEARCH = 49
        const val BACK = 51
        const val NEXT = 53
    }
}
