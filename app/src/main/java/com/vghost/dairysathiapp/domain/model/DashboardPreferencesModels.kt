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
