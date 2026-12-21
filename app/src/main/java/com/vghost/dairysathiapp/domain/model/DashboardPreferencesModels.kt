package com.vghost.dairysathiapp.domain.model

enum class DashboardViewMode {
    STANDARD,
    COMPACT,
    ANALYTICS_FOCUS;

    companion object {
        fun fromPersisted(raw: String?): DashboardViewMode =
            entries.firstOrNull { it.name == raw } ?: STANDARD
    }
}

enum class FabPosition {
    RIGHT,
    LEFT;

    companion object {
        fun fromPersisted(raw: String?): FabPosition =
            entries.firstOrNull { it.name == raw } ?: RIGHT
    }
}

enum class DashboardSectionId {
    HERD_SUMMARY,
    FERTILITY_SUMMARY,
    ALERTS,
    QUICK_INSIGHTS,
    RECENT_ACTIVITIES,
    QUICK_NAV,
    UPCOMING_EVENTS,
    QUICK_STATS
}

data class DashboardSectionConfig(
    val id: DashboardSectionId,
    val visible: Boolean = true
)

object DashboardLayoutCodec {
    const val MIN_VISIBLE_SECTIONS = 2

    fun defaultLayout(): List<DashboardSectionConfig> =
        DashboardSectionId.entries.map { DashboardSectionConfig(id = it, visible = true) }

    fun encode(layout: List<DashboardSectionConfig>): String =
        layout.joinToString(prefix = "[", postfix = "]", separator = ",") { item ->
            "{\"id\":\"${item.id.name}\",\"visible\":${item.visible}}"
        }

    fun decode(raw: String?): List<DashboardSectionConfig> {
        if (raw.isNullOrBlank() || raw.trim() == "[]") return defaultLayout()
        val entryRegex = Regex("""\{"id":"([A-Z_]+)","visible":(true|false)\}""")
        val parsed = entryRegex.findAll(raw).mapNotNull { match ->
            val id = DashboardSectionId.entries.firstOrNull { it.name == match.groupValues[1] }
                ?: return@mapNotNull null
            DashboardSectionConfig(id = id, visible = match.groupValues[2] == "true")
        }.distinctBy { it.id }.toMutableList()
        if (parsed.isEmpty()) return defaultLayout()
        val existingIds = parsed.map { it.id }.toSet()
        for (missing in DashboardSectionId.entries) {
            if (missing !in existingIds) {
                parsed.add(DashboardSectionConfig(id = missing, visible = true))
            }
        }
        return if (parsed.count { it.visible } >= MIN_VISIBLE_SECTIONS) parsed else defaultLayout()
    }

    fun moveUp(layout: List<DashboardSectionConfig>, id: DashboardSectionId): List<DashboardSectionConfig> {
        val index = layout.indexOfFirst { it.id == id }
        if (index <= 0) return layout
        val mutable = layout.toMutableList()
        val item = mutable.removeAt(index)
        mutable.add(index - 1, item)
        return mutable
    }

    fun moveDown(layout: List<DashboardSectionConfig>, id: DashboardSectionId): List<DashboardSectionConfig> {
        val index = layout.indexOfFirst { it.id == id }
        if (index < 0 || index >= layout.lastIndex) return layout
        val mutable = layout.toMutableList()
        val item = mutable.removeAt(index)
        mutable.add(index + 1, item)
        return mutable
    }

    /**
     * Returns updated layout, or null if hiding [id] would drop visible count below [MIN_VISIBLE_SECTIONS].
     */
    fun toggleVisibility(layout: List<DashboardSectionConfig>, id: DashboardSectionId): List<DashboardSectionConfig>? {
        val index = layout.indexOfFirst { it.id == id }
        if (index < 0) return layout
        val current = layout[index]
        if (current.visible && layout.count { it.visible } <= MIN_VISIBLE_SECTIONS) {
            return null
        }
        return layout.toMutableList().apply {
            this[index] = current.copy(visible = !current.visible)
        }
    }
}
