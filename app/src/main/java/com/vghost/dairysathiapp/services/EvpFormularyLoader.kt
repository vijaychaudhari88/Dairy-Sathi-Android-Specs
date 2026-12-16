package com.vghost.dairysathiapp.services

import android.content.Context
import org.json.JSONArray

data class EvpProtocolItem(
    val code: String,
    val conditionKey: String,
    val titleEn: String,
    val titleGu: String,
    val titleHi: String,
    val ingredientsSummary: String,
    val steps: String
)

object EvpFormularyLoader {
    fun loadFromAssets(context: Context): List<EvpProtocolItem> = runCatching {
        val raw = context.assets.open("nddb-evp-formulary.json").bufferedReader().use { it.readText() }
        val array = JSONArray(raw)
        List(array.length()) { idx ->
            val obj = array.getJSONObject(idx)
            EvpProtocolItem(
                code = obj.getString("code"),
                conditionKey = obj.getString("conditionKey"),
                titleEn = obj.getString("titleEn"),
                titleGu = obj.getString("titleGu"),
                titleHi = obj.getString("titleHi"),
                ingredientsSummary = obj.getString("ingredientsSummary"),
                steps = obj.getString("steps")
            )
        }
    }.getOrElse { defaultProtocols() }

    fun defaultProtocols(): List<EvpProtocolItem> = listOf(
        EvpProtocolItem(
            code = "NDDB_EVP_MASTITIS",
            conditionKey = "MASTITIS",
            titleEn = "Mastitis Herbal Paste (ICAR 92.09%)",
            titleGu = "ગળાનો સોજો / થનેલા ઉપચાર (ICAR 92.09%)",
            titleHi = "थनैला हर्बल लेप (ICAR 92.09%)",
            ingredientsSummary = "Aloe Vera (કુંવારપાઠું / Kunwarpatha) 100-250g, Turmeric (હળદર / Haldi) 50g, Lime (ચૂનો / Chuna) 15g, Mustard Oil (સરસવનું તેલ / Sarson ka tel) 50ml",
            steps = "Milk out affected quarter; apply topical paste 2-10x daily for 3-7 days; wash with lukewarm water after 30 min."
        ),
        EvpProtocolItem(
            code = "NDDB_EVP_DIARRHEA",
            conditionKey = "DIARRHEA",
            titleEn = "Bovine Diarrhea (ICAR 97.41%)",
            titleGu = "ઝાડા ઉપચાર (ICAR 97.41%)",
            titleHi = "दस्त उपचार (ICAR 97.41%)",
            ingredientsSummary = "Fenugreek (મેથી / Methi), Cumin (જીરું / Jeera), Jaggery + Oral Rehydration",
            steps = "Roast cumin and fenugreek, mix with jaggery, give twice daily with clean water."
        )
    )
}
