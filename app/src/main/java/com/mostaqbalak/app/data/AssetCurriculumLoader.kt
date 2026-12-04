package com.mostaqbalak.app.data

import android.content.Context
import org.json.JSONArray

data class VolumeMeta(
    val id: Int,
    val titleEn: String,
    val titleAr: String,
    val titles: Map<String, String>
)

/**
 * Pure offline asset loader for Mostaqbalak.
 * Reads all 5,000 original English sentences and all 10 per-language translation databases
 * directly from assets/data/ without any network or paid database dependency.
 */
object AssetCurriculumLoader {

    val SUPPORTED_LANGUAGES = listOf("en", "ar", "es", "fr", "de", "pt", "ru", "zh", "ja", "hi")

    fun loadVolumes(context: Context): Map<Int, VolumeMeta> {
        val raw = context.assets.open("data/volumes-localized.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(raw)
        val result = HashMap<Int, VolumeMeta>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val id = obj.getInt("id")
            val titleEn = obj.optString("titleEn", "Volume $id")
            val titleAr = obj.optString("titleAr", titleEn)
            val titlesObj = obj.optJSONObject("titles")
            val titlesMap = HashMap<String, String>()
            if (titlesObj != null) {
                val keys = titlesObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    titlesMap[k] = titlesObj.optString(k, titleEn)
                }
            }
            result[id] = VolumeMeta(id = id, titleEn = titleEn, titleAr = titleAr, titles = titlesMap)
        }
        return result
    }

    fun loadSentences(context: Context, volumes: Map<Int, VolumeMeta>): List<SentenceEntity> {
        val raw = context.assets.open("data/sentences.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(raw)
        val list = ArrayList<SentenceEntity>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val id = obj.getInt("id")
            val vol = obj.getInt("vol")
            val en = obj.getString("en")
            val ar = obj.optString("ar", "")
            val catEn = volumes[vol]?.titleEn ?: "Volume $vol"
            list.add(
                SentenceEntity(
                    id = id,
                    volume = vol,
                    categoryEn = catEn,
                    english = en,
                    arabicReference = ar,
                    completed = false
                )
            )
        }
        return list
    }

    fun loadTranslations(context: Context, langCode: String): Map<Int, String> {
        val safeLang = if (langCode in SUPPORTED_LANGUAGES) langCode else "en"
        val raw = context.assets.open("data/translations_$safeLang.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(raw)
        val map = HashMap<Int, String>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            map[obj.getInt("id")] = obj.getString("text")
        }
        return map
    }
}
