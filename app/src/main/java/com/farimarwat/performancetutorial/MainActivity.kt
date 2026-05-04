package com.farimarwat.performancetutorial

import android.os.Bundle
import android.os.SystemClock
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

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

        // ============================================================
        // BAD PRACTICE: All heavy work happens synchronously in onCreate
        // This blocks the main thread and delays the first frame.
        // ============================================================

        val startTime = SystemClock.elapsedRealtime()

        // Bottleneck 1: Generate data on main thread
        val items = DataGenerator.generateHeavyItems()

        // Bottleneck 2: Additional disk I/O simulation
        simulateDiskIO()

        // Bottleneck 3: Synchronous "config" parsing
        val config = parseConfig()

        val elapsed = SystemClock.elapsedRealtime() - startTime

        // Setup RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.rv_items)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = HeavyItemAdapter(items)

        // Show load time to the user
        findViewById<TextView>(R.id.tv_item_count).text = "${items.size} items"
        findViewById<TextView>(R.id.tv_load_time).text =
            "⚠ Loaded in ${elapsed}ms on main thread (config: $config)"

        // Signal that content is fully drawn (needed for timeToFullDisplayMs)
        reportFullyDrawn()
    }

    /**
     * BAD: Simulates reading a large file from disk on the main thread.
     */
    private fun simulateDiskIO() {
        // Write a temp file and read it back — blocking I/O on main thread
        val file = filesDir.resolve("temp_data.txt")
        val sb = StringBuilder()
        repeat(10_000) {
            sb.appendLine("Line $it: This is sample data for performance testing purposes.")
        }
        file.writeText(sb.toString())
        val content = file.readText()
        // Parse each line
        content.lines().forEach { line ->
            line.split(":").map { it.trim() }
        }
        file.delete()
    }

    /**
     * BAD: Simulates parsing a config with unnecessary computation.
     */
    private fun parseConfig(): String {
        val map = mutableMapOf<String, String>()
        repeat(1000) {
            map["key_$it"] = "value_$it".repeat(10)
        }
        // Sort all entries by value length (pointless but expensive)
        val sorted = map.entries.sortedByDescending { it.value.length }
        return "keys=${sorted.size}"
    }
}