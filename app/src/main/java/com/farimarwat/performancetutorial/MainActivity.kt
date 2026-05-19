package com.farimarwat.performancetutorial

import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recyclerView = findViewById<RecyclerView>(R.id.rv_items)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val startTime = SystemClock.elapsedRealtime()

        // All heavy work moves to background threads
        lifecycleScope.launch {
            val itemsDeferred = async(Dispatchers.IO) {
                DataGenerator.generateHeavyItems()
            }
            val configDeferred = async(Dispatchers.IO) {
                parseConfig()
            }
            val diskDeferred = async(Dispatchers.IO) {
                simulateDiskIO()
            }

            val items = itemsDeferred.await()
            val config = configDeferred.await()
            diskDeferred.await()

            val elapsed = SystemClock.elapsedRealtime() - startTime

            // Hide loading, show RecyclerView
            findViewById<TextView>(R.id.tv_loading).visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            recyclerView.adapter = HeavyItemAdapter(items)

            findViewById<TextView>(R.id.tv_item_count).text = "${items.size} items"
            findViewById<TextView>(R.id.tv_load_time).text =
                "✓ Loaded in ${elapsed}ms off main thread (config: $config)"

            reportFullyDrawn()
        }
    }

    private fun simulateDiskIO() {
        val file = filesDir.resolve("temp_data.txt")
        val sb = StringBuilder()
        repeat(10_000) {
            sb.appendLine("Line $it: This is sample data for performance testing purposes.")
        }
        file.writeText(sb.toString())
        val content = file.readText()
        content.lines().forEach { line ->
            line.split(":").map { it.trim() }
        }
        file.delete()
    }

    private fun parseConfig(): String {
        val map = mutableMapOf<String, String>()
        repeat(1000) {
            map["key_$it"] = "value_$it".repeat(10)
        }
        val sorted = map.entries.sortedByDescending { it.value.length }
        return "keys=${sorted.size}"
    }
}