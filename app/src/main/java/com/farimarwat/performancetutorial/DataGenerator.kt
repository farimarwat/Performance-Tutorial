package com.farimarwat.performancetutorial

import com.farimarwat.performancetutorial.model.HeavyItem
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DataGenerator {

    fun generateHeavyItems(): List<HeavyItem> {
        val items = mutableListOf<HeavyItem>()
        val dateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
        val hashTruncateRegex = Regex("(.{8}).*")

        // --- Bottleneck 1: Build a large JSON string manually ---
        val jsonArray = JSONArray()
        for (i in 0 until 500) {
            val obj = JSONObject()
            obj.put("id", i)
            obj.put("title", "Item #$i — ${buildLongTitle(i)}")
            obj.put("description", buildDescription(i))
            obj.put("timestamp", System.currentTimeMillis())
            jsonArray.put(obj)
        }

        // --- Bottleneck 2: Parse the JSON back (simulate network response) ---
        val jsonString = jsonArray.toString()
        val parsed = JSONArray(jsonString)

        for (i in 0 until parsed.length()) {
            val obj = parsed.getJSONObject(i)
            val title = obj.getString("title")
            val description = obj.getString("description")
            val timestamp = obj.getLong("timestamp")

            // --- Bottleneck 3: SHA-256 hash for each item ---
            val hash = computeSHA256("$title-$description-$i")

            // Pre-format everything here — adapter does zero computation
            val formattedTitle = title
                .split("-")
                .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }

            items.add(
                HeavyItem(
                    id = obj.getInt("id"),
                    title = title,
                    description = description,
                    computedHash = hash,
                    timestamp = timestamp,
                    formattedTitle = formattedTitle,
                    formattedTimestamp = dateFormatter.format(Date(timestamp)),
                    formattedHash = "Hash: ${hash.replace(hashTruncateRegex, "$1…")}"
                )
            )
        }

        // --- Bottleneck 4: Sort by hash ---
        items.sortBy { it.computedHash }

        // --- Bottleneck 5: Redundant re-processing ---
        items.forEachIndexed { index, item ->
            items[index] = item.copy(
                title = item.title.uppercase().reversed().lowercase()
            )
        }

        return items
    }

    private fun buildLongTitle(index: Int): String {
        val sb = StringBuilder()
        repeat(50) {
            sb.append("Performance-Test-$index-")
        }
        return sb.toString().take(100)
    }

    private fun buildDescription(index: Int): String {
        val sb = StringBuilder()
        repeat(200) {
            sb.append("Description block $index. ")
        }
        return sb.toString().take(500)
    }

    private fun computeSHA256(input: String): String {
        var result = input
        repeat(10) {
            val digest = MessageDigest.getInstance("SHA-256")
            val bytes = digest.digest(result.toByteArray())
            result = bytes.joinToString("") { "%02x".format(it) }
        }
        return result
    }
}