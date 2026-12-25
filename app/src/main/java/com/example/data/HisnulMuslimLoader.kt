package com.example.data

import android.content.Context
import org.json.JSONObject

object HisnulMuslimLoader {

    data class LoadedCatalog(
        val duas: List<Dua>,
        val groups: List<DuaGroup>,
        val recordedAudioCount: Int
    )

    private data class RawCsvDua(
        val id: Int,
        val groupId: Int,
        val groupTitle: String,
        val somaliCategory: String,
        val subtitle: String,
        val arabic: String,
        val english: String,
        val reference: String,
        val audio: String?,
        val defaultRepetitions: Int
    )

    fun load(context: Context, somaliBaseList: List<Dua>): LoadedCatalog {
        val jsonText = context.assets.open("hisnul_data.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val root = JSONObject(jsonText)

        // 1. Load all 132 authentic Hisnul Muslim groups/chapters
        val groupsArray = root.getJSONArray("groups")
        val groups = ArrayList<DuaGroup>(groupsArray.length())
        for (i in 0 until groupsArray.length()) {
            val g = groupsArray.getJSONObject(i)
            groups.add(
                DuaGroup(
                    id = g.getInt("id"),
                    title = g.getString("title"),
                    categoryId = g.getInt("categoryId"),
                    somaliCategory = g.getString("somaliCategory")
                )
            )
        }

        // 2. Load existing Somali ID -> Hisnul Muslim ID mappings
        val mappingObj = root.getJSONObject("existingToHisnul")
        val existingToHisnul = HashMap<Int, Int>()
        val keys = mappingObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            existingToHisnul[k.toInt()] = mappingObj.getInt(k)
        }

        // 3. Load all 267 authentic Hisnul Muslim duas
        val duasArray = root.getJSONArray("duas")
        val csvById = LinkedHashMap<Int, RawCsvDua>(duasArray.length())
        var recordedAudioCount = 0
        for (i in 0 until duasArray.length()) {
            val d = duasArray.getJSONObject(i)
            val audio = if (d.isNull("audio")) null else d.getString("audio").takeIf { it.isNotBlank() }
            if (audio != null) recordedAudioCount++
            val raw = RawCsvDua(
                id = d.getInt("id"),
                groupId = d.getInt("groupId"),
                groupTitle = d.optString("groupTitle", ""),
                somaliCategory = d.optString("somaliCategory", "Ducooyin Guud"),
                subtitle = d.optString("subtitle", ""),
                arabic = d.optString("arabic", ""),
                english = d.optString("english", ""),
                reference = d.optString("reference", ""),
                audio = audio,
                defaultRepetitions = d.optInt("defaultRepetitions", 1).coerceAtLeast(1)
            )
            csvById[raw.id] = raw
        }

        // 4. Enrich existing Somali duas while preserving their IDs, Somali titles, and Somali translations
        val coveredHisnulIds = HashSet<Int>()
        val merged = ArrayList<Dua>(somaliBaseList.size + csvById.size)
        for (existing in somaliBaseList) {
            val hid = existingToHisnul[existing.id]
            val match = if (hid != null) csvById[hid] else null
            if (match != null) {
                coveredHisnulIds.add(match.id)
                val isRoosterDua = existing.id == 89 && match.id == 228
                val isMuslimSneezeReply = existing.id == 46 && match.id == 189
                val syncedArabic = when {
                    isRoosterDua -> existing.arabic // Keep concise supplication for rooster crowing (no MP3)
                    match.arabic.isNotBlank() -> match.arabic // Match displayed Arabic verbatim to MP3 audio
                    else -> existing.arabic
                }
                val syncedReference = when {
                    isMuslimSneezeReply -> "Al-Bukhârî [6224]"
                    else -> match.reference.takeIf { it.isNotBlank() }
                }
                val syncedEnglish = when {
                    isRoosterDua -> "O Allah, I ask You from Your bounty."
                    else -> match.english.takeIf { it.isNotBlank() }
                }
                merged.add(
                    existing.copy(
                        arabic = syncedArabic,
                        defaultRepetitions = if (match.defaultRepetitions > 0) match.defaultRepetitions else existing.defaultRepetitions,
                        audioFile = if (isRoosterDua) null else match.audio,
                        reference = syncedReference,
                        english = syncedEnglish,
                        hisnulId = match.id,
                        groupId = match.groupId,
                        subtitle = if (isMuslimSneezeReply) "Jawaabta hindhisada Muslimka" else match.subtitle.takeIf { it.isNotBlank() }
                    )
                )
            } else {
                merged.add(existing)
            }
        }

        // 5. Append all remaining Hisnul Muslim duas (IDs 1000 + hisnulId to prevent collisions with Room IDs)
        for (raw in csvById.values) {
            if (raw.id in coveredHisnulIds) continue
            val cleanTitle = raw.subtitle.ifBlank { raw.groupTitle }.ifBlank { "Xisnul Muslim #${raw.id}" }
            merged.add(
                Dua(
                    id = 1000 + raw.id,
                    title = cleanTitle,
                    arabic = raw.arabic,
                    somali = raw.english.ifBlank { raw.groupTitle },
                    category = raw.somaliCategory,
                    defaultRepetitions = raw.defaultRepetitions,
                    audioFile = raw.audio,
                    reference = raw.reference.takeIf { it.isNotBlank() },
                    english = raw.english.takeIf { it.isNotBlank() },
                    hisnulId = raw.id,
                    groupId = raw.groupId,
                    subtitle = raw.groupTitle.takeIf { it.isNotBlank() }
                )
            )
        }

        // Exact count of cards in merged list that have verified recorded MP3 audio
        val actualAudioCardCount = merged.count { it.hasRecordedAudio }

        return LoadedCatalog(
            duas = merged,
            groups = groups,
            recordedAudioCount = actualAudioCardCount
        )
    }
}
