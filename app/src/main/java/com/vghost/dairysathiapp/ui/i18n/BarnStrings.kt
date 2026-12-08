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
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.ReproStatus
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
}

object BarnStrings {
    private val guStrings = mapOf(
        BarnStringKeys.APP_TITLE to "ડેરી સાથી",
        BarnStringKeys.NAV_HOME to "હોમ",
        BarnStringKeys.NAV_ANIMALS to "પશુઓ",
        BarnStringKeys.NAV_BREEDING_HEALTH to "સંવર્ધન/આરોગ્ય",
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
        BarnStringKeys.ONBOARDING_SPOTLIGHT to "૪-પગલાની માર્ગદર્શિકા",
        BarnStringKeys.SPOTLIGHT_NEXT to "આગળ",
        BarnStringKeys.SPOTLIGHT_DONE to "પૂર્ણ",
        BarnStringKeys.APPLOCK_TITLE to "પિન દાખલ કરો",
        BarnStringKeys.APPLOCK_BIOMETRIC to "બાયોમેટ્રિક વડે ખોલો",
        BarnStringKeys.APPLOCK_CLEAR to "સાફ કરો",
        BarnStringKeys.APPLOCK_WRONG_PIN to "ખોટો પિન",
        BarnStringKeys.APPLOCK_LOCKED_OUT to "૩૦ સેકન્ડ રાહ જુઓ",
        BarnStringKeys.FORM_MODE_QUICK to "ઝડપી (૬ ખાના)",
        BarnStringKeys.FORM_MODE_DETAILED to "વિગતવાર (૯ વિભાગ)",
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
        BarnStringKeys.SEARCH_HINT to "નામ, ટેગ અથવા ઓલાદ શોધો (૨+ અક્ષરો)",
        BarnStringKeys.SEARCH_NO_RESULTS to "કોઈ પશુ મળ્યું નથી",
        BarnStringKeys.LIST_TAB_ALL to "બધા સક્રિય",
        BarnStringKeys.LIST_TAB_MILKING to "દૂઝણાં",
        BarnStringKeys.LIST_TAB_DRY_PREGNANT to "વસૂકેલ / ગાભણ",
        BarnStringKeys.LIST_TAB_CALVES to "વાછરડાં",
        BarnStringKeys.LIST_TAB_ARCHIVED to "આર્કાઇવ",
        BarnStringKeys.LIST_EMPTY to "કોઈ પશુ નથી",
        BarnStringKeys.TRASH_EMPTY to "૩૦-દિવસ કચરાપેટી ખાલી છે",
        BarnStringKeys.TRASH_RESTORE to "પાછું લાવો",
        BarnStringKeys.TRASH_DELETE_FOREVER to "હંમેશા માટે કાઢી નાખો",
        BarnStringKeys.TRASH_CONFIRM_DELETE to "DELETE અથવા ટેગ લખો",
        BarnStringKeys.HOME_CENSUS_TITLE to "પશુ ગણતરી",
        BarnStringKeys.HOME_KPI_TOTAL_ACTIVE to "કુલ સક્રિય",
        BarnStringKeys.HOME_KPI_COWS to "ગાયો",
        BarnStringKeys.HOME_KPI_BUFFALOES to "ભેંસો",
        BarnStringKeys.HOME_KPI_FEMALES to "માદા",
        BarnStringKeys.HOME_KPI_MALES to "નર",
        BarnStringKeys.HOME_KPI_DEHORNING to "<૩૦દિ શિંગડા",
        BarnStringKeys.HOME_REPRO_TITLE to "પ્રજનન સ્થિતિ (માદા)",
        BarnStringKeys.HOME_KPI_MILKING to "દૂધ આપતી",
        BarnStringKeys.HOME_ALERTS_TITLE to "મુખ્ય ચેતવણીઓ",
        BarnStringKeys.HOME_ALERTS_EMPTY to "કોઈ સક્રિય ચેતવણી નથી",
        BarnStringKeys.HOME_ACTIVITIES_TITLE to "તાજેતરની પ્રવૃત્તિઓ",
        BarnStringKeys.HOME_ACTIVITIES_EMPTY to "હજુ કોઈ પ્રવૃત્તિ નથી",
        BarnStringKeys.HOME_EMPTY_ADD_FIRST to "+ પ્રથમ પશુ ઉમેરો"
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
        BarnStringKeys.HOME_EMPTY_ADD_FIRST to "+ पहला पशु जोड़ें"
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
        BarnStringKeys.HOME_EMPTY_ADD_FIRST to "+ Add First Animal"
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
