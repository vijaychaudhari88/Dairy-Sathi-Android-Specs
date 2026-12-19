package com.vghost.dairysathiapp.ui.theme

import androidx.compose.runtime.Composable
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.ui.i18n.LocalBarnLocale

@Composable
fun BarnTheme(
    themeMode: BarnThemeMode = BarnThemeMode.SUNLIGHT_FLAT,
    locale: BarnLocale = LocalBarnLocale.current,
    content: @Composable () -> Unit
) {
    DairySathiTheme(
        themeMode = themeMode,
        locale = locale,
        content = content
    )
}
