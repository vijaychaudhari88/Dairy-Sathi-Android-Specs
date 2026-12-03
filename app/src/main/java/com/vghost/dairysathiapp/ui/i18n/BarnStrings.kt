package com.vghost.dairysathiapp.ui.i18n

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.ui.chrome.BarnTestTags
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

data class ResolvedBarnText(
    val text: String,
    val isEnglishFallback: Boolean
)

object BarnStringKeys {
    const val APP_TITLE = "app_title"
    const val NAV_HOME = "nav_home"
    const val NAV_ANIMALS = "nav_animals"
    const val NAV_BREEDING_HEALTH = "nav_breeding_health"
    const val NAV_SETTINGS = "nav_settings"
    const val NAV_TRASH = "nav_trash"
    const val NAV_BREEDING = "nav_breeding"
    const val NAV_HEALTH = "nav_health"
    const val NAV_EVP_GUIDE = "nav_evp_guide"
    const val NAV_BACKUP_RESTORE = "nav_backup_restore"
    const val NAV_HELP_ABOUT = "nav_help_about"
    const val STATUS_OFFLINE = "status_offline"
    const val STATUS_SYNCED = "status_synced"
    const val ACTION_SEARCH = "action_search"
    const val ACTION_NOTIFICATIONS = "action_notifications"
    const val ACTION_MENU = "action_menu"
    const val ACTION_BACK = "action_back"
    const val ACTION_ADD_ANIMAL = "action_add_animal"
    const val QUICK_ACTIONS_TITLE = "quick_actions_title"
    const val QA_ADD_ANIMAL = "qa_add_animal"
    const val QA_LOG_HEAT = "qa_log_heat"
    const val QA_RECORD_AI = "qa_record_ai"
    const val QA_OPEN_TRASH = "qa_open_trash"
    const val REPRO_IN_HEAT = "repro_in_heat"
    const val REPRO_CALVING = "repro_calving"
    const val REPRO_PREGNANT = "repro_pregnant"
    const val REPRO_DRY = "repro_dry"
    const val REPRO_BRED_AI = "repro_bred_ai"
    const val EN_FALLBACK_PROBE = "en_fallback_probe"
}

object BarnStrings {
    private val guStrings = mapOf(
        BarnStringKeys.APP_TITLE to "ડેરી સાથી",
        BarnStringKeys.NAV_HOME to "હોમ",
        BarnStringKeys.NAV_ANIMALS to "પશુઓ",
        BarnStringKeys.NAV_BREEDING_HEALTH to "સંવર્ધન અને આરોગ્ય",
        BarnStringKeys.NAV_SETTINGS to "સેટિંગ્સ",
        BarnStringKeys.NAV_TRASH to "આર્કાઇવ / ૩૦-દિવસ કચરાપેટી",
        BarnStringKeys.NAV_BREEDING to "સંવર્ધન (વાંચવા માટે)",
        BarnStringKeys.NAV_HEALTH to "આરોગ્ય (વાંચવા માટે)",
        BarnStringKeys.NAV_EVP_GUIDE to "EVP માર્ગદર્શિકા",
        BarnStringKeys.NAV_BACKUP_RESTORE to "બેકઅપ અને રિસ્ટોર",
        BarnStringKeys.NAV_HELP_ABOUT to "મદદ / વિશે",
        BarnStringKeys.STATUS_OFFLINE to "ઓફલાઇન",
        BarnStringKeys.STATUS_SYNCED to "સિંક થયેલ",
        BarnStringKeys.ACTION_SEARCH to "શોધો",
        BarnStringKeys.ACTION_NOTIFICATIONS to "સૂચનાઓ",
        BarnStringKeys.ACTION_MENU to "મેનુ",
        BarnStringKeys.ACTION_BACK to "પાછા",
        BarnStringKeys.ACTION_ADD_ANIMAL to "નવું પશુ ઉમેરો",
        BarnStringKeys.QUICK_ACTIONS_TITLE to "ઝડપી ક્રિયાઓ",
        BarnStringKeys.QA_ADD_ANIMAL to "પશુ ઉમેરો",
        BarnStringKeys.QA_LOG_HEAT to "વેતર નોંધો",
        BarnStringKeys.QA_RECORD_AI to "બીજદાન નોંધો",
        BarnStringKeys.QA_OPEN_TRASH to "૩૦-દિવસ કચરાપેટી",
        BarnStringKeys.REPRO_IN_HEAT to "વેતર",
        BarnStringKeys.REPRO_CALVING to "વિયાણ",
        BarnStringKeys.REPRO_PREGNANT to "ગાભણ",
        BarnStringKeys.REPRO_DRY to "વસૂકેલ",
        BarnStringKeys.REPRO_BRED_AI to "બીજદાન"
    )

    private val hiStrings = mapOf(
        BarnStringKeys.APP_TITLE to "डेयरी साथी",
        BarnStringKeys.NAV_HOME to "होम",
        BarnStringKeys.NAV_ANIMALS to "पशु",
        BarnStringKeys.NAV_BREEDING_HEALTH to "प्रजनन और स्वास्थ्य",
        BarnStringKeys.NAV_SETTINGS to "सेटिंग्स",
        BarnStringKeys.NAV_TRASH to "आर्काइव / 30-दिन ट्रैश",
        BarnStringKeys.NAV_BREEDING to "प्रजनन (केवल पढ़ें)",
        BarnStringKeys.NAV_HEALTH to "स्वास्थ्य (केवल पढ़ें)",
        BarnStringKeys.NAV_EVP_GUIDE to "EVP गाइड",
        BarnStringKeys.NAV_BACKUP_RESTORE to "बैकअप और रीस्टोर",
        BarnStringKeys.NAV_HELP_ABOUT to "मदद / परिचय",
        BarnStringKeys.STATUS_OFFLINE to "ऑफ़लाइन",
        BarnStringKeys.STATUS_SYNCED to "सिंक",
        BarnStringKeys.ACTION_SEARCH to "खोजें",
        BarnStringKeys.ACTION_NOTIFICATIONS to "सूचनाएं",
        BarnStringKeys.ACTION_MENU to "मेनू",
        BarnStringKeys.ACTION_BACK to "वापस",
        BarnStringKeys.ACTION_ADD_ANIMAL to "नया पशु जोड़ें",
        BarnStringKeys.QUICK_ACTIONS_TITLE to "त्वरित क्रियाएं",
        BarnStringKeys.QA_ADD_ANIMAL to "पशु जोड़ें",
        BarnStringKeys.QA_LOG_HEAT to "हीट दर्ज करें",
        BarnStringKeys.QA_RECORD_AI to "एआई दर्ज करें",
        BarnStringKeys.QA_OPEN_TRASH to "30-दिन ट्रैश",
        BarnStringKeys.REPRO_IN_HEAT to "हीट",
        BarnStringKeys.REPRO_CALVING to "ब्यांत",
        BarnStringKeys.REPRO_PREGNANT to "गाभिन",
        BarnStringKeys.REPRO_DRY to "सूखा",
        BarnStringKeys.REPRO_BRED_AI to "एआई"
    )

    private val enStrings = mapOf(
        BarnStringKeys.APP_TITLE to "Dairy Sathi",
        BarnStringKeys.NAV_HOME to "Home",
        BarnStringKeys.NAV_ANIMALS to "Animals",
        BarnStringKeys.NAV_BREEDING_HEALTH to "Breeding & Health",
        BarnStringKeys.NAV_SETTINGS to "Settings",
        BarnStringKeys.NAV_TRASH to "Archived / 30-Day Trash",
        BarnStringKeys.NAV_BREEDING to "Breeding (Read-Only)",
        BarnStringKeys.NAV_HEALTH to "Health (Read-Only)",
        BarnStringKeys.NAV_EVP_GUIDE to "EVP Guide",
        BarnStringKeys.NAV_BACKUP_RESTORE to "Backup & Restore",
        BarnStringKeys.NAV_HELP_ABOUT to "Help / About",
        BarnStringKeys.STATUS_OFFLINE to "Offline",
        BarnStringKeys.STATUS_SYNCED to "Synced",
        BarnStringKeys.ACTION_SEARCH to "Search",
        BarnStringKeys.ACTION_NOTIFICATIONS to "Notifications",
        BarnStringKeys.ACTION_MENU to "Menu",
        BarnStringKeys.ACTION_BACK to "Back",
        BarnStringKeys.ACTION_ADD_ANIMAL to "Add Animal",
        BarnStringKeys.QUICK_ACTIONS_TITLE to "Quick Actions",
        BarnStringKeys.QA_ADD_ANIMAL to "Add Animal",
        BarnStringKeys.QA_LOG_HEAT to "Log Heat",
        BarnStringKeys.QA_RECORD_AI to "Record AI",
        BarnStringKeys.QA_OPEN_TRASH to "30-Day Trash",
        BarnStringKeys.REPRO_IN_HEAT to "In Heat",
        BarnStringKeys.REPRO_CALVING to "Calving",
        BarnStringKeys.REPRO_PREGNANT to "Pregnant",
        BarnStringKeys.REPRO_DRY to "Dry",
        BarnStringKeys.REPRO_BRED_AI to "Bred / AI",
        BarnStringKeys.EN_FALLBACK_PROBE to "English Fallback Probe"
    )

    fun resolve(key: String, locale: BarnLocale): ResolvedBarnText = when (locale) {
        BarnLocale.GU -> {
            val gu = guStrings[key]
            if (gu != null) {
                ResolvedBarnText(gu, isEnglishFallback = false)
            } else {
                val hi = hiStrings[key]
                if (hi != null) {
                    ResolvedBarnText(hi, isEnglishFallback = false)
                } else {
                    ResolvedBarnText(enStrings[key] ?: key, isEnglishFallback = true)
                }
            }
        }
        BarnLocale.HI -> {
            val hi = hiStrings[key]
            if (hi != null) {
                ResolvedBarnText(hi, isEnglishFallback = false)
            } else {
                ResolvedBarnText(enStrings[key] ?: key, isEnglishFallback = true)
            }
        }
        BarnLocale.EN -> ResolvedBarnText(enStrings[key] ?: key, isEnglishFallback = false)
    }
}

val LocalBarnLocale = staticCompositionLocalOf { BarnLocale.GU }

@Composable
fun BarnLocalizationProvider(
    locale: BarnLocale,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalBarnLocale provides locale) {
        content()
    }
}

@Composable
fun BarnText(
    textKey: String,
    modifier: Modifier = Modifier,
    style: TextStyle = BarnTypography.body,
    color: Color = LocalBarnColors.current.primaryText,
    maxLines: Int = 2,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    val locale = LocalBarnLocale.current
    val resolved = BarnStrings.resolve(textKey, locale)
    val colors = LocalBarnColors.current

    if (!resolved.isEnglishFallback) {
        Text(
            text = resolved.text,
            modifier = modifier,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow
        )
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = resolved.text,
                style = style,
                color = color,
                maxLines = maxLines,
                overflow = overflow,
                modifier = Modifier.weight(1f, fill = false)
            )
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = colors.cardSurface,
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier.testTag(BarnTestTags.EN_BADGE)
            ) {
                Text(
                    text = "EN",
                    style = BarnTypography.label.copy(
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.primaryText,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}
