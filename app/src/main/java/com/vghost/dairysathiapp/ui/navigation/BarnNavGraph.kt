package com.vghost.dairysathiapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys

object BarnRoutes {
    const val HOME = "home"
    const val ANIMALS = "animals"
    const val BREEDING_HEALTH = "breeding_health"
    const val SETTINGS = "settings"
    const val TRASH = "trash"
    const val ANIMAL_FORM = "animal_form"
    const val ANIMAL_DETAIL = "animal_detail"
    const val HEAT_FORM = "heat_form"
    const val AI_FORM = "ai_form"
    const val PD_FORM = "pd_form"
    const val CALVING_FORM = "calving_form"
    const val BREEDING_STUB = "breeding_stub"
    const val HEALTH_STUB = "health_stub"
    const val EVP_GUIDE = "evp_guide"
    const val BACKUP_RESTORE = "backup_restore"
    const val HELP_ABOUT = "help_about"
}

data class BottomNavDestination(
    val route: String,
    val labelResKey: String,
    val icon: ImageVector,
    val isReadOnlyStub: Boolean = false
)

val MvpBottomNavDestinations: List<BottomNavDestination> = listOf(
    BottomNavDestination(
        route = BarnRoutes.HOME,
        labelResKey = BarnStringKeys.NAV_HOME,
        icon = Icons.Default.Home
    ),
    BottomNavDestination(
        route = BarnRoutes.ANIMALS,
        labelResKey = BarnStringKeys.NAV_ANIMALS,
        icon = Icons.AutoMirrored.Filled.List
    ),
    BottomNavDestination(
        route = BarnRoutes.BREEDING_HEALTH,
        labelResKey = BarnStringKeys.NAV_BREEDING_HEALTH,
        icon = Icons.Default.Favorite,
        isReadOnlyStub = true
    ),
    BottomNavDestination(
        route = BarnRoutes.SETTINGS,
        labelResKey = BarnStringKeys.NAV_SETTINGS,
        icon = Icons.Default.Settings
    )
)

data class QuickActionItem(
    val id: String,
    val labelResKey: String
)

val DefaultQuickActions: List<QuickActionItem> = listOf(
    QuickActionItem(id = "add_animal", labelResKey = BarnStringKeys.QA_ADD_ANIMAL),
    QuickActionItem(id = "log_heat", labelResKey = BarnStringKeys.QA_LOG_HEAT),
    QuickActionItem(id = "record_ai", labelResKey = BarnStringKeys.QA_RECORD_AI),
    QuickActionItem(id = "open_trash", labelResKey = BarnStringKeys.QA_OPEN_TRASH)
)

val FormOrSettingsRoutes: Set<String> = setOf(
    BarnRoutes.ANIMAL_FORM,
    BarnRoutes.HEAT_FORM,
    BarnRoutes.AI_FORM,
    BarnRoutes.PD_FORM,
    BarnRoutes.CALVING_FORM,
    BarnRoutes.SETTINGS,
    BarnRoutes.BACKUP_RESTORE
)
