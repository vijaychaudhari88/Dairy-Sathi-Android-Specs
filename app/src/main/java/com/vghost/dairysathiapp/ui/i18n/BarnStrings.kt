package com.vghost.dairysathiapp.ui.i18n

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.ui.chrome.BarnTestTags
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import com.vghost.dairysathiapp.ui.theme.LocalBarnTypography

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
    const val ONBOARDING_LANGUAGE_TITLE = "onboarding_language_title"
    const val ONBOARDING_IDENTITY_TITLE = "onboarding_identity_title"
    const val ONBOARDING_LAUNCH_TITLE = "onboarding_launch_title"
    const val ONBOARDING_CONTINUE = "onboarding_continue"
    const val ONBOARDING_BACK = "onboarding_back"
    const val ONBOARDING_OWNER_NAME = "onboarding_owner_name"
    const val ONBOARDING_FARM_NAME = "onboarding_farm_name"
    const val ONBOARDING_VILLAGE = "onboarding_village"
    const val ONBOARDING_COOP_NAME = "onboarding_coop_name"
    const val ONBOARDING_ADD_FIRST_ANIMAL = "onboarding_add_first_animal"
    const val ONBOARDING_RESTORE_BACKUP = "onboarding_restore_backup"
    const val ONBOARDING_SPOTLIGHT = "onboarding_spotlight"
    const val SPOTLIGHT_NEXT = "spotlight_next"
    const val SPOTLIGHT_DONE = "spotlight_done"
    const val APPLOCK_TITLE = "applock_title"
    const val APPLOCK_BIOMETRIC = "applock_biometric"
    const val APPLOCK_CLEAR = "applock_clear"
    const val APPLOCK_WRONG_PIN = "applock_wrong_pin"
    const val APPLOCK_LOCKED_OUT = "applock_locked_out"
    const val FORM_MODE_QUICK = "form_mode_quick"
    const val FORM_MODE_DETAILED = "form_mode_detailed"
    const val FORM_RESUME_DRAFT = "form_resume_draft"
    const val FORM_DISCARD_DRAFT = "form_discard_draft"
    const val FORM_NAME = "form_name"
    const val FORM_TAG = "form_tag"
    const val FORM_SPECIES = "form_species"
    const val FORM_BREED = "form_breed"
    const val FORM_SEX = "form_sex"
    const val FORM_AGE_MODE = "form_age_mode"
    const val FORM_LINEAGE = "form_lineage"
    const val FORM_SHED = "form_shed"
    const val FORM_ACQUISITION = "form_acquisition"
    const val FORM_REPRO_STATUS = "form_repro_status"
    const val FORM_HEALTH_SAFETY = "form_health_safety"
    const val FORM_QUARANTINED = "form_quarantined"
    const val FORM_NOTES = "form_notes"
    const val FORM_SAVE = "form_save"
    const val FORM_RESTORE_FROM_TRASH = "form_restore_from_trash"
    const val FORM_MOTHER_ID = "form_mother_id"
    const val FORM_FATHER_ID = "form_father_id"
    const val AGE_MODE_ACTUAL = "age_mode_actual"
    const val AGE_MODE_GROUP = "age_mode_group"
    const val AGE_MODE_LACTATION = "age_mode_lactation"
    const val AGE_GROUP_CALF = "age_group_calf"
    const val AGE_GROUP_HEIFER = "age_group_heifer"
    const val AGE_GROUP_ADULT = "age_group_adult"
    const val AGE_GROUP_SENIOR = "age_group_senior"
    const val ACQ_BORN = "acq_born"
    const val ACQ_PURCHASED = "acq_purchased"
    const val REPRO_STATUS_IN_HEAT = "repro_status_in_heat"
    const val REPRO_STATUS_BRED_AI = "repro_status_bred_ai"
    const val REPRO_STATUS_PREGNANT = "repro_status_pregnant"
    const val REPRO_STATUS_DRY = "repro_status_dry"
    const val REPRO_STATUS_MILKING = "repro_status_milking"
    const val REPRO_STATUS_OPEN = "repro_status_open"
    const val REPRO_STATUS_BARREN = "repro_status_barren"
    const val BREED_GIR = "breed_gir"
    const val BREED_KANKREJ = "breed_kankrej"
    const val BREED_SAHIWAL = "breed_sahiwal"
    const val BREED_RED_SINDHI = "breed_red_sindhi"
    const val BREED_CROSSBRED_HF = "breed_crossbred_hf"
    const val BREED_CROSSBRED_JERSEY = "breed_crossbred_jersey"
    const val BREED_MURRAH = "breed_murrah"
    const val BREED_MEHSANA = "breed_mehsana"
    const val BREED_JAFFARABADI = "breed_jaffarabadi"
    const val BREED_SURTI = "breed_surti"
    const val BREED_BANNI = "breed_banni"
    const val BREED_NON_DESCRIPT = "breed_non_descript"
    const val SPECIES_COW = "species_cow"
    const val SPECIES_BUFFALO = "species_buffalo"
    const val SEX_FEMALE = "sex_female"
    const val SEX_MALE = "sex_male"
    const val SEARCH_HINT = "search_hint"
    const val SEARCH_NO_RESULTS = "search_no_results"
    const val LIST_TAB_ALL = "list_tab_all"
    const val LIST_TAB_MILKING = "list_tab_milking"
    const val LIST_TAB_DRY_PREGNANT = "list_tab_dry_pregnant"
    const val LIST_TAB_CALVES = "list_tab_calves"
    const val LIST_TAB_ARCHIVED = "list_tab_archived"
    const val LIST_EMPTY = "list_empty"
    const val LIST_STAT_TOTAL = "list_stat_total"
    const val LIST_STAT_ACTIVE = "list_stat_active"
    const val LIST_STAT_ALERTS = "list_stat_alerts"
    const val LIST_FILTER_PREGNANT = "list_filter_pregnant"
    const val LIST_FILTER_ALERTS = "list_filter_alerts"
    const val LIST_BULK_SELECT = "list_bulk_select"
    const val LIST_BULK_SELECTED = "list_bulk_selected"
    const val LIST_BULK_SELECT_ALL = "list_bulk_select_all"
    const val LIST_BULK_CLEAR = "list_bulk_clear"
    const val LIST_BULK_VACCINATE = "list_bulk_vaccinate"
    const val LIST_BULK_DEWORM = "list_bulk_deworm"
    const val LIST_EMPTY_ADD_FIRST = "list_empty_add_first"
    const val SEARCH_VOICE_SLICE6_STUB = "search_voice_slice6_stub"
    const val SEARCH_QR_SLICE6_STUB = "search_qr_slice6_stub"
    const val TRASH_EMPTY = "trash_empty"
    const val TRASH_RESTORE = "trash_restore"
    const val TRASH_DELETE_FOREVER = "trash_delete_forever"
    const val TRASH_CONFIRM_DELETE = "trash_confirm_delete"
    const val HOME_CENSUS_TITLE = "home_census_title"
    const val HOME_KPI_TOTAL_ACTIVE = "home_kpi_total_active"
    const val HOME_KPI_COWS = "home_kpi_cows"
    const val HOME_KPI_BUFFALOES = "home_kpi_buffaloes"
    const val HOME_KPI_FEMALES = "home_kpi_females"
    const val HOME_KPI_MALES = "home_kpi_males"
    const val HOME_KPI_DEHORNING = "home_kpi_dehorning"
    const val HOME_REPRO_TITLE = "home_repro_title"
    const val HOME_KPI_MILKING = "home_kpi_milking"
    const val HOME_ALERTS_TITLE = "home_alerts_title"
    const val HOME_ALERTS_EMPTY = "home_alerts_empty"
    const val HOME_ACTIVITIES_TITLE = "home_activities_title"
    const val HOME_ACTIVITIES_EMPTY = "home_activities_empty"
    const val HOME_EMPTY_ADD_FIRST = "home_empty_add_first"
    const val ALERT_MODAL_CLOSE = "alert_modal_close"
    const val ALERT_MODAL_QUICK_ACTION = "alert_modal_quick_action"
    const val ALERT_MODAL_SNOOZE_1D = "alert_modal_snooze_1d"
    const val ALERT_MODAL_SNOOZE_3D = "alert_modal_snooze_3d"
    const val ALERT_MODAL_SNOOZE_7D = "alert_modal_snooze_7d"
    const val ALERT_MODAL_DISMISS = "alert_modal_dismiss"
    const val ALERT_MODAL_LOCKED_REASON = "alert_modal_locked_reason"
    const val SNACKBAR_UNDO = "snackbar_undo"
    const val SNACKBAR_INFO_SAVED = "snackbar_info_saved"
    const val DRAWER_CLOSE = "drawer_close"
    const val DRAWER_LOCK_APP = "drawer_lock_app"
    const val SETTINGS_DASHBOARD_TITLE = "settings_dashboard_title"
    const val PROFILE_QUICK_LOG_HEALTH = "profile_quick_log_health"

    // Slice 2: Heat & AI Forms
    const val HEAT_FORM_TITLE = "heat_form_title"
    const val AI_FORM_TITLE = "ai_form_title"
    const val HEAT_AI_BRED_LABEL = "heat_ai_bred_label"
    const val BREEDING_SELECT_FEMALE = "breeding_select_female"
    const val BREEDING_DATE_TODAY = "breeding_date_today"
    const val BREEDING_DATE_YESTERDAY = "breeding_date_yesterday"
    const val BREEDING_DATE_TWO_DAYS_AGO = "breeding_date_two_days_ago"
    const val BREEDING_FUTURE_DATE_ERROR = "breeding_future_date_error"
    const val HEAT_INTENSITY_LABEL = "heat_intensity_label"
    const val HEAT_INTENSITY_NOT_SPECIFIED = "heat_intensity_not_specified"
    const val HEAT_INTENSITY_VERY_STRONG = "heat_intensity_very_strong"
    const val HEAT_INTENSITY_STRONG = "heat_intensity_strong"
    const val HEAT_INTENSITY_MODERATE = "heat_intensity_moderate"
    const val HEAT_INTENSITY_WEAK = "heat_intensity_weak"
    const val HEAT_INTENSITY_SILENT = "heat_intensity_silent"
    const val HEAT_TIME_PERIOD_LABEL = "heat_time_period_label"
    const val HEAT_PERIOD_MORNING = "heat_period_morning"
    const val HEAT_PERIOD_AFTERNOON = "heat_period_afternoon"
    const val HEAT_PERIOD_EVENING = "heat_period_evening"
    const val HEAT_PERIOD_NIGHT = "heat_period_night"
    const val HEAT_SYMPTOMS_LABEL = "heat_symptoms_label"
    const val HEAT_SYMPTOM_STANDING = "heat_symptom_standing"
    const val HEAT_SYMPTOM_MUCUS = "heat_symptom_mucus"
    const val HEAT_SYMPTOM_VULVA = "heat_symptom_vulva"
    const val HEAT_SYMPTOM_RESTLESS = "heat_symptom_restless"
    const val HEAT_SYMPTOM_REDUCED_MILK = "heat_symptom_reduced_milk"
    const val HEAT_CYCLE_REGULAR = "heat_cycle_regular"
    const val HEAT_CYCLE_SLIGHTLY_IRREGULAR = "heat_cycle_slightly_irregular"
    const val HEAT_CYCLE_IRREGULAR = "heat_cycle_irregular"
    const val HEAT_WMA_FORECAST_LABEL = "heat_wma_forecast_label"
    const val HEAT_AI_WINDOW_TITLE = "heat_ai_window_title"
    const val HEAT_AI_WINDOW_NIGHT_SHIFT = "heat_ai_window_night_shift"
    const val HEAT_CATEGORY_C_TITLE = "heat_category_c_title"
    const val HEAT_CATEGORY_C_BODY = "heat_category_c_body"
    const val HEAT_CATEGORY_C_CONFIRM = "heat_category_c_confirm"
    const val AI_VWP_WARNING = "ai_vwp_warning"
    const val AI_HEAT_REF_LABEL = "ai_heat_ref_label"
    const val AI_DATE_OVER_48H_WARNING = "ai_date_over_48h_warning"
    const val AI_NIGHT_TIME_WARNING = "ai_night_time_warning"
    const val AI_SIRE_TYPE_LABEL = "ai_sire_type_label"
    const val AI_SIRE_REGISTERED = "ai_sire_registered"
    const val AI_SIRE_LOCAL_BULL = "ai_sire_local_bull"
    const val AI_SEMEN_COMPANY = "ai_semen_company"
    const val AI_BULL_NAME = "ai_bull_name"
    const val AI_BULL_TAG = "ai_bull_tag"
    const val AI_BULL_BREED = "ai_bull_breed"
    const val AI_SEMEN_TYPE_LABEL = "ai_semen_type_label"
    const val AI_SEMEN_CONVENTIONAL = "ai_semen_conventional"
    const val AI_SEMEN_SEX_SORTED = "ai_semen_sex_sorted"
    const val AI_TECHNICIAN_LABEL = "ai_technician_label"
    const val AI_COST_RUPEES_LABEL = "ai_cost_rupees_label"
    const val AI_INBREEDING_BLOCK = "ai_inbreeding_block"
    const val AI_PROXY_MODAL_TITLE = "ai_proxy_modal_title"
    const val AI_PROXY_MODAL_BODY = "ai_proxy_modal_body"
    const val AI_PROXY_AUTO_BTN = "ai_proxy_auto_btn"
    const val AI_PROXY_SKIP_BTN = "ai_proxy_skip_btn"
    const val AI_PROXY_MANUAL_BTN = "ai_proxy_manual_btn"
    const val AI_AUTO_FAIL_TITLE = "ai_auto_fail_title"
    const val AI_AUTO_FAIL_BODY = "ai_auto_fail_body"
    const val AI_AUTO_FAIL_CONFIRM = "ai_auto_fail_confirm"
    const val BREEDING_CANCEL = "breeding_cancel"

    // Slice 2: PD & Calving Forms
    const val PD_FORM_TITLE = "pd_form_title"
    const val PD_CHECKUP_BADGE = "pd_checkup_badge"
    const val PD_LINKED_AI_LABEL = "pd_linked_ai_label"
    const val PD_DAYS_POST_AI_LABEL = "pd_days_post_ai_label"
    const val PD_WINDOW_HARD_BLOCK = "pd_window_hard_block"
    const val PD_WINDOW_EARLY_WARN = "pd_window_early_warn"
    const val PD_WINDOW_OPTIMAL = "pd_window_optimal"
    const val PD_WINDOW_LATE_WARN = "pd_window_late_warn"
    const val PD_OVERRIDE_REASON_LABEL = "pd_override_reason_label"
    const val PD_OUTCOME_PREGNANT = "pd_outcome_pregnant"
    const val PD_OUTCOME_NOT_PREGNANT = "pd_outcome_not_pregnant"
    const val PD_OUTCOME_INCONCLUSIVE = "pd_outcome_inconclusive"
    const val PD_ECD_LABEL = "pd_ecd_label"
    const val PD_DRY_DATE_LABEL = "pd_dry_date_label"
    const val CALVING_FORM_TITLE = "calving_form_title"
    const val CALVING_TYPE_LABEL = "calving_type_label"
    const val CALVING_TYPE_NORMAL = "calving_type_normal"
    const val CALVING_TYPE_ASSISTED = "calving_type_assisted"
    const val CALVING_TYPE_C_SECTION = "calving_type_c_section"
    const val CALVING_EASE_LABEL = "calving_ease_label"
    const val CALVING_COMPLICATIONS_LABEL = "calving_complications_label"
    const val CALVING_COMP_PLACENTA = "calving_comp_placenta"
    const val CALVING_COMP_PROLAPSE = "calving_comp_prolapse"
    const val CALVING_COUNT_LABEL = "calving_count_label"
    const val CALVING_COUNT_SINGLE = "calving_count_single"
    const val CALVING_COUNT_TWIN = "calving_count_twin"
    const val CALVING_TWIN_TAG_ERROR = "calving_twin_tag_error"
    const val CALVING_CALF_1 = "calving_calf_1"
    const val CALVING_CALF_2 = "calving_calf_2"
    const val CALVING_CALF_ALIVE = "calving_calf_alive"
    const val CALVING_CALF_STILLBORN = "calving_calf_stillborn"

    // Design System v2: Settings > Language & Display, Theme Switch & Live Preview
    const val SETTINGS_LANGUAGE_DISPLAY_TITLE = "settings_language_display_title"
    const val SETTINGS_THEME_LABEL = "settings_theme_label"
    const val SETTINGS_THEME_SCHEDULE_HINT = "settings_theme_schedule_hint"
    const val THEME_AUTO_SCHEDULE = "theme_auto_schedule"
    const val THEME_SUNLIGHT_FLAT = "theme_sunlight_flat"
    const val THEME_NIGHT_VISION = "theme_night_vision"
    const val THEME_STANDARD = "theme_standard"
    const val THEME_SHORT_AUTO = "theme_short_auto"
    const val THEME_SHORT_SUN = "theme_short_sun"
    const val THEME_SHORT_NIGHT = "theme_short_night"
    const val THEME_SHORT_STD = "theme_short_std"
    const val SETTINGS_LANGUAGE_LABEL = "settings_language_label"
    const val LOCALE_GU = "locale_gu"
    const val LOCALE_HI = "locale_hi"
    const val LOCALE_EN = "locale_en"
    const val SETTINGS_FAB_SIZE_LABEL = "settings_fab_size_label"
    const val FAB_SIZE_NORMAL = "fab_size_normal"
    const val FAB_SIZE_LARGE = "fab_size_large"
    const val SETTINGS_FORM_MODE_LABEL = "settings_form_mode_label"
    const val SETTINGS_PINNED_QUICK_ACTIONS_LABEL = "settings_pinned_quick_actions_label"
    const val SETTINGS_MIN_PINNED_ERROR = "settings_min_pinned_error"
    const val SETTINGS_PREVIEW_TITLE = "settings_preview_title"
    const val SETTINGS_PREVIEW_BADGE_ACTIVE = "settings_preview_badge_active"
    const val SETTINGS_SAVED_DISPLAY = "settings_saved_display"
    const val CALVING_COLOSTRUM_LABEL = "calving_colostrum_label"
    const val CALVING_COLOSTRUM_UNDER_2H = "calving_colostrum_under_2h"
    const val CALVING_COLOSTRUM_NO = "calving_colostrum_no"
    const val CALVING_PLACENTA_LABEL = "calving_placenta_label"
    const val CALVING_ABORTION_ROUTE_WARN = "calving_abortion_route_warn"
}

object BarnStrings {
    private val guStrings = mapOf(
        BarnStringKeys.APP_TITLE to "ડેરી સાથી",
        BarnStringKeys.NAV_HOME to "હોમ",
        BarnStringKeys.NAV_ANIMALS to "પશુઓ",
        BarnStringKeys.NAV_BREEDING_HEALTH to "સંવર્ધન/આરોગ્ય",
        BarnStringKeys.NAV_SETTINGS to "સેટિંગ્સ",
        BarnStringKeys.NAV_TRASH to "આર્કાઇવ / 30-દિવસ કચરાપેટી",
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
        BarnStringKeys.QA_OPEN_TRASH to "30-દિવસ કચરાપેટી",
        BarnStringKeys.REPRO_IN_HEAT to "વેતર",
        BarnStringKeys.REPRO_CALVING to "વિયાણ",
        BarnStringKeys.REPRO_PREGNANT to "ગાભણ",
        BarnStringKeys.REPRO_DRY to "વસૂકેલ",
        BarnStringKeys.REPRO_BRED_AI to "બીજદાન",
        BarnStringKeys.ONBOARDING_LANGUAGE_TITLE to "ભાષા પસંદ કરો",
        BarnStringKeys.ONBOARDING_IDENTITY_TITLE to "ફાર્મની ઓળખ",
        BarnStringKeys.ONBOARDING_LAUNCH_TITLE to "શરૂ કરવા માટે પસંદ કરો",
        BarnStringKeys.ONBOARDING_CONTINUE to "આગળ વધો",
        BarnStringKeys.ONBOARDING_BACK to "પાછા",
        BarnStringKeys.ONBOARDING_OWNER_NAME to "માલિકનું નામ *",
        BarnStringKeys.ONBOARDING_FARM_NAME to "ફાર્મનું નામ (વૈકલ્પિક)",
        BarnStringKeys.ONBOARDING_VILLAGE to "ગામ (વૈકલ્પિક)",
        BarnStringKeys.ONBOARDING_COOP_NAME to "ડેરી / મંડળી (વૈકલ્પિક)",
        BarnStringKeys.ONBOARDING_ADD_FIRST_ANIMAL to "પ્રથમ પશુ ઉમેરો",
        BarnStringKeys.ONBOARDING_RESTORE_BACKUP to "બેકઅપ રિસ્ટોર કરો",
        BarnStringKeys.ONBOARDING_SPOTLIGHT to "4-પગલાની માર્ગદર્શિકા",
        BarnStringKeys.SPOTLIGHT_NEXT to "આગળ",
        BarnStringKeys.SPOTLIGHT_DONE to "પૂર્ણ",
        BarnStringKeys.APPLOCK_TITLE to "પિન દાખલ કરો",
        BarnStringKeys.APPLOCK_BIOMETRIC to "બાયોમેટ્રિક વડે ખોલો",
        BarnStringKeys.APPLOCK_CLEAR to "સાફ કરો",
        BarnStringKeys.APPLOCK_WRONG_PIN to "ખોટો પિન",
        BarnStringKeys.APPLOCK_LOCKED_OUT to "30 સેકન્ડ રાહ જુઓ",
        BarnStringKeys.FORM_MODE_QUICK to "ઝડપી (6 ખાના)",
        BarnStringKeys.FORM_MODE_DETAILED to "વિગતવાર (9 વિભાગ)",
        BarnStringKeys.FORM_RESUME_DRAFT to "ડ્રાફ્ટ ફરી શરૂ કરો",
        BarnStringKeys.FORM_DISCARD_DRAFT to "રદ કરો",
        BarnStringKeys.FORM_NAME to "પશુનું નામ *",
        BarnStringKeys.FORM_TAG to "ટેગ નંબર",
        BarnStringKeys.FORM_SPECIES to "પ્રજાતિ",
        BarnStringKeys.FORM_BREED to "ઓલાદ",
        BarnStringKeys.FORM_SEX to "લિંગ",
        BarnStringKeys.FORM_AGE_MODE to "ઉંમર / વેતર",
        BarnStringKeys.FORM_LINEAGE to "વંશાવળી",
        BarnStringKeys.FORM_SHED to "ગમાણ / શેડ",
        BarnStringKeys.FORM_ACQUISITION to "પ્રાપ્તિ",
        BarnStringKeys.FORM_REPRO_STATUS to "સંવર્ધન સ્થિતિ",
        BarnStringKeys.FORM_HEALTH_SAFETY to "આરોગ્ય અને સુરક્ષા",
        BarnStringKeys.FORM_QUARANTINED to "ક્વોરેન્ટાઇન",
        BarnStringKeys.FORM_NOTES to "નોંધ",
        BarnStringKeys.FORM_SAVE to "પશુ સાચવો",
        BarnStringKeys.FORM_RESTORE_FROM_TRASH to "કચરાપેટીમાંથી પાછું લાવો",
        BarnStringKeys.FORM_MOTHER_ID to "માતા (ડેમ)",
        BarnStringKeys.FORM_FATHER_ID to "પિતા (સાયર)",
        BarnStringKeys.AGE_MODE_ACTUAL to "જન્મ તારીખ",
        BarnStringKeys.AGE_MODE_GROUP to "ઉંમર જૂથ",
        BarnStringKeys.AGE_MODE_LACTATION to "વેતર મુજબ",
        BarnStringKeys.AGE_GROUP_CALF to "વાછરડું",
        BarnStringKeys.AGE_GROUP_HEIFER to "વાછરડી",
        BarnStringKeys.AGE_GROUP_ADULT to "પુખ્ત",
        BarnStringKeys.AGE_GROUP_SENIOR to "વૃદ્ધ",
        BarnStringKeys.ACQ_BORN to "ફાર્મ પર જન્મેલ",
        BarnStringKeys.ACQ_PURCHASED to "ખરીદેલ",
        BarnStringKeys.REPRO_STATUS_IN_HEAT to "વેતરમાં",
        BarnStringKeys.REPRO_STATUS_BRED_AI to "બીજદાન",
        BarnStringKeys.REPRO_STATUS_PREGNANT to "ગાભણ",
        BarnStringKeys.REPRO_STATUS_DRY to "વસૂકેલ",
        BarnStringKeys.REPRO_STATUS_MILKING to "દૂઝણું",
        BarnStringKeys.REPRO_STATUS_OPEN to "ખાલી",
        BarnStringKeys.REPRO_STATUS_BARREN to "બાંઝ",
        BarnStringKeys.BREED_GIR to "ગીર",
        BarnStringKeys.BREED_KANKREJ to "કાંકરેજ",
        BarnStringKeys.BREED_SAHIWAL to "સાહીવાલ",
        BarnStringKeys.BREED_RED_SINDHI to "લાલ સિંધી",
        BarnStringKeys.BREED_CROSSBRED_HF to "એચ.એફ. ક્રોસ",
        BarnStringKeys.BREED_CROSSBRED_JERSEY to "જર્સી ક્રોસ",
        BarnStringKeys.BREED_MURRAH to "મુર્રાહ",
        BarnStringKeys.BREED_MEHSANA to "મહેસાણી",
        BarnStringKeys.BREED_JAFFARABADI to "જાફરાબાદી",
        BarnStringKeys.BREED_SURTI to "સુરતી",
        BarnStringKeys.BREED_BANNI to "બન્ની",
        BarnStringKeys.BREED_NON_DESCRIPT to "દેશી / મિશ્ર",
        BarnStringKeys.SPECIES_COW to "ગાય",
        BarnStringKeys.SPECIES_BUFFALO to "ભેંસ",
        BarnStringKeys.SEX_FEMALE to "માદા",
        BarnStringKeys.SEX_MALE to "નર",
        BarnStringKeys.SEARCH_HINT to "નામ, ટેગ અથવા ઓલાદ શોધો (2+ અક્ષરો)",
        BarnStringKeys.SEARCH_NO_RESULTS to "કોઈ પશુ મળ્યું નથી",
        BarnStringKeys.LIST_TAB_ALL to "બધા સક્રિય",
        BarnStringKeys.LIST_TAB_MILKING to "દૂઝણાં",
        BarnStringKeys.LIST_TAB_DRY_PREGNANT to "વસૂકેલ / ગાભણ",
        BarnStringKeys.LIST_TAB_CALVES to "વાછરડાં",
        BarnStringKeys.LIST_TAB_ARCHIVED to "આર્કાઇવ",
        BarnStringKeys.LIST_EMPTY to "કોઈ પશુ નથી",
        BarnStringKeys.LIST_STAT_TOTAL to "કુલ",
        BarnStringKeys.LIST_STAT_ACTIVE to "સક્રિય ટોળું",
        BarnStringKeys.LIST_STAT_ALERTS to "એલર્ટ",
        BarnStringKeys.LIST_FILTER_PREGNANT to "ગાભણ",
        BarnStringKeys.LIST_FILTER_ALERTS to "એલર્ટ",
        BarnStringKeys.LIST_BULK_SELECT to "પસંદ કરો",
        BarnStringKeys.LIST_BULK_SELECTED to "પસંદ કરેલ",
        BarnStringKeys.LIST_BULK_SELECT_ALL to "બધા પસંદ કરો",
        BarnStringKeys.LIST_BULK_CLEAR to "સાફ કરો",
        BarnStringKeys.LIST_BULK_VACCINATE to "રસીકરણ",
        BarnStringKeys.LIST_BULK_DEWORM to "કૃમિનાશક",
        BarnStringKeys.LIST_EMPTY_ADD_FIRST to "+ પ્રથમ પશુ ઉમેરો",
        BarnStringKeys.SEARCH_VOICE_SLICE6_STUB to "અવાજ શોધ (Slice 6)",
        BarnStringKeys.SEARCH_QR_SLICE6_STUB to "QR સ્કેન (Slice 6)",
        BarnStringKeys.TRASH_EMPTY to "30-દિવસ કચરાપેટી ખાલી છે",
        BarnStringKeys.TRASH_RESTORE to "પાછું લાવો",
        BarnStringKeys.TRASH_DELETE_FOREVER to "હંમેશા માટે કાઢી નાખો",
        BarnStringKeys.TRASH_CONFIRM_DELETE to "DELETE અથવા ટેગ લખો",
        BarnStringKeys.HOME_CENSUS_TITLE to "પશુ ગણતરી",
        BarnStringKeys.HOME_KPI_TOTAL_ACTIVE to "કુલ સક્રિય",
        BarnStringKeys.HOME_KPI_COWS to "ગાયો",
        BarnStringKeys.HOME_KPI_BUFFALOES to "ભેંસો",
        BarnStringKeys.HOME_KPI_FEMALES to "માદા",
        BarnStringKeys.HOME_KPI_MALES to "નર",
        BarnStringKeys.HOME_KPI_DEHORNING to "<30દિ શિંગડા",
        BarnStringKeys.HOME_REPRO_TITLE to "પ્રજનન સ્થિતિ (માદા)",
        BarnStringKeys.HOME_KPI_MILKING to "દૂધ આપતી",
        BarnStringKeys.HOME_ALERTS_TITLE to "મુખ્ય ચેતવણીઓ",
        BarnStringKeys.HOME_ALERTS_EMPTY to "કોઈ સક્રિય ચેતવણી નથી",
        BarnStringKeys.HOME_ACTIVITIES_TITLE to "તાજેતરની પ્રવૃત્તિઓ",
        BarnStringKeys.HOME_ACTIVITIES_EMPTY to "હજુ કોઈ પ્રવૃત્તિ નથી",
        BarnStringKeys.HOME_EMPTY_ADD_FIRST to "+ પ્રથમ પશુ ઉમેરો",
        BarnStringKeys.ALERT_MODAL_CLOSE to "બંધ કરો",
        BarnStringKeys.ALERT_MODAL_QUICK_ACTION to "તાત્કાલિક પગલું લો",
        BarnStringKeys.ALERT_MODAL_SNOOZE_1D to "1 દિવસ સ્થગિત",
        BarnStringKeys.ALERT_MODAL_SNOOZE_3D to "3 દિવસ સ્થગિત",
        BarnStringKeys.ALERT_MODAL_SNOOZE_7D to "7 દિવસ સ્થગિત",
        BarnStringKeys.ALERT_MODAL_DISMISS to "ચેતવણી દૂર કરો",
        BarnStringKeys.ALERT_MODAL_LOCKED_REASON to "આ ચેતવણી સુરક્ષા માટે ફરજિયાત છે અને કાયમી દૂર કરી શકાતી નથી.",
        BarnStringKeys.SNACKBAR_UNDO to "પાછું લાવો",
        BarnStringKeys.SNACKBAR_INFO_SAVED to "માહિતી સચવાઈ ગઈ",
        BarnStringKeys.DRAWER_CLOSE to "મેનૂ બંધ કરો",
        BarnStringKeys.DRAWER_LOCK_APP to "એપ લોક કરો",
        BarnStringKeys.SETTINGS_DASHBOARD_TITLE to "ડેશબોર્ડ ગોઠવણી",
        BarnStringKeys.PROFILE_QUICK_LOG_HEALTH to "ઝડપી આરોગ્ય નોંધ",
        BarnStringKeys.HEAT_FORM_TITLE to "વેતર નોંધો",
        BarnStringKeys.AI_FORM_TITLE to "કૃત્રિમ બીજદાન નોંધો",
        BarnStringKeys.HEAT_AI_BRED_LABEL to "બીજદાન",
        BarnStringKeys.BREEDING_SELECT_FEMALE to "માદા પશુ પસંદ કરો",
        BarnStringKeys.BREEDING_DATE_TODAY to "આજે",
        BarnStringKeys.BREEDING_DATE_YESTERDAY to "ગઈકાલે",
        BarnStringKeys.BREEDING_DATE_TWO_DAYS_AGO to "2 દિવસ પહેલા",
        BarnStringKeys.BREEDING_FUTURE_DATE_ERROR to "ભવિષ્યની તારીખ માન્ય નથી",
        BarnStringKeys.HEAT_INTENSITY_LABEL to "વેતરની તીવ્રતા",
        BarnStringKeys.HEAT_INTENSITY_NOT_SPECIFIED to "દર્શાવેલ નથી",
        BarnStringKeys.HEAT_INTENSITY_VERY_STRONG to "ખૂબ તીવ્ર",
        BarnStringKeys.HEAT_INTENSITY_STRONG to "તીવ્ર",
        BarnStringKeys.HEAT_INTENSITY_MODERATE to "મધ્યમ",
        BarnStringKeys.HEAT_INTENSITY_WEAK to "નબળું",
        BarnStringKeys.HEAT_INTENSITY_SILENT to "મૌન વેતર",
        BarnStringKeys.HEAT_TIME_PERIOD_LABEL to "સમયગાળો",
        BarnStringKeys.HEAT_PERIOD_MORNING to "સવાર",
        BarnStringKeys.HEAT_PERIOD_AFTERNOON to "બપોર",
        BarnStringKeys.HEAT_PERIOD_EVENING to "સાંજ",
        BarnStringKeys.HEAT_PERIOD_NIGHT to "રાત",
        BarnStringKeys.HEAT_SYMPTOMS_LABEL to "વેતરના લક્ષણો",
        BarnStringKeys.HEAT_SYMPTOM_STANDING to "સ્થિર ઉભું રહેવું",
        BarnStringKeys.HEAT_SYMPTOM_MUCUS to "ચીકણો સ્ત્રાવ",
        BarnStringKeys.HEAT_SYMPTOM_VULVA to "સોજો",
        BarnStringKeys.HEAT_SYMPTOM_RESTLESS to "બેચેની",
        BarnStringKeys.HEAT_SYMPTOM_REDUCED_MILK to "દૂધમાં ઘટાડો",
        BarnStringKeys.HEAT_CYCLE_REGULAR to "નિયમિત ચક્ર",
        BarnStringKeys.HEAT_CYCLE_SLIGHTLY_IRREGULAR to "થોડું અનિયમિત",
        BarnStringKeys.HEAT_CYCLE_IRREGULAR to "અનિયમિત ચક્ર",
        BarnStringKeys.HEAT_WMA_FORECAST_LABEL to "આગામી વેતર અંદાજ",
        BarnStringKeys.HEAT_AI_WINDOW_TITLE to "શ્રેષ્ઠ બીજદાન સમય",
        BarnStringKeys.HEAT_AI_WINDOW_NIGHT_SHIFT to "રાત્રિ સમય: સવારે 06:00–07:00 વાગ્યે ખસેડાયેલ",
        BarnStringKeys.HEAT_CATEGORY_C_TITLE to "પશુ ગાભણ / બાંઝ છે",
        BarnStringKeys.HEAT_CATEGORY_C_BODY to "શું તમે પશુને ખાલી સ્થિતિમાં બદલીને વેતર નોંધવા માંગો છો?",
        BarnStringKeys.HEAT_CATEGORY_C_CONFIRM to "હા, વેતર નોંધો",
        BarnStringKeys.AI_VWP_WARNING to "ચેતવણી: વિયાણને 45 દિવસથી ઓછા થયા છે (VWP)",
        BarnStringKeys.AI_HEAT_REF_LABEL to "વેતર સંદર્ભ",
        BarnStringKeys.AI_DATE_OVER_48H_WARNING to "ચેતવણી: વેતર પછી 48 કલાકથી વધુ સમય",
        BarnStringKeys.AI_NIGHT_TIME_WARNING to "રાત્રિ બીજદાન સમય (19:00–07:00)",
        BarnStringKeys.AI_SIRE_TYPE_LABEL to "નર / સીમેન પ્રકાર",
        BarnStringKeys.AI_SIRE_REGISTERED to "નોંધાયેલ સીમેન",
        BarnStringKeys.AI_SIRE_LOCAL_BULL to "સ્થાનિક આખલો",
        BarnStringKeys.AI_SEMEN_COMPANY to "સીમેન કંપની",
        BarnStringKeys.AI_BULL_NAME to "આખલાનું નામ",
        BarnStringKeys.AI_BULL_TAG to "આખલાનો ટેગ / સ્ટ્રો બેચ",
        BarnStringKeys.AI_BULL_BREED to "આખલાની ઓલાદ",
        BarnStringKeys.AI_SEMEN_TYPE_LABEL to "સીમેન પ્રકાર",
        BarnStringKeys.AI_SEMEN_CONVENTIONAL to "સામાન્ય",
        BarnStringKeys.AI_SEMEN_SEX_SORTED to "સેક્સ-સોર્ટેડ",
        BarnStringKeys.AI_TECHNICIAN_LABEL to "ટેકનિશિયન",
        BarnStringKeys.AI_COST_RUPEES_LABEL to "ખર્ચ (₹)",
        BarnStringKeys.AI_INBREEDING_BLOCK to "સગોત્ર પ્રજનન પ્રતિબંધ: પસંદ કરેલ નર પશુનો પિતા છે",
        BarnStringKeys.AI_PROXY_MODAL_TITLE to "છેલ્લા 48 કલાકમાં વેતર નથી",
        BarnStringKeys.AI_PROXY_MODAL_BODY to "આ બીજદાન માટે પ્રોક્સી વેતર ઉમેરવો છે?",
        BarnStringKeys.AI_PROXY_AUTO_BTN to "આપોઆપ પ્રોક્સી વેતર બનાવો",
        BarnStringKeys.AI_PROXY_SKIP_BTN to "છોડો / માત્ર બીજદાન સાચવો",
        BarnStringKeys.AI_PROXY_MANUAL_BTN to "જાતે વેતર નોંધો",
        BarnStringKeys.AI_AUTO_FAIL_TITLE to "અગાઉનું બીજદાન નિષ્ફળ ગણવું?",
        BarnStringKeys.AI_AUTO_FAIL_BODY to "અગાઉના બાકી બીજદાનને નિષ્ફળ ગણીને નવું બીજદાન નોંધો.",
        BarnStringKeys.AI_AUTO_FAIL_CONFIRM to "ખાતરી કરો અને સાચવો",
        BarnStringKeys.BREEDING_CANCEL to "રદ કરો",
        BarnStringKeys.PD_FORM_TITLE to "ગર્ભ પરીક્ષણ (PD)",
        BarnStringKeys.PD_CHECKUP_BADGE to "ચેકઅપ",
        BarnStringKeys.PD_LINKED_AI_LABEL to "જોડાયેલ બીજદાન",
        BarnStringKeys.PD_DAYS_POST_AI_LABEL to "બીજદાન પછીના દિવસો",
        BarnStringKeys.PD_WINDOW_HARD_BLOCK to "21 દિવસ પહેલાં PD માન્ય નથી",
        BarnStringKeys.PD_WINDOW_EARLY_WARN to "વહેલું પરીક્ષણ (21–59 દિવસ): કારણ જરૂરી",
        BarnStringKeys.PD_WINDOW_OPTIMAL to "શ્રેષ્ઠ PD સમય (60–90 દિવસ)",
        BarnStringKeys.PD_WINDOW_LATE_WARN to "મોડું પરીક્ષણ (>90 દિવસ)",
        BarnStringKeys.PD_OVERRIDE_REASON_LABEL to "ઓવરરાઇડ કારણ",
        BarnStringKeys.PD_OUTCOME_PREGNANT to "ગાભણ",
        BarnStringKeys.PD_OUTCOME_NOT_PREGNANT to "ખાલી",
        BarnStringKeys.PD_OUTCOME_INCONCLUSIVE to "અસ્પષ્ટ",
        BarnStringKeys.PD_ECD_LABEL to "અંદાજિત વિયાણ તારીખ",
        BarnStringKeys.PD_DRY_DATE_LABEL to "વસૂકવાની તારીખ",
        BarnStringKeys.CALVING_FORM_TITLE to "વિયાણ નોંધો",
        BarnStringKeys.CALVING_TYPE_LABEL to "વિયાણ પ્રકાર",
        BarnStringKeys.CALVING_TYPE_NORMAL to "સામાન્ય",
        BarnStringKeys.CALVING_TYPE_ASSISTED to "મદદથી",
        BarnStringKeys.CALVING_TYPE_C_SECTION to "સિઝેરિયન",
        BarnStringKeys.CALVING_EASE_LABEL to "વિયાણ સરળતા (1–5)",
        BarnStringKeys.CALVING_COMPLICATIONS_LABEL to "વિયાણની ગૂંચવણો",
        BarnStringKeys.CALVING_COMP_PLACENTA to "જેર અટકવી",
        BarnStringKeys.CALVING_COMP_PROLAPSE to "ગર્ભાશય બહાર આવવું",
        BarnStringKeys.CALVING_COUNT_LABEL to "બચ્ચાંની સંખ્યા",
        BarnStringKeys.CALVING_COUNT_SINGLE to "એક",
        BarnStringKeys.CALVING_COUNT_TWIN to "જોડિયાં",
        BarnStringKeys.CALVING_TWIN_TAG_ERROR to "જોડિયાં બચ્ચાંના ટેગ અલગ હોવા જરૂરી છે",
        BarnStringKeys.CALVING_CALF_1 to "બચ્ચું 1",
        BarnStringKeys.CALVING_CALF_2 to "બચ્ચું 2",
        BarnStringKeys.CALVING_CALF_ALIVE to "જીવંત",
        BarnStringKeys.CALVING_CALF_STILLBORN to "મરેલું બચ્ચું",
        BarnStringKeys.CALVING_COLOSTRUM_LABEL to "ખીર",
        BarnStringKeys.CALVING_COLOSTRUM_UNDER_2H to "<2 કલાક",
        BarnStringKeys.CALVING_COLOSTRUM_NO to "નહીં",
        BarnStringKeys.CALVING_PLACENTA_LABEL to "જેર પડી?",
        BarnStringKeys.CALVING_ABORTION_ROUTE_WARN to "ગર્ભપાત તરીકે નોંધાશે",
        BarnStringKeys.SETTINGS_LANGUAGE_DISPLAY_TITLE to "ભાષા અને દેખાવ",
        BarnStringKeys.SETTINGS_THEME_LABEL to "થીમ",
        BarnStringKeys.SETTINGS_THEME_SCHEDULE_HINT to "ઓટો: 04:00–05:59 રાત્રિ · 06:00–19:59 તડકો · 20:00–03:59 સામાન્ય",
        BarnStringKeys.THEME_AUTO_SCHEDULE to "ઓટો (સમય)",
        BarnStringKeys.THEME_SUNLIGHT_FLAT to "તડકો",
        BarnStringKeys.THEME_NIGHT_VISION to "રાત્રિ દૃષ્ટિ",
        BarnStringKeys.THEME_STANDARD to "સામાન્ય",
        BarnStringKeys.THEME_SHORT_AUTO to "ઓટો",
        BarnStringKeys.THEME_SHORT_SUN to "તડકો",
        BarnStringKeys.THEME_SHORT_NIGHT to "રાત્રિ",
        BarnStringKeys.THEME_SHORT_STD to "સામાન્ય",
        BarnStringKeys.SETTINGS_LANGUAGE_LABEL to "ભાષા",
        BarnStringKeys.LOCALE_GU to "ગુજરાતી",
        BarnStringKeys.LOCALE_HI to "हिन्दी",
        BarnStringKeys.LOCALE_EN to "English",
        BarnStringKeys.SETTINGS_FAB_SIZE_LABEL to "+ બટનનું માપ",
        BarnStringKeys.FAB_SIZE_NORMAL to "સામાન્ય (56.dp)",
        BarnStringKeys.FAB_SIZE_LARGE to "મોટું (64.dp)",
        BarnStringKeys.SETTINGS_FORM_MODE_LABEL to "ફોર્મ પ્રકાર",
        BarnStringKeys.SETTINGS_PINNED_QUICK_ACTIONS_LABEL to "પિન કરેલ ઝડપી ક્રિયાઓ (ઓછામાં ઓછી 3)",
        BarnStringKeys.SETTINGS_MIN_PINNED_ERROR to "ઓછામાં ઓછી 3 ઝડપી ક્રિયાઓ પિન રહેવી જરૂરી છે",
        BarnStringKeys.SETTINGS_PREVIEW_TITLE to "લાઇવ પ્રીવ્યૂ",
        BarnStringKeys.SETTINGS_PREVIEW_BADGE_ACTIVE to "સક્રિય",
        BarnStringKeys.SETTINGS_SAVED_DISPLAY to "સેટિંગ સાચવાયું"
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
        BarnStringKeys.REPRO_BRED_AI to "एआई",
        BarnStringKeys.ONBOARDING_LANGUAGE_TITLE to "भाषा चुनें",
        BarnStringKeys.ONBOARDING_IDENTITY_TITLE to "फ़ार्म की पहचान",
        BarnStringKeys.ONBOARDING_LAUNCH_TITLE to "शुरू करने के लिए चुनें",
        BarnStringKeys.ONBOARDING_CONTINUE to "आगे बढ़ें",
        BarnStringKeys.ONBOARDING_BACK to "वापस",
        BarnStringKeys.ONBOARDING_OWNER_NAME to "मालिक का नाम *",
        BarnStringKeys.ONBOARDING_FARM_NAME to "फ़ार्म का नाम (वैकल्पिक)",
        BarnStringKeys.ONBOARDING_VILLAGE to "गाँव (वैकल्पिक)",
        BarnStringKeys.ONBOARDING_COOP_NAME to "डेयरी / समिति (वैकल्पिक)",
        BarnStringKeys.ONBOARDING_ADD_FIRST_ANIMAL to "पहला पशु जोड़ें",
        BarnStringKeys.ONBOARDING_RESTORE_BACKUP to "बैकअप रीस्टोर करें",
        BarnStringKeys.ONBOARDING_SPOTLIGHT to "4-चरण गाइड देखें",
        BarnStringKeys.SPOTLIGHT_NEXT to "आगे",
        BarnStringKeys.SPOTLIGHT_DONE to "पूर्ण",
        BarnStringKeys.APPLOCK_TITLE to "पिन दर्ज करें",
        BarnStringKeys.APPLOCK_BIOMETRIC to "बायोमेट्रिक से खोलें",
        BarnStringKeys.APPLOCK_CLEAR to "साफ़ करें",
        BarnStringKeys.APPLOCK_WRONG_PIN to "गलत पिन",
        BarnStringKeys.APPLOCK_LOCKED_OUT to "30 सेकंड प्रतीक्षा करें",
        BarnStringKeys.FORM_MODE_QUICK to "त्वरित (6 फ़ील्ड)",
        BarnStringKeys.FORM_MODE_DETAILED to "विस्तृत (9 अनुभाग)",
        BarnStringKeys.FORM_RESUME_DRAFT to "ड्राफ्ट पुनः शुरू करें",
        BarnStringKeys.FORM_DISCARD_DRAFT to "हटाएँ",
        BarnStringKeys.FORM_NAME to "पशु का नाम *",
        BarnStringKeys.FORM_TAG to "टैग नंबर",
        BarnStringKeys.FORM_SPECIES to "प्रजाति",
        BarnStringKeys.FORM_BREED to "नस्ल",
        BarnStringKeys.FORM_SEX to "लिंग",
        BarnStringKeys.FORM_AGE_MODE to "उम्र / ब्यात",
        BarnStringKeys.FORM_LINEAGE to "वंशावली",
        BarnStringKeys.FORM_SHED to "शेड / बाड़ा",
        BarnStringKeys.FORM_ACQUISITION to "प्राप्ति",
        BarnStringKeys.FORM_REPRO_STATUS to "प्रजनन स्थिति",
        BarnStringKeys.FORM_HEALTH_SAFETY to "स्वास्थ्य और सुरक्षा",
        BarnStringKeys.FORM_QUARANTINED to "क्वारंटाइन",
        BarnStringKeys.FORM_NOTES to "टिप्पणी",
        BarnStringKeys.FORM_SAVE to "पशु सहेजें",
        BarnStringKeys.FORM_RESTORE_FROM_TRASH to "ट्रैश से पुनर्स्थापित करें",
        BarnStringKeys.FORM_MOTHER_ID to "माता (डैम)",
        BarnStringKeys.FORM_FATHER_ID to "पिता (सायर)",
        BarnStringKeys.AGE_MODE_ACTUAL to "जन्म तिथि",
        BarnStringKeys.AGE_MODE_GROUP to "उम्र समूह",
        BarnStringKeys.AGE_MODE_LACTATION to "ब्यात अनुसार",
        BarnStringKeys.AGE_GROUP_CALF to "बछड़ा",
        BarnStringKeys.AGE_GROUP_HEIFER to "बछिया",
        BarnStringKeys.AGE_GROUP_ADULT to "वयस्क",
        BarnStringKeys.AGE_GROUP_SENIOR to "वृद्ध",
        BarnStringKeys.ACQ_BORN to "फ़ार्म पर जन्मा",
        BarnStringKeys.ACQ_PURCHASED to "खरीदा गया",
        BarnStringKeys.REPRO_STATUS_IN_HEAT to "हीट में",
        BarnStringKeys.REPRO_STATUS_BRED_AI to "बीजदान (AI)",
        BarnStringKeys.REPRO_STATUS_PREGNANT to "गाभिन",
        BarnStringKeys.REPRO_STATUS_DRY to "सूखा",
        BarnStringKeys.REPRO_STATUS_MILKING to "दुधारू",
        BarnStringKeys.REPRO_STATUS_OPEN to "खुली",
        BarnStringKeys.REPRO_STATUS_BARREN to "बांझ",
        BarnStringKeys.BREED_GIR to "गीर",
        BarnStringKeys.BREED_KANKREJ to "कांकरेज",
        BarnStringKeys.BREED_SAHIWAL to "साहीवाल",
        BarnStringKeys.BREED_RED_SINDHI to "लाल सिंधी",
        BarnStringKeys.BREED_CROSSBRED_HF to "एच.एफ. क्रॉस",
        BarnStringKeys.BREED_CROSSBRED_JERSEY to "जर्सी क्रॉस",
        BarnStringKeys.BREED_MURRAH to "मुर्राह",
        BarnStringKeys.BREED_MEHSANA to "मेहसाणी",
        BarnStringKeys.BREED_JAFFARABADI to "जाफराबादी",
        BarnStringKeys.BREED_SURTI to "सूरती",
        BarnStringKeys.BREED_BANNI to "बन्नी",
        BarnStringKeys.BREED_NON_DESCRIPT to "देसी / मिश्रित",
        BarnStringKeys.SPECIES_COW to "गाय",
        BarnStringKeys.SPECIES_BUFFALO to "भैंस",
        BarnStringKeys.SEX_FEMALE to "मादा",
        BarnStringKeys.SEX_MALE to "नर",
        BarnStringKeys.SEARCH_HINT to "नाम, टैग या नस्ल खोजें (2+ अक्षर)",
        BarnStringKeys.SEARCH_NO_RESULTS to "कोई पशु नहीं मिला",
        BarnStringKeys.LIST_TAB_ALL to "सभी सक्रिय",
        BarnStringKeys.LIST_TAB_MILKING to "दुधारू",
        BarnStringKeys.LIST_TAB_DRY_PREGNANT to "शुष्क / गाभिन",
        BarnStringKeys.LIST_TAB_CALVES to "बछड़े / युवा",
        BarnStringKeys.LIST_TAB_ARCHIVED to "आर्काइव",
        BarnStringKeys.LIST_EMPTY to "कोई पशु नहीं है",
        BarnStringKeys.LIST_STAT_TOTAL to "कुल",
        BarnStringKeys.LIST_STAT_ACTIVE to "सक्रिय पशु",
        BarnStringKeys.LIST_STAT_ALERTS to "अलर्ट",
        BarnStringKeys.LIST_FILTER_PREGNANT to "गर्भवती",
        BarnStringKeys.LIST_FILTER_ALERTS to "अलर्ट",
        BarnStringKeys.LIST_BULK_SELECT to "चुनें",
        BarnStringKeys.LIST_BULK_SELECTED to "चुने गए",
        BarnStringKeys.LIST_BULK_SELECT_ALL to "सभी चुनें",
        BarnStringKeys.LIST_BULK_CLEAR to "साफ़ करें",
        BarnStringKeys.LIST_BULK_VACCINATE to "टीकाकरण",
        BarnStringKeys.LIST_BULK_DEWORM to "कृमिनाशक",
        BarnStringKeys.LIST_EMPTY_ADD_FIRST to "+ पहला पशु जोड़ें",
        BarnStringKeys.SEARCH_VOICE_SLICE6_STUB to "आवाज़ खोज (Slice 6)",
        BarnStringKeys.SEARCH_QR_SLICE6_STUB to "QR स्कैन (Slice 6)",
        BarnStringKeys.TRASH_EMPTY to "30-दिन ट्रैश खाली है",
        BarnStringKeys.TRASH_RESTORE to "पुनर्स्थापित करें",
        BarnStringKeys.TRASH_DELETE_FOREVER to "हमेशा के लिए हटाएं",
        BarnStringKeys.TRASH_CONFIRM_DELETE to "DELETE या टैग लिखें",
        BarnStringKeys.HOME_CENSUS_TITLE to "पशु गणना",
        BarnStringKeys.HOME_KPI_TOTAL_ACTIVE to "कुल सक्रिय",
        BarnStringKeys.HOME_KPI_COWS to "गायें",
        BarnStringKeys.HOME_KPI_BUFFALOES to "भैंसें",
        BarnStringKeys.HOME_KPI_FEMALES to "मादा",
        BarnStringKeys.HOME_KPI_MALES to "नर",
        BarnStringKeys.HOME_KPI_DEHORNING to "<30दि सींग",
        BarnStringKeys.HOME_REPRO_TITLE to "प्रजनन स्थिति (मादा)",
        BarnStringKeys.HOME_KPI_MILKING to "दुधारू",
        BarnStringKeys.HOME_ALERTS_TITLE to "मुख्य अलर्ट",
        BarnStringKeys.HOME_ALERTS_EMPTY to "कोई सक्रिय अलर्ट नहीं",
        BarnStringKeys.HOME_ACTIVITIES_TITLE to "हाल की गतिविधियां",
        BarnStringKeys.HOME_ACTIVITIES_EMPTY to "अभी कोई गतिविधि नहीं",
        BarnStringKeys.HOME_EMPTY_ADD_FIRST to "+ पहला पशु जोड़ें",
        BarnStringKeys.ALERT_MODAL_CLOSE to "बंद करें",
        BarnStringKeys.ALERT_MODAL_QUICK_ACTION to "त्वरित कार्रवाई",
        BarnStringKeys.ALERT_MODAL_SNOOZE_1D to "1 दिन टालें",
        BarnStringKeys.ALERT_MODAL_SNOOZE_3D to "3 दिन टालें",
        BarnStringKeys.ALERT_MODAL_SNOOZE_7D to "7 दिन टालें",
        BarnStringKeys.ALERT_MODAL_DISMISS to "अलर्ट हटाएं",
        BarnStringKeys.ALERT_MODAL_LOCKED_REASON to "यह अलर्ट सुरक्षा के लिए अनिवार्य है और स्थायी रूप से नहीं हटाया जा सकता।",
        BarnStringKeys.SNACKBAR_UNDO to "पूर्ववत करें",
        BarnStringKeys.SNACKBAR_INFO_SAVED to "जानकारी सहेजी गई",
        BarnStringKeys.DRAWER_CLOSE to "मेनू बंद करें",
        BarnStringKeys.DRAWER_LOCK_APP to "ऐप लॉक करें",
        BarnStringKeys.SETTINGS_DASHBOARD_TITLE to "डैशबोर्ड प्राथमिकताएँ",
        BarnStringKeys.PROFILE_QUICK_LOG_HEALTH to "त्वरित स्वास्थ्य लॉग",
        BarnStringKeys.HEAT_FORM_TITLE to "हीट दर्ज करें",
        BarnStringKeys.AI_FORM_TITLE to "कृत्रिम गर्भाधान दर्ज करें",
        BarnStringKeys.HEAT_AI_BRED_LABEL to "बीजदान",
        BarnStringKeys.BREEDING_SELECT_FEMALE to "मादा पशु चुनें",
        BarnStringKeys.BREEDING_DATE_TODAY to "आज",
        BarnStringKeys.BREEDING_DATE_YESTERDAY to "कल",
        BarnStringKeys.BREEDING_DATE_TWO_DAYS_AGO to "2 दिन पहले",
        BarnStringKeys.BREEDING_FUTURE_DATE_ERROR to "भविष्य की तारीख मान्य नहीं है",
        BarnStringKeys.HEAT_INTENSITY_LABEL to "हीट की तीव्रता",
        BarnStringKeys.HEAT_INTENSITY_NOT_SPECIFIED to "निर्दिष्ट नहीं",
        BarnStringKeys.HEAT_INTENSITY_VERY_STRONG to "बहुत तेज़",
        BarnStringKeys.HEAT_INTENSITY_STRONG to "तेज़",
        BarnStringKeys.HEAT_INTENSITY_MODERATE to "मध्यम",
        BarnStringKeys.HEAT_INTENSITY_WEAK to "कमज़ोर",
        BarnStringKeys.HEAT_INTENSITY_SILENT to "साइलेंट हीट",
        BarnStringKeys.HEAT_TIME_PERIOD_LABEL to "समय अवधि",
        BarnStringKeys.HEAT_PERIOD_MORNING to "सुबह",
        BarnStringKeys.HEAT_PERIOD_AFTERNOON to "दोपहर",
        BarnStringKeys.HEAT_PERIOD_EVENING to "शाम",
        BarnStringKeys.HEAT_PERIOD_NIGHT to "रात",
        BarnStringKeys.HEAT_SYMPTOMS_LABEL to "हीट के लक्षण",
        BarnStringKeys.HEAT_SYMPTOM_STANDING to "स्थिर खड़ा रहना",
        BarnStringKeys.HEAT_SYMPTOM_MUCUS to "चिकना स्राव",
        BarnStringKeys.HEAT_SYMPTOM_VULVA to "सूजन",
        BarnStringKeys.HEAT_SYMPTOM_RESTLESS to "बेचैनी",
        BarnStringKeys.HEAT_SYMPTOM_REDUCED_MILK to "दूध कम होना",
        BarnStringKeys.HEAT_CYCLE_REGULAR to "नियमित चक्र",
        BarnStringKeys.HEAT_CYCLE_SLIGHTLY_IRREGULAR to "थोड़ा अनियमित",
        BarnStringKeys.HEAT_CYCLE_IRREGULAR to "अनियमित चक्र",
        BarnStringKeys.HEAT_WMA_FORECAST_LABEL to "अगली हीट का अनुमान",
        BarnStringKeys.HEAT_AI_WINDOW_TITLE to "सर्वोत्तम एआई समय",
        BarnStringKeys.HEAT_AI_WINDOW_NIGHT_SHIFT to "रात का समय: सुबह 06:00–07:00 पर स्थानांतरित",
        BarnStringKeys.HEAT_CATEGORY_C_TITLE to "पशु गाभिन / बांझ है",
        BarnStringKeys.HEAT_CATEGORY_C_BODY to "क्या आप स्थिति को खाली में बदलकर हीट दर्ज करना चाहते हैं?",
        BarnStringKeys.HEAT_CATEGORY_C_CONFIRM to "हां, हीट दर्ज करें",
        BarnStringKeys.AI_VWP_WARNING to "चेतावनी: ब्याने के 45 दिन से कम (VWP)",
        BarnStringKeys.AI_HEAT_REF_LABEL to "हीट संदर्भ",
        BarnStringKeys.AI_DATE_OVER_48H_WARNING to "चेतावनी: हीट के 48 घंटे से अधिक",
        BarnStringKeys.AI_NIGHT_TIME_WARNING to "रात का एआई समय (19:00–07:00)",
        BarnStringKeys.AI_SIRE_TYPE_LABEL to "नर / सीमन प्रकार",
        BarnStringKeys.AI_SIRE_REGISTERED to "पंजीकृत सीमन",
        BarnStringKeys.AI_SIRE_LOCAL_BULL to "स्थानीय सांड",
        BarnStringKeys.AI_SEMEN_COMPANY to "सीमन कंपनी",
        BarnStringKeys.AI_BULL_NAME to "सांड का नाम",
        BarnStringKeys.AI_BULL_TAG to "सांड टैग / स्ट्रॉ बैच",
        BarnStringKeys.AI_BULL_BREED to "सांड की नस्ल",
        BarnStringKeys.AI_SEMEN_TYPE_LABEL to "सीमन प्रकार",
        BarnStringKeys.AI_SEMEN_CONVENTIONAL to "सामान्य",
        BarnStringKeys.AI_SEMEN_SEX_SORTED to "सेक्स-सॉर्टेड",
        BarnStringKeys.AI_TECHNICIAN_LABEL to "टेक्नीशियन",
        BarnStringKeys.AI_COST_RUPEES_LABEL to "खर्च (₹)",
        BarnStringKeys.AI_INBREEDING_BLOCK to "इनब्रीडिंग रोक: चुना गया सांड इस पशु का पिता है",
        BarnStringKeys.AI_PROXY_MODAL_TITLE to "पिछले 48 घंटों में हीट दर्ज नहीं",
        BarnStringKeys.AI_PROXY_MODAL_BODY to "क्या इस एआई के लिए प्रॉक्सी हीट जोड़ना चाहते हैं?",
        BarnStringKeys.AI_PROXY_AUTO_BTN to "ऑटो प्रॉक्सी हीट बनाएं",
        BarnStringKeys.AI_PROXY_SKIP_BTN to "छोड़ें / केवल एआई सहेजें",
        BarnStringKeys.AI_PROXY_MANUAL_BTN to "मैन्युअल हीट दर्ज करें",
        BarnStringKeys.AI_AUTO_FAIL_TITLE to "पिछला एआई विफल मानें?",
        BarnStringKeys.AI_AUTO_FAIL_BODY to "पिछले लंबित एआई को विफल चिह्नित कर नया एआई सहेजें।",
        BarnStringKeys.AI_AUTO_FAIL_CONFIRM to "पुष्टि करें और सहेजें",
        BarnStringKeys.BREEDING_CANCEL to "रद्द करें",
        BarnStringKeys.PD_FORM_TITLE to "गर्भ जांच (PD)",
        BarnStringKeys.PD_CHECKUP_BADGE to "चेकअप",
        BarnStringKeys.PD_LINKED_AI_LABEL to "जुड़ा हुआ एआई",
        BarnStringKeys.PD_DAYS_POST_AI_LABEL to "एआई के बाद के दिन",
        BarnStringKeys.PD_WINDOW_HARD_BLOCK to "21 दिन से पहले PD मान्य नहीं",
        BarnStringKeys.PD_WINDOW_EARLY_WARN to "जल्दी जांच (21–59 दिन): कारण आवश्यक",
        BarnStringKeys.PD_WINDOW_OPTIMAL to "सर्वोत्तम PD समय (60–90 दिन)",
        BarnStringKeys.PD_WINDOW_LATE_WARN to "देरी से जांच (>90 दिन)",
        BarnStringKeys.PD_OVERRIDE_REASON_LABEL to "ओवरराइड कारण",
        BarnStringKeys.PD_OUTCOME_PREGNANT to "गाभिन",
        BarnStringKeys.PD_OUTCOME_NOT_PREGNANT to "खाली",
        BarnStringKeys.PD_OUTCOME_INCONCLUSIVE to "अनिश्चित",
        BarnStringKeys.PD_ECD_LABEL to "अनुमानित ब्याने की तारीख",
        BarnStringKeys.PD_DRY_DATE_LABEL to "सुखाने की तारीख",
        BarnStringKeys.CALVING_FORM_TITLE to "ब्याना दर्ज करें",
        BarnStringKeys.CALVING_TYPE_LABEL to "ब्याना प्रकार",
        BarnStringKeys.CALVING_TYPE_NORMAL to "सामान्य",
        BarnStringKeys.CALVING_TYPE_ASSISTED to "सहायता से",
        BarnStringKeys.CALVING_TYPE_C_SECTION to "सिजेरियन",
        BarnStringKeys.CALVING_EASE_LABEL to "ब्याना सरलता (1–5)",
        BarnStringKeys.CALVING_COMPLICATIONS_LABEL to "जटिलताएं",
        BarnStringKeys.CALVING_COMP_PLACENTA to "जेर रुकना",
        BarnStringKeys.CALVING_COMP_PROLAPSE to "प्रोलैप्स",
        BarnStringKeys.CALVING_COUNT_LABEL to "बछड़ों की संख्या",
        BarnStringKeys.CALVING_COUNT_SINGLE to "एक",
        BarnStringKeys.CALVING_COUNT_TWIN to "जुड़वां",
        BarnStringKeys.CALVING_TWIN_TAG_ERROR to "जुड़वां बछड़ों के टैग अलग होने चाहिए",
        BarnStringKeys.CALVING_CALF_1 to "बछड़ा 1",
        BarnStringKeys.CALVING_CALF_2 to "बछड़ा 2",
        BarnStringKeys.CALVING_CALF_ALIVE to "जीवित",
        BarnStringKeys.CALVING_CALF_STILLBORN to "मृत जन्म",
        BarnStringKeys.CALVING_COLOSTRUM_LABEL to "खीस",
        BarnStringKeys.CALVING_COLOSTRUM_UNDER_2H to "<2 घंटे",
        BarnStringKeys.CALVING_COLOSTRUM_NO to "नहीं",
        BarnStringKeys.CALVING_PLACENTA_LABEL to "जेर गिरी?",
        BarnStringKeys.CALVING_ABORTION_ROUTE_WARN to "गर्भपात के रूप में दर्ज होगा",
        BarnStringKeys.SETTINGS_LANGUAGE_DISPLAY_TITLE to "भाषा और दिखावट",
        BarnStringKeys.SETTINGS_THEME_LABEL to "थीम",
        BarnStringKeys.SETTINGS_THEME_SCHEDULE_HINT to "ऑटो: 04:00–05:59 रात्रि · 06:00–19:59 धूप · 20:00–03:59 सामान्य",
        BarnStringKeys.THEME_AUTO_SCHEDULE to "ऑटो (समय)",
        BarnStringKeys.THEME_SUNLIGHT_FLAT to "धूप",
        BarnStringKeys.THEME_NIGHT_VISION to "रात्रि दृष्टि",
        BarnStringKeys.THEME_STANDARD to "सामान्य",
        BarnStringKeys.THEME_SHORT_AUTO to "ऑटो",
        BarnStringKeys.THEME_SHORT_SUN to "धूप",
        BarnStringKeys.THEME_SHORT_NIGHT to "रात्रि",
        BarnStringKeys.THEME_SHORT_STD to "सामान्य",
        BarnStringKeys.SETTINGS_LANGUAGE_LABEL to "भाषा",
        BarnStringKeys.LOCALE_GU to "ગુજરાતી",
        BarnStringKeys.LOCALE_HI to "हिन्दी",
        BarnStringKeys.LOCALE_EN to "English",
        BarnStringKeys.SETTINGS_FAB_SIZE_LABEL to "+ बटन आकार",
        BarnStringKeys.FAB_SIZE_NORMAL to "सामान्य (56.dp)",
        BarnStringKeys.FAB_SIZE_LARGE to "बड़ा (64.dp)",
        BarnStringKeys.SETTINGS_FORM_MODE_LABEL to "फ़ॉर्म मोड",
        BarnStringKeys.SETTINGS_PINNED_QUICK_ACTIONS_LABEL to "पिन की गई त्वरित क्रियाएं (कम से कम 3)",
        BarnStringKeys.SETTINGS_MIN_PINNED_ERROR to "कम से कम 3 त्वरित क्रियाएं पिन रहनी चाहिए",
        BarnStringKeys.SETTINGS_PREVIEW_TITLE to "लाइव प्रीव्यू",
        BarnStringKeys.SETTINGS_PREVIEW_BADGE_ACTIVE to "सक्रिय",
        BarnStringKeys.SETTINGS_SAVED_DISPLAY to "सेटिंग सहेजी गई"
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
        BarnStringKeys.EN_FALLBACK_PROBE to "English Fallback Probe",
        BarnStringKeys.ONBOARDING_LANGUAGE_TITLE to "Choose Language",
        BarnStringKeys.ONBOARDING_IDENTITY_TITLE to "Farm Identity",
        BarnStringKeys.ONBOARDING_LAUNCH_TITLE to "Get Started",
        BarnStringKeys.ONBOARDING_CONTINUE to "Continue",
        BarnStringKeys.ONBOARDING_BACK to "Back",
        BarnStringKeys.ONBOARDING_OWNER_NAME to "Owner Name *",
        BarnStringKeys.ONBOARDING_FARM_NAME to "Farm Name (Optional)",
        BarnStringKeys.ONBOARDING_VILLAGE to "Village (Optional)",
        BarnStringKeys.ONBOARDING_COOP_NAME to "Dairy Co-op (Optional)",
        BarnStringKeys.ONBOARDING_ADD_FIRST_ANIMAL to "Add First Animal",
        BarnStringKeys.ONBOARDING_RESTORE_BACKUP to "Restore Backup",
        BarnStringKeys.ONBOARDING_SPOTLIGHT to "4-Step Spotlight Tutorial",
        BarnStringKeys.SPOTLIGHT_NEXT to "Next",
        BarnStringKeys.SPOTLIGHT_DONE to "Done",
        BarnStringKeys.APPLOCK_TITLE to "Enter 4-Digit PIN",
        BarnStringKeys.APPLOCK_BIOMETRIC to "Unlock with Biometric",
        BarnStringKeys.APPLOCK_CLEAR to "Clear",
        BarnStringKeys.APPLOCK_WRONG_PIN to "Incorrect PIN",
        BarnStringKeys.APPLOCK_LOCKED_OUT to "Locked out for 30s",
        BarnStringKeys.FORM_MODE_QUICK to "Quick (6-Field)",
        BarnStringKeys.FORM_MODE_DETAILED to "Detailed (9-Section)",
        BarnStringKeys.FORM_RESUME_DRAFT to "Resume Draft",
        BarnStringKeys.FORM_DISCARD_DRAFT to "Discard",
        BarnStringKeys.FORM_NAME to "Animal Name *",
        BarnStringKeys.FORM_TAG to "Tag Number",
        BarnStringKeys.FORM_SPECIES to "Species",
        BarnStringKeys.FORM_BREED to "Breed",
        BarnStringKeys.FORM_SEX to "Sex",
        BarnStringKeys.FORM_AGE_MODE to "Age / Lactation",
        BarnStringKeys.FORM_LINEAGE to "Lineage",
        BarnStringKeys.FORM_SHED to "Shed",
        BarnStringKeys.FORM_ACQUISITION to "Acquisition",
        BarnStringKeys.FORM_REPRO_STATUS to "Reproductive Baseline",
        BarnStringKeys.FORM_HEALTH_SAFETY to "Health & Safety Flags",
        BarnStringKeys.FORM_QUARANTINED to "Quarantined",
        BarnStringKeys.FORM_NOTES to "Notes",
        BarnStringKeys.FORM_SAVE to "Save Animal",
        BarnStringKeys.FORM_RESTORE_FROM_TRASH to "Restore from Trash",
        BarnStringKeys.FORM_MOTHER_ID to "Mother ID",
        BarnStringKeys.FORM_FATHER_ID to "Father ID",
        BarnStringKeys.AGE_MODE_ACTUAL to "Date of Birth",
        BarnStringKeys.AGE_MODE_GROUP to "Age Group",
        BarnStringKeys.AGE_MODE_LACTATION to "By Lactation",
        BarnStringKeys.AGE_GROUP_CALF to "Calf",
        BarnStringKeys.AGE_GROUP_HEIFER to "Heifer",
        BarnStringKeys.AGE_GROUP_ADULT to "Adult",
        BarnStringKeys.AGE_GROUP_SENIOR to "Senior",
        BarnStringKeys.ACQ_BORN to "Born on Farm",
        BarnStringKeys.ACQ_PURCHASED to "Purchased",
        BarnStringKeys.REPRO_STATUS_IN_HEAT to "In Heat",
        BarnStringKeys.REPRO_STATUS_BRED_AI to "Bred / AI",
        BarnStringKeys.REPRO_STATUS_PREGNANT to "Pregnant",
        BarnStringKeys.REPRO_STATUS_DRY to "Dry",
        BarnStringKeys.REPRO_STATUS_MILKING to "Milking",
        BarnStringKeys.REPRO_STATUS_OPEN to "Open",
        BarnStringKeys.REPRO_STATUS_BARREN to "Barren",
        BarnStringKeys.BREED_GIR to "Gir",
        BarnStringKeys.BREED_KANKREJ to "Kankrej",
        BarnStringKeys.BREED_SAHIWAL to "Sahiwal",
        BarnStringKeys.BREED_RED_SINDHI to "Red Sindhi",
        BarnStringKeys.BREED_CROSSBRED_HF to "Crossbred HF",
        BarnStringKeys.BREED_CROSSBRED_JERSEY to "Crossbred Jersey",
        BarnStringKeys.BREED_MURRAH to "Murrah",
        BarnStringKeys.BREED_MEHSANA to "Mehsana",
        BarnStringKeys.BREED_JAFFARABADI to "Jaffarabadi",
        BarnStringKeys.BREED_SURTI to "Surti",
        BarnStringKeys.BREED_BANNI to "Banni",
        BarnStringKeys.BREED_NON_DESCRIPT to "Non-Descript",
        BarnStringKeys.SPECIES_COW to "Cow",
        BarnStringKeys.SPECIES_BUFFALO to "Buffalo",
        BarnStringKeys.SEX_FEMALE to "Female",
        BarnStringKeys.SEX_MALE to "Male",
        BarnStringKeys.SEARCH_HINT to "Search name, tag, breed (2+ chars)",
        BarnStringKeys.SEARCH_NO_RESULTS to "No matching animals",
        BarnStringKeys.LIST_TAB_ALL to "All Active",
        BarnStringKeys.LIST_TAB_MILKING to "Milking",
        BarnStringKeys.LIST_TAB_DRY_PREGNANT to "Dry / Pregnant",
        BarnStringKeys.LIST_TAB_CALVES to "Calves / Young",
        BarnStringKeys.LIST_TAB_ARCHIVED to "Archived",
        BarnStringKeys.LIST_EMPTY to "No animals found",
        BarnStringKeys.LIST_STAT_TOTAL to "Total",
        BarnStringKeys.LIST_STAT_ACTIVE to "Active Herd",
        BarnStringKeys.LIST_STAT_ALERTS to "Alerts",
        BarnStringKeys.LIST_FILTER_PREGNANT to "Pregnant",
        BarnStringKeys.LIST_FILTER_ALERTS to "Alerts",
        BarnStringKeys.LIST_BULK_SELECT to "Select",
        BarnStringKeys.LIST_BULK_SELECTED to "Selected",
        BarnStringKeys.LIST_BULK_SELECT_ALL to "Select All",
        BarnStringKeys.LIST_BULK_CLEAR to "Clear",
        BarnStringKeys.LIST_BULK_VACCINATE to "Vaccinate",
        BarnStringKeys.LIST_BULK_DEWORM to "Deworm",
        BarnStringKeys.LIST_EMPTY_ADD_FIRST to "+ Add First Animal",
        BarnStringKeys.SEARCH_VOICE_SLICE6_STUB to "Voice (Slice 6)",
        BarnStringKeys.SEARCH_QR_SLICE6_STUB to "QR Scan (Slice 6)",
        BarnStringKeys.TRASH_EMPTY to "30-day Trash is empty",
        BarnStringKeys.TRASH_RESTORE to "Restore",
        BarnStringKeys.TRASH_DELETE_FOREVER to "Delete Forever",
        BarnStringKeys.TRASH_CONFIRM_DELETE to "Type DELETE or exact tag",
        BarnStringKeys.HOME_CENSUS_TITLE to "Herd Demographic Census",
        BarnStringKeys.HOME_KPI_TOTAL_ACTIVE to "Active",
        BarnStringKeys.HOME_KPI_COWS to "Cows",
        BarnStringKeys.HOME_KPI_BUFFALOES to "Buffaloes",
        BarnStringKeys.HOME_KPI_FEMALES to "Female",
        BarnStringKeys.HOME_KPI_MALES to "Male",
        BarnStringKeys.HOME_KPI_DEHORNING to "<30d Dehorning",
        BarnStringKeys.HOME_REPRO_TITLE to "Reproductive Matrix (Female)",
        BarnStringKeys.HOME_KPI_MILKING to "Milking",
        BarnStringKeys.HOME_ALERTS_TITLE to "Priority Alerts",
        BarnStringKeys.HOME_ALERTS_EMPTY to "No active alerts",
        BarnStringKeys.HOME_ACTIVITIES_TITLE to "Recent Farm Activities",
        BarnStringKeys.HOME_ACTIVITIES_EMPTY to "No activities yet",
        BarnStringKeys.HOME_EMPTY_ADD_FIRST to "+ Add First Animal",
        BarnStringKeys.ALERT_MODAL_CLOSE to "Close",
        BarnStringKeys.ALERT_MODAL_QUICK_ACTION to "Take Quick Action",
        BarnStringKeys.ALERT_MODAL_SNOOZE_1D to "Snooze 1d",
        BarnStringKeys.ALERT_MODAL_SNOOZE_3D to "Snooze 3d",
        BarnStringKeys.ALERT_MODAL_SNOOZE_7D to "Snooze 7d",
        BarnStringKeys.ALERT_MODAL_DISMISS to "Dismiss Alert",
        BarnStringKeys.ALERT_MODAL_LOCKED_REASON to "This safety alert is locked and cannot be permanently dismissed.",
        BarnStringKeys.SNACKBAR_UNDO to "Undo",
        BarnStringKeys.SNACKBAR_INFO_SAVED to "Saved",
        BarnStringKeys.DRAWER_CLOSE to "Close Menu",
        BarnStringKeys.DRAWER_LOCK_APP to "Lock App",
        BarnStringKeys.SETTINGS_DASHBOARD_TITLE to "Dashboard Preferences",
        BarnStringKeys.PROFILE_QUICK_LOG_HEALTH to "Quick Log Health",
        BarnStringKeys.HEAT_FORM_TITLE to "Log Heat",
        BarnStringKeys.AI_FORM_TITLE to "Record AI",
        BarnStringKeys.HEAT_AI_BRED_LABEL to "Bred / AI",
        BarnStringKeys.BREEDING_SELECT_FEMALE to "Select Female Animal",
        BarnStringKeys.BREEDING_DATE_TODAY to "Today",
        BarnStringKeys.BREEDING_DATE_YESTERDAY to "Yesterday",
        BarnStringKeys.BREEDING_DATE_TWO_DAYS_AGO to "2 Days Ago",
        BarnStringKeys.BREEDING_FUTURE_DATE_ERROR to "Future date is blocked",
        BarnStringKeys.HEAT_INTENSITY_LABEL to "Heat Intensity",
        BarnStringKeys.HEAT_INTENSITY_NOT_SPECIFIED to "Not Specified",
        BarnStringKeys.HEAT_INTENSITY_VERY_STRONG to "Very Strong",
        BarnStringKeys.HEAT_INTENSITY_STRONG to "Strong",
        BarnStringKeys.HEAT_INTENSITY_MODERATE to "Moderate",
        BarnStringKeys.HEAT_INTENSITY_WEAK to "Weak",
        BarnStringKeys.HEAT_INTENSITY_SILENT to "Silent",
        BarnStringKeys.HEAT_TIME_PERIOD_LABEL to "Time Period",
        BarnStringKeys.HEAT_PERIOD_MORNING to "Morning",
        BarnStringKeys.HEAT_PERIOD_AFTERNOON to "Afternoon",
        BarnStringKeys.HEAT_PERIOD_EVENING to "Evening",
        BarnStringKeys.HEAT_PERIOD_NIGHT to "Night",
        BarnStringKeys.HEAT_SYMPTOMS_LABEL to "Heat Symptoms",
        BarnStringKeys.HEAT_SYMPTOM_STANDING to "Standing Heat",
        BarnStringKeys.HEAT_SYMPTOM_MUCUS to "Mucus Discharge",
        BarnStringKeys.HEAT_SYMPTOM_VULVA to "Swollen Vulva",
        BarnStringKeys.HEAT_SYMPTOM_RESTLESS to "Restlessness",
        BarnStringKeys.HEAT_SYMPTOM_REDUCED_MILK to "Reduced milk",
        BarnStringKeys.HEAT_CYCLE_REGULAR to "Regular",
        BarnStringKeys.HEAT_CYCLE_SLIGHTLY_IRREGULAR to "Slightly Irregular",
        BarnStringKeys.HEAT_CYCLE_IRREGULAR to "Irregular",
        BarnStringKeys.HEAT_WMA_FORECAST_LABEL to "Next Heat Forecast (WMA)",
        BarnStringKeys.HEAT_AI_WINDOW_TITLE to "Optimal AI Window",
        BarnStringKeys.HEAT_AI_WINDOW_NIGHT_SHIFT to "Night shift: 06:00–07:00 AM next morning",
        BarnStringKeys.HEAT_CATEGORY_C_TITLE to "Animal is Pregnant / Barren",
        BarnStringKeys.HEAT_CATEGORY_C_BODY to "Switch status to Open and record this Heat?",
        BarnStringKeys.HEAT_CATEGORY_C_CONFIRM to "Confirm & Log Heat",
        BarnStringKeys.AI_VWP_WARNING to "Warning: <45d Voluntary Waiting Period",
        BarnStringKeys.AI_HEAT_REF_LABEL to "Heat Reference",
        BarnStringKeys.AI_DATE_OVER_48H_WARNING to "Warning: >48h post-heat",
        BarnStringKeys.AI_NIGHT_TIME_WARNING to "Night AI hour (19:00–07:00)",
        BarnStringKeys.AI_SIRE_TYPE_LABEL to "Sire / Semen Source",
        BarnStringKeys.AI_SIRE_REGISTERED to "Registered Semen",
        BarnStringKeys.AI_SIRE_LOCAL_BULL to "Local Bull",
        BarnStringKeys.AI_SEMEN_COMPANY to "Semen Company",
        BarnStringKeys.AI_BULL_NAME to "Bull Name",
        BarnStringKeys.AI_BULL_TAG to "Bull Tag / Straw Batch",
        BarnStringKeys.AI_BULL_BREED to "Bull Breed",
        BarnStringKeys.AI_SEMEN_TYPE_LABEL to "Semen Type",
        BarnStringKeys.AI_SEMEN_CONVENTIONAL to "Conventional",
        BarnStringKeys.AI_SEMEN_SEX_SORTED to "Sex-Sorted",
        BarnStringKeys.AI_TECHNICIAN_LABEL to "AI Technician",
        BarnStringKeys.AI_COST_RUPEES_LABEL to "Cost (₹)",
        BarnStringKeys.AI_INBREEDING_BLOCK to "Inbreeding Hard Block: Selected Sire is Animal's Father",
        BarnStringKeys.AI_PROXY_MODAL_TITLE to "No Heat Recorded in Last 48h",
        BarnStringKeys.AI_PROXY_MODAL_BODY to "How would you like to handle the heat reference?",
        BarnStringKeys.AI_PROXY_AUTO_BTN to "Auto-Create Proxy Heat",
        BarnStringKeys.AI_PROXY_SKIP_BTN to "Skip / Save AI Only",
        BarnStringKeys.AI_PROXY_MANUAL_BTN to "Manual Heat Entry",
        BarnStringKeys.AI_AUTO_FAIL_TITLE to "Auto-Fail Pending AI?",
        BarnStringKeys.AI_AUTO_FAIL_BODY to "Mark previous pending AI as Negative and save new AI?",
        BarnStringKeys.AI_AUTO_FAIL_CONFIRM to "Confirm & Save AI",
        BarnStringKeys.BREEDING_CANCEL to "Cancel",
        BarnStringKeys.PD_FORM_TITLE to "Pregnancy Diagnosis (PD)",
        BarnStringKeys.PD_CHECKUP_BADGE to "Checkup",
        BarnStringKeys.PD_LINKED_AI_LABEL to "Linked AI",
        BarnStringKeys.PD_DAYS_POST_AI_LABEL to "Days Post-AI",
        BarnStringKeys.PD_WINDOW_HARD_BLOCK to "PD blocked <21 days post-AI",
        BarnStringKeys.PD_WINDOW_EARLY_WARN to "Early PD (21–59d): Override reason required",
        BarnStringKeys.PD_WINDOW_OPTIMAL to "Optimal PD Window (60–90d)",
        BarnStringKeys.PD_WINDOW_LATE_WARN to "Late PD (>90d)",
        BarnStringKeys.PD_OVERRIDE_REASON_LABEL to "Override Reason (max 200 chars)",
        BarnStringKeys.PD_OUTCOME_PREGNANT to "Pregnant",
        BarnStringKeys.PD_OUTCOME_NOT_PREGNANT to "Not Pregnant",
        BarnStringKeys.PD_OUTCOME_INCONCLUSIVE to "Inconclusive",
        BarnStringKeys.PD_ECD_LABEL to "Expected Calving Date",
        BarnStringKeys.PD_DRY_DATE_LABEL to "Dry-Off Target Date",
        BarnStringKeys.CALVING_FORM_TITLE to "Record Calving",
        BarnStringKeys.CALVING_TYPE_LABEL to "Calving Type",
        BarnStringKeys.CALVING_TYPE_NORMAL to "Normal",
        BarnStringKeys.CALVING_TYPE_ASSISTED to "Assisted",
        BarnStringKeys.CALVING_TYPE_C_SECTION to "C-Section",
        BarnStringKeys.CALVING_EASE_LABEL to "Delivery Ease (1–5)",
        BarnStringKeys.CALVING_COMPLICATIONS_LABEL to "Obstetric Complications",
        BarnStringKeys.CALVING_COMP_PLACENTA to "Retained placenta",
        BarnStringKeys.CALVING_COMP_PROLAPSE to "Uterine prolapse",
        BarnStringKeys.CALVING_COUNT_LABEL to "Calf Count",
        BarnStringKeys.CALVING_COUNT_SINGLE to "Single",
        BarnStringKeys.CALVING_COUNT_TWIN to "Twin",
        BarnStringKeys.CALVING_TWIN_TAG_ERROR to "Twin calf tags must be distinct",
        BarnStringKeys.CALVING_CALF_1 to "Calf 1",
        BarnStringKeys.CALVING_CALF_2 to "Calf 2",
        BarnStringKeys.CALVING_CALF_ALIVE to "Alive",
        BarnStringKeys.CALVING_CALF_STILLBORN to "Stillborn",
        BarnStringKeys.CALVING_COLOSTRUM_LABEL to "Colostrum Fed",
        BarnStringKeys.CALVING_COLOSTRUM_UNDER_2H to "<2h",
        BarnStringKeys.CALVING_COLOSTRUM_NO to "No",
        BarnStringKeys.CALVING_PLACENTA_LABEL to "Placenta Expelled",
        BarnStringKeys.CALVING_ABORTION_ROUTE_WARN to "Routes to Abortion / Pregnancy Loss",
        BarnStringKeys.SETTINGS_LANGUAGE_DISPLAY_TITLE to "Language & Display",
        BarnStringKeys.SETTINGS_THEME_LABEL to "Theme",
        BarnStringKeys.SETTINGS_THEME_SCHEDULE_HINT to "Auto: 04:00–05:59 Night · 06:00–19:59 Sun · 20:00–03:59 Std",
        BarnStringKeys.THEME_AUTO_SCHEDULE to "Auto (Clock)",
        BarnStringKeys.THEME_SUNLIGHT_FLAT to "Sunlight",
        BarnStringKeys.THEME_NIGHT_VISION to "Night Vision",
        BarnStringKeys.THEME_STANDARD to "Standard",
        BarnStringKeys.THEME_SHORT_AUTO to "Auto",
        BarnStringKeys.THEME_SHORT_SUN to "Sun",
        BarnStringKeys.THEME_SHORT_NIGHT to "Night",
        BarnStringKeys.THEME_SHORT_STD to "Std",
        BarnStringKeys.SETTINGS_LANGUAGE_LABEL to "Language",
        BarnStringKeys.LOCALE_GU to "ગુજરાતી",
        BarnStringKeys.LOCALE_HI to "हिन्दी",
        BarnStringKeys.LOCALE_EN to "English",
        BarnStringKeys.SETTINGS_FAB_SIZE_LABEL to "FAB Size",
        BarnStringKeys.FAB_SIZE_NORMAL to "Normal (56.dp)",
        BarnStringKeys.FAB_SIZE_LARGE to "Large (64.dp)",
        BarnStringKeys.SETTINGS_FORM_MODE_LABEL to "Form Mode",
        BarnStringKeys.SETTINGS_PINNED_QUICK_ACTIONS_LABEL to "Pinned Quick Actions (min 3)",
        BarnStringKeys.SETTINGS_MIN_PINNED_ERROR to "At least 3 quick actions must stay pinned",
        BarnStringKeys.SETTINGS_PREVIEW_TITLE to "Live Preview",
        BarnStringKeys.SETTINGS_PREVIEW_BADGE_ACTIVE to "Active",
        BarnStringKeys.SETTINGS_SAVED_DISPLAY to "Setting saved"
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

    fun ageEstimatorModeKey(mode: AgeEstimatorMode): String = when (mode) {
        AgeEstimatorMode.ACTUAL -> BarnStringKeys.AGE_MODE_ACTUAL
        AgeEstimatorMode.AGE_GROUP -> BarnStringKeys.AGE_MODE_GROUP
        AgeEstimatorMode.LACTATION -> BarnStringKeys.AGE_MODE_LACTATION
    }

    fun ageGroupKey(group: AgeGroup): String = when (group) {
        AgeGroup.CALF -> BarnStringKeys.AGE_GROUP_CALF
        AgeGroup.HEIFER -> BarnStringKeys.AGE_GROUP_HEIFER
        AgeGroup.ADULT -> BarnStringKeys.AGE_GROUP_ADULT
        AgeGroup.SENIOR -> BarnStringKeys.AGE_GROUP_SENIOR
    }

    fun acquisitionTypeKey(type: AcquisitionType): String = when (type) {
        AcquisitionType.BORN -> BarnStringKeys.ACQ_BORN
        AcquisitionType.PURCHASED -> BarnStringKeys.ACQ_PURCHASED
    }

    fun reproStatusKey(status: ReproStatus): String = when (status) {
        ReproStatus.IN_HEAT -> BarnStringKeys.REPRO_STATUS_IN_HEAT
        ReproStatus.BRED_AI -> BarnStringKeys.REPRO_STATUS_BRED_AI
        ReproStatus.PREGNANT -> BarnStringKeys.REPRO_STATUS_PREGNANT
        ReproStatus.DRY -> BarnStringKeys.REPRO_STATUS_DRY
        ReproStatus.MILKING -> BarnStringKeys.REPRO_STATUS_MILKING
        ReproStatus.OPEN -> BarnStringKeys.REPRO_STATUS_OPEN
        ReproStatus.BARREN -> BarnStringKeys.REPRO_STATUS_BARREN
    }

    private val breedKeyMap = mapOf(
        "Gir" to BarnStringKeys.BREED_GIR,
        "Kankrej" to BarnStringKeys.BREED_KANKREJ,
        "Sahiwal" to BarnStringKeys.BREED_SAHIWAL,
        "Red Sindhi" to BarnStringKeys.BREED_RED_SINDHI,
        "Crossbred HF" to BarnStringKeys.BREED_CROSSBRED_HF,
        "Crossbred Jersey" to BarnStringKeys.BREED_CROSSBRED_JERSEY,
        "Murrah" to BarnStringKeys.BREED_MURRAH,
        "Mehsana" to BarnStringKeys.BREED_MEHSANA,
        "Jaffarabadi" to BarnStringKeys.BREED_JAFFARABADI,
        "Surti" to BarnStringKeys.BREED_SURTI,
        "Banni" to BarnStringKeys.BREED_BANNI,
        "Non-Descript" to BarnStringKeys.BREED_NON_DESCRIPT
    )

    fun breedLabel(breed: String, locale: BarnLocale): String {
        val key = breedKeyMap[breed] ?: return breed
        return resolve(key, locale).text
    }

    fun themePreferenceKey(preference: BarnThemePreference): String = when (preference) {
        BarnThemePreference.AUTO_SCHEDULE -> BarnStringKeys.THEME_AUTO_SCHEDULE
        BarnThemePreference.SUNLIGHT_FLAT -> BarnStringKeys.THEME_SUNLIGHT_FLAT
        BarnThemePreference.NIGHT_VISION -> BarnStringKeys.THEME_NIGHT_VISION
        BarnThemePreference.STANDARD -> BarnStringKeys.THEME_STANDARD
    }

    fun themeShortKey(preference: BarnThemePreference): String = when (preference) {
        BarnThemePreference.AUTO_SCHEDULE -> BarnStringKeys.THEME_SHORT_AUTO
        BarnThemePreference.SUNLIGHT_FLAT -> BarnStringKeys.THEME_SHORT_SUN
        BarnThemePreference.NIGHT_VISION -> BarnStringKeys.THEME_SHORT_NIGHT
        BarnThemePreference.STANDARD -> BarnStringKeys.THEME_SHORT_STD
    }

    fun localeKey(locale: BarnLocale): String = when (locale) {
        BarnLocale.GU -> BarnStringKeys.LOCALE_GU
        BarnLocale.HI -> BarnStringKeys.LOCALE_HI
        BarnLocale.EN -> BarnStringKeys.LOCALE_EN
    }

    fun fabSizeKey(size: FabSize): String = when (size) {
        FabSize.NORMAL -> BarnStringKeys.FAB_SIZE_NORMAL
        FabSize.LARGE -> BarnStringKeys.FAB_SIZE_LARGE
    }

    fun formModeKey(mode: FormMode): String = when (mode) {
        FormMode.QUICK -> BarnStringKeys.FORM_MODE_QUICK
        FormMode.DETAILED -> BarnStringKeys.FORM_MODE_DETAILED
    }

    fun quickActionLabelKey(actionId: String): String = when (actionId) {
        "add_animal" -> BarnStringKeys.QA_ADD_ANIMAL
        "log_heat" -> BarnStringKeys.QA_LOG_HEAT
        "record_ai" -> BarnStringKeys.QA_RECORD_AI
        "open_trash" -> BarnStringKeys.QA_OPEN_TRASH
        else -> actionId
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BarnText(
    textKey: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalBarnTypography.current.body,
    color: Color = LocalBarnColors.current.primaryText,
    maxLines: Int = 2,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    val locale = LocalBarnLocale.current
    val resolved = BarnStrings.resolve(textKey, locale)
    val colors = LocalBarnColors.current
    val typography = LocalBarnTypography.current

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
        FlowRow(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = resolved.text,
                style = style,
                color = color,
                maxLines = maxLines,
                overflow = overflow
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
                    style = typography.badgeLabel.copy(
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
