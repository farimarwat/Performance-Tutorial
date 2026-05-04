package com.farimarwat.performancetutorial

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.farimarwat.performancetutorial.model.HeavyItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HeavyItemAdapter(
    private val items: List<HeavyItem>
) : RecyclerView.Adapter<HeavyItemAdapter.HeavyViewHolder>() {

    inner class HeavyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.iv_icon)
        val tvTitle: TextView = view.findViewById(R.id.tv_title)
        val tvDescription: TextView = view.findViewById(R.id.tv_description)
        val tvHash: TextView = view.findViewById(R.id.tv_hash)
        val tvTimestamp: TextView = view.findViewById(R.id.tv_timestamp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeavyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_heavy, parent, false)
        return HeavyViewHolder(view)
    }

    override fun onBindViewHolder(holder: HeavyViewHolder, position: Int) {
        val item = items[position]

        // --- BAD: Generate a bitmap on every bind ---
        val bitmap = generateColorBitmap(item.id)
        holder.ivIcon.setImageBitmap(bitmap)

        // --- BAD: Expensive string manipulation in bind ---
        holder.tvTitle.text = item.title
            .split("-")
            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }

        holder.tvDescription.text = item.description

        // --- BAD: Create new SimpleDateFormat on every bind ---
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
        holder.tvTimestamp.text = sdf.format(Date(item.timestamp))

        // --- BAD: Truncate hash with regex on every bind ---
        holder.tvHash.text = "Hash: ${item.computedHash.replace(Regex("(.{8}).*"), "$1…")}"

        // --- BAD: Measure text width for no reason ---
        val paint = Paint()
        paint.textSize = holder.tvTitle.textSize
        val measuredWidth = paint.measureText(holder.tvTitle.text.toString())
        // unused but wastes CPU cycles
    }

    override fun getItemCount(): Int = items.size

    /**
     * BAD: Creates a 200x200 bitmap with canvas drawing on every bind.
     * In production, use an image loading library with caching (Glide/Coil).
     */
    private fun generateColorBitmap(seed: Int): Bitmap {
        val size = 200
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint()

        // Draw multiple circles to waste cycles
        for (i in 0 until 20) {
            paint.color = Color.rgb(
                (seed * 17 + i * 31) % 256,
                (seed * 13 + i * 47) % 256,
                (seed * 7 + i * 23) % 256
            )
            canvas.drawCircle(
                (size / 2 + i * 3).toFloat(),
                (size / 2 + i * 2).toFloat(),
                (size / 3 - i).toFloat(),
                paint
            )
        }
        return bitmap
    }
}