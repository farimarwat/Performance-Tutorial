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

class HeavyItemAdapter(
    private val items: List<HeavyItem>
) : RecyclerView.Adapter<HeavyItemAdapter.HeavyViewHolder>() {

    // Bitmap cache — generated once per id, reused on scroll back
    private val bitmapCache = mutableMapOf<Int, Bitmap>()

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

        // Cached bitmap
        val bitmap = bitmapCache.getOrPut(item.id) { generateColorBitmap(item.id) }
        holder.ivIcon.setImageBitmap(bitmap)

        // Everything pre-formatted — just assign
        holder.tvTitle.text = item.formattedTitle
        holder.tvDescription.text = item.description
        holder.tvTimestamp.text = item.formattedTimestamp
        holder.tvHash.text = item.formattedHash
    }

    override fun getItemCount(): Int = items.size

    private fun generateColorBitmap(seed: Int): Bitmap {
        val size = 200
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint()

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