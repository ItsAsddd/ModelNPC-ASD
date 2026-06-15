package com.aesede.modelnpc.util

import com.ticxo.modelengine.api.ModelEngineAPI
import com.typewritermc.engine.paper.plugin
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min

/**
 * Helpers around the ModelEngine model registry.
 */
object Models {

    /** All model ids currently registered in ModelEngine. */
    fun allIds(): List<String> = runCatching {
        ModelEngineAPI.getAPI().modelRegistry.orderedId.toList()
    }.getOrDefault(emptyList())

    fun exists(modelId: String): Boolean = ModelEngineAPI.getBlueprint(modelId) != null

    /** The animation names defined in [modelId]'s blueprint (empty if the model is unknown). */
    fun animations(modelId: String): List<String> = runCatching {
        ModelEngineAPI.getBlueprint(modelId)?.animations?.keys?.sorted().orEmpty()
    }.getOrDefault(emptyList())

    /** Closest registered ids to [modelId], used for "did you mean" suggestions. */
    fun closest(modelId: String, limit: Int = 3): List<String> {
        val target = modelId.lowercase()
        return allIds().sortedBy { levenshtein(it.lowercase(), target) }.take(limit)
    }

    private val warnedModels = ConcurrentHashMap.newKeySet<String>()

    /** Warns once per unknown model id, suggesting the closest registered ids. */
    fun warnUnknownModel(modelId: String) {
        if (modelId.isBlank()) return
        if (!warnedModels.add(modelId)) return
        val suggestions = closest(modelId)
        val hint = if (suggestions.isEmpty()) "" else " Did you mean: ${suggestions.joinToString(", ")}?"
        plugin.logger.warning("[ModelNPC] Model '$modelId' is not registered in ModelEngine.$hint")
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        var previous = IntArray(b.length + 1) { it }
        val current = IntArray(b.length + 1)
        for (i in 1..a.length) {
            current[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = min(min(current[j - 1] + 1, previous[j] + 1), previous[j - 1] + cost)
            }
            previous = current.copyInto(previous)
        }
        return previous[b.length]
    }
}
