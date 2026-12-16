package com.vghost.dairysathiapp.ui.i18n

import com.vghost.dairysathiapp.domain.health.ChemicalClass
import com.vghost.dairysathiapp.domain.health.DehorningEligibility
import com.vghost.dairysathiapp.domain.health.DehorningMethod
import com.vghost.dairysathiapp.domain.health.DiseaseTarget
import com.vghost.dairysathiapp.domain.model.BarnLocale

fun BarnStrings.healthHubTitle(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "આરોગ્ય અને સારવાર"
    BarnLocale.HI -> "स्वास्थ्य और उपचार"
    BarnLocale.EN -> "Health & Veterinary"
}

fun BarnStrings.healthAvgScoreLabel(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "સરેરાશ આરોગ્ય"
    BarnLocale.HI -> "औसत स्वास्थ्य"
    BarnLocale.EN -> "Avg Health Score"
}

fun BarnStrings.healthWithdrawalLabel(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "દૂધ બંધ સમય"
    BarnLocale.HI -> "दूध निकासी रोक"
    BarnLocale.EN -> "Active Withdrawal"
}

fun BarnStrings.healthQuarantineLabel(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "ક્વોરેન્ટાઇન"
    BarnLocale.HI -> "क्वारंटीन"
    BarnLocale.EN -> "Quarantined"
}

fun BarnStrings.healthDueCareLabel(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "બાકી રસી/કૃમિ"
    BarnLocale.HI -> "बकाया टीका/कृमि"
    BarnLocale.EN -> "Due Care"
}

fun BarnStrings.healthActionVaccination(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "રસીકરણ"
    BarnLocale.HI -> "टीकाकरण"
    BarnLocale.EN -> "Vaccination"
}

fun BarnStrings.healthActionDeworming(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "કૃમિનાશક"
    BarnLocale.HI -> "कृमिनाशक"
    BarnLocale.EN -> "Deworming"
}

fun BarnStrings.healthActionDehorning(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "શિંગડા કાપવા (<30d)"
    BarnLocale.HI -> "सींग हटाना (<30d)"
    BarnLocale.EN -> "Dehorning (<30d)"
}

fun BarnStrings.healthActionTreatment(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "સારવાર"
    BarnLocale.HI -> "उपचार"
    BarnLocale.EN -> "Treatment"
}

fun BarnStrings.healthActionMastitis(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "ગળાનો સોજો / થનેલા"
    BarnLocale.HI -> "थनैला मैट्रिक्स"
    BarnLocale.EN -> "Mastitis Matrix"
}

fun BarnStrings.healthActionEvp(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "આયુર્વેદિક / EVP"
    BarnLocale.HI -> "आयुर्वेदिक / EVP"
    BarnLocale.EN -> "NDDB EVP First-Aid"
}

fun BarnStrings.healthSave(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "સાચવો"
    BarnLocale.HI -> "सहेजें"
    BarnLocale.EN -> "Save"
}

fun BarnStrings.healthRotationWarning(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "સતત સમાન દવા વર્ગ: પ્રતિકાર ટાળવા દવા બદલો"
    BarnLocale.HI -> "समान दवा वर्ग: प्रतिरोध से बचने के लिए दवा बदलें"
    BarnLocale.EN -> "Same chemical class used consecutively — rotate class"
}

fun BarnStrings.healthDiseaseTargetLabel(target: DiseaseTarget, lang: BarnLocale): String = when (target) {
    DiseaseTarget.FMD -> if (lang == BarnLocale.EN) "FMD" else "ખરવા-મોવાસા (FMD)"
    DiseaseTarget.HS -> if (lang == BarnLocale.EN) "HS" else "ગળસૂંઢો (HS)"
    DiseaseTarget.BQ -> if (lang == BarnLocale.EN) "BQ" else "કાળિયો તાવ (BQ)"
    DiseaseTarget.BRUCELLOSIS -> if (lang == BarnLocale.EN) "Brucellosis" else "બ્રુસેલોસિસ"
    DiseaseTarget.PPR -> "PPR"
    DiseaseTarget.LSD -> if (lang == BarnLocale.EN) "LSD" else "લમ્પી (LSD)"
    DiseaseTarget.RABIES -> if (lang == BarnLocale.EN) "Rabies" else "હડકવા"
}

fun BarnStrings.healthChemicalClassLabel(c: ChemicalClass, lang: BarnLocale): String = when (c) {
    ChemicalClass.BENZIMIDAZOLES -> if (lang == BarnLocale.EN) "Benzimidazoles" else "બેન્ઝિમિડાઝોલ"
    ChemicalClass.MACROCYCLIC_LACTONES -> if (lang == BarnLocale.EN) "Ivermectin / ML" else "આઇવરમેક્ટિન"
    ChemicalClass.IMIDAZOTHIAZOLES -> if (lang == BarnLocale.EN) "Levamisole" else "લેવામિસોલ"
    ChemicalClass.PRAZIQUANTEL -> if (lang == BarnLocale.EN) "Praziquantel" else "પ્રાઝિક્વાન્ટેલ"
}

fun BarnStrings.healthDehorningMethodLabel(m: DehorningMethod, lang: BarnLocale): String = when (m) {
    DehorningMethod.HOT_IRON -> if (lang == BarnLocale.EN) "Hot Iron" else "ગરમ દામ"
    DehorningMethod.CAUSTIC_PASTE -> if (lang == BarnLocale.EN) "Caustic Paste" else "કોસ્ટિક પેસ્ટ"
    DehorningMethod.SURGICAL -> if (lang == BarnLocale.EN) "Surgical" else "સર્જિકલ"
}

fun BarnStrings.healthDehorningEligibilityMessage(e: DehorningEligibility, lang: BarnLocale): String = when (e) {
    DehorningEligibility.ELIGIBLE -> if (lang == BarnLocale.EN) "Eligible (14–29 days)" else "યોગ્ય (14–29 દિવસ)"
    DehorningEligibility.BLOCKED_BUFFALO -> if (lang == BarnLocale.EN) "Blocked: Cattle calves only" else "ભેંસ માટે બંધ (માત્ર ગાય)"
    DehorningEligibility.UNKNOWN_REQUIRES_DOB -> if (lang == BarnLocale.EN) "DOB required to verify <30d" else "જન્મ તારીખ જરૂરી છે"
    else -> if (lang == BarnLocale.EN) "Not eligible" else "યોગ્ય નથી"
}


fun BarnStrings.clinicalTreatmentTitle(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "ક્લિનિકલ સારવાર"
    BarnLocale.HI -> "क्लिनिकल उपचार"
    BarnLocale.EN -> "Clinical Treatment"
}

fun BarnStrings.clinicalQuickMode(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "ઝડપી એન્ટ્રી"
    BarnLocale.HI -> "त्वरित एंट्री"
    BarnLocale.EN -> "Quick Entry"
}

fun BarnStrings.clinicalDetailedMode(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "વિગતવાર એન્ટ્રી"
    BarnLocale.HI -> "विस्तृत एंट्री"
    BarnLocale.EN -> "Detailed Entry"
}

fun BarnStrings.clinicalIssueTypeLabel(type: com.vghost.dairysathiapp.domain.health.IssueType, lang: BarnLocale): String = when (type) {
    com.vghost.dairysathiapp.domain.health.IssueType.ILLNESS_DISEASE -> when (lang) {
        BarnLocale.GU -> "બીમારી / રોગ"
        BarnLocale.HI -> "बीमारी / रोग"
        BarnLocale.EN -> "Illness / Disease"
    }
    com.vghost.dairysathiapp.domain.health.IssueType.INJURY -> when (lang) {
        BarnLocale.GU -> "ઈજા"
        BarnLocale.HI -> "चोट"
        BarnLocale.EN -> "Injury"
    }
    com.vghost.dairysathiapp.domain.health.IssueType.ROUTINE_CHECK -> when (lang) {
        BarnLocale.GU -> "નિયમિત તપાસ"
        BarnLocale.HI -> "नियमित जांच"
        BarnLocale.EN -> "Routine Check"
    }
}

fun BarnStrings.clinicalSeverityLabel(severity: com.vghost.dairysathiapp.domain.health.ClinicalSeverity, lang: BarnLocale): String = when (severity) {
    com.vghost.dairysathiapp.domain.health.ClinicalSeverity.MILD -> when (lang) {
        BarnLocale.GU -> "હળવું"
        BarnLocale.HI -> "हल्का"
        BarnLocale.EN -> "Mild"
    }
    com.vghost.dairysathiapp.domain.health.ClinicalSeverity.MODERATE -> when (lang) {
        BarnLocale.GU -> "મધ્યમ"
        BarnLocale.HI -> "मध्यम"
        BarnLocale.EN -> "Moderate"
    }
    com.vghost.dairysathiapp.domain.health.ClinicalSeverity.SEVERE -> when (lang) {
        BarnLocale.GU -> "ગંભીર"
        BarnLocale.HI -> "गंभीर"
        BarnLocale.EN -> "Severe"
    }
    com.vghost.dairysathiapp.domain.health.ClinicalSeverity.CRITICAL -> when (lang) {
        BarnLocale.GU -> "અતિ ગંભીર"
        BarnLocale.HI -> "अति गंभीर"
        BarnLocale.EN -> "Critical"
    }
}

fun BarnStrings.quarantineBadgeText(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "☣️ QUARANTINE — ક્વોરેન્ટાઇન"
    BarnLocale.HI -> "☣️ QUARANTINE — क्वारंटीन"
    BarnLocale.EN -> "☣️ QUARANTINE"
}

fun BarnStrings.withdrawalBannerTitle(safeDate: String, daysRemaining: Long, lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "MILK WITHDRAWAL ACTIVE — સુરક્ષિત તારીખ: $safeDate ($daysRemaining દિવસ બાકી)"
    BarnLocale.HI -> "MILK WITHDRAWAL ACTIVE — सुरक्षित तिथि: $safeDate ($daysRemaining दिन शेष)"
    BarnLocale.EN -> "MILK WITHDRAWAL ACTIVE - Safe after: $safeDate ($daysRemaining days remaining)"
}

fun BarnStrings.withdrawalWasteDefaultLabel(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "બગાડમાં મોકલો (Withdrawal)"
    BarnLocale.HI -> "बर्बाद (Withdrawal) में डालें"
    BarnLocale.EN -> "Route to Waste (Withdrawal)"
}

fun BarnStrings.withdrawalSoldBlockedLabel(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "વેચાણ બંધ (Sold = 0)"
    BarnLocale.HI -> "बिक्री बंद (Sold = 0)"
    BarnLocale.EN -> "Commercial Sale Blocked (Sold = 0)"
}

fun BarnStrings.withdrawalCalfOverrideLabel(lang: BarnLocale): String = when (lang) {
    BarnLocale.GU -> "વાછરડાને આપવું (ચેતવણી સાથે)"
    BarnLocale.HI -> "बछड़े को पिलाएं (चेतावनी)"
    BarnLocale.EN -> "Feed to Calf (Override)"
}
