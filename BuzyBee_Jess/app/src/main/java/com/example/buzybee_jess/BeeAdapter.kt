package com.example.buzybee_jess

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import android.content.Context
import android.view.View

class BeeAdapter (
    private val context: Context,
    private val beeList: List<Bee>
) : RecyclerView.Adapter<BeeAdapter.BeeViewHolder> () {

    class BeeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val beeImage: ImageView = itemView.findViewById(R.id.beeCover)
        val beeTitle: TextView = itemView.findViewById(R.id.title)

        val cardView: CardView = itemView.findViewById(R.id.beeCardView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BeeViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.card_cell, parent, false)
        return BeeViewHolder(view)
    }

    override fun onBindViewHolder(holder: BeeViewHolder, position: Int) {
        val bee = beeList[position]
        holder.beeTitle.text = bee.title

        holder.beeImage.setImageResource(bee.imageResId)


    holder.cardView.setOnClickListener {
        val intent = Intent(context, achievement_description::class.java)
        intent.putExtra("BEE_TITLE", bee.title)
        intent.putExtra("BEE_DESCRIPTION", bee.description)
        intent.putExtra("BEE_IMAGE", bee.imageResId)
        context.startActivity(intent)
    }
}

override fun getItemCount(): Int = beeList.size
}






/*REFERENCES
====================
https://www.youtube.com/watch?v=tbj5VH-KzFM&ab_channel=CodeWithCal
* */