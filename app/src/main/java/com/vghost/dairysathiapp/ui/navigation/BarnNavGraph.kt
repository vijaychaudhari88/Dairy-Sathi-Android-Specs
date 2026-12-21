package com.vghost.dairysathiapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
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

enum class BreedingHealthSection {
    HEAT,
    AI,
    PD,
    CALVING,
    VACCINATION,
    DEWORMING,
    DEHORNING,
    CLINICAL_TREATMENT,
    MASTITIS_MATRIX
}

data class BottomNavDestination(
    val route: String,
    val labelResKey: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector = selectedIcon,
    val isReadOnlyStub: Boolean = false
) {
    val icon: ImageVector get() = selectedIcon
}

val MvpBottomNavDestinations: List<BottomNavDestination> = listOf(
    BottomNavDestination(
        route = BarnRoutes.HOME,
        labelResKey = BarnStringKeys.NAV_HOME,
        selectedIcon = Icons.Default.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavDestination(
        route = BarnRoutes.ANIMALS,
        labelResKey = BarnStringKeys.NAV_ANIMALS,
        selectedIcon = Icons.AutoMirrored.Filled.List,
        unselectedIcon = Icons.AutoMirrored.Outlined.List
    ),
    BottomNavDestination(
        route = BarnRoutes.BREEDING_HEALTH,
        labelResKey = BarnStringKeys.NAV_BREEDING_HEALTH,
        selectedIcon = Icons.Default.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        isReadOnlyStub = false
    ),
    BottomNavDestination(
        route = BarnRoutes.SETTINGS,
        labelResKey = BarnStringKeys.NAV_SETTINGS,
        selectedIcon = Icons.Default.Settings,
        unselectedIcon = Icons.Outlined.Settings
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

val FullScreenFormRoutes: Set<String> = setOf(
    BarnRoutes.ANIMAL_FORM,
    BarnRoutes.HEAT_FORM,
    BarnRoutes.AI_FORM,
    BarnRoutes.PD_FORM,
    BarnRoutes.CALVING_FORM
)

val FormOrSettingsRoutes: Set<String> = FullScreenFormRoutes + setOf(
    BarnRoutes.SETTINGS,
    BarnRoutes.BACKUP_RESTORE
)
