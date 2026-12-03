package com.vghost.dairysathiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.ui.chrome.BarnScaffold
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import com.vghost.dairysathiapp.ui.theme.BarnTypography

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var currentRoute by remember { mutableStateOf(BarnRoutes.HOME) }
            val topLevelRoutes = remember {
                setOf(
                    BarnRoutes.HOME,
                    BarnRoutes.ANIMALS,
                    BarnRoutes.BREEDING_HEALTH,
                    BarnRoutes.SETTINGS
                )
            }
            val titleKey = when (currentRoute) {
                BarnRoutes.HOME -> BarnStringKeys.NAV_HOME
                BarnRoutes.ANIMALS -> BarnStringKeys.NAV_ANIMALS
                BarnRoutes.BREEDING_HEALTH -> BarnStringKeys.NAV_BREEDING_HEALTH
                BarnRoutes.SETTINGS -> BarnStringKeys.NAV_SETTINGS
                BarnRoutes.TRASH -> BarnStringKeys.NAV_TRASH
                BarnRoutes.BREEDING_STUB -> BarnStringKeys.NAV_BREEDING
                BarnRoutes.HEALTH_STUB -> BarnStringKeys.NAV_HEALTH
                BarnRoutes.EVP_GUIDE -> BarnStringKeys.NAV_EVP_GUIDE
                BarnRoutes.BACKUP_RESTORE -> BarnStringKeys.NAV_BACKUP_RESTORE
                BarnRoutes.HELP_ABOUT -> BarnStringKeys.NAV_HELP_ABOUT
                else -> BarnStringKeys.APP_TITLE
            }

            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(locale = BarnLocale.GU) {
                    BarnScaffold(
                        currentRoute = currentRoute,
                        titleKey = titleKey,
                        isTopLevel = currentRoute in topLevelRoutes,
                        farmerId = "guest_pending",
                        ownerName = "Dairy Sathi",
                        farmSubtitle = null,
                        isOffline = true,
                        fabSize = FabSize.NORMAL,
                        pinnedQuickActionIds = DefaultQuickActions.map { it.id },
                        onNavigate = { currentRoute = it },
                        onBack = { currentRoute = BarnRoutes.HOME },
                        onSearchClick = { currentRoute = BarnRoutes.ANIMALS },
                        onNotificationsClick = { currentRoute = BarnRoutes.HOME },
                        onFabPrimaryClick = { currentRoute = BarnRoutes.ANIMAL_FORM },
                        onQuickActionClick = { actionId ->
                            if (actionId == "open_trash") {
                                currentRoute = BarnRoutes.TRASH
                            } else {
                                currentRoute = BarnRoutes.ANIMAL_FORM
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            BarnText(
                                textKey = titleKey,
                                style = BarnTypography.headline
                            )
                        }
                    }
                }
            }
        }
    }
}
