package com.example.evides.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.evides.R
import com.example.evides.domain.model.Evidence
import com.example.evides.domain.model.EvidenceType
import com.example.evides.util.ImageUtils

class EvidenceGridAdapter(private var evidences: List<Evidence>,
                          val itemClickListener: OnEvidenceClickListener) :
    RecyclerView.Adapter<EvidenceGridViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EvidenceGridViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_evidence, parent, false)
        return EvidenceGridViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: EvidenceGridViewHolder, position: Int) {
        holder.bind(evidences[position], itemClickListener)
    }

    override fun getItemCount(): Int {
        return evidences.size
    }

    fun setData(newEvidences: List<Evidence>) {
        evidences = newEvidences
        notifyDataSetChanged()
    }
}

class EvidenceGridViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    val imagePhoto = view.findViewById<ImageView>(R.id.imagePhoto)
    val imageType = view.findViewById<ImageView>(R.id.imageType)
    val cardBadge = view.findViewById<View>(R.id.cardDuration)
    val textBadge = view.findViewById<TextView>(R.id.textDuration)

    fun bind(evidence: Evidence, itemClickListener: OnEvidenceClickListener) {
        val bitmap = ImageUtils.loadEvidenceImage(evidence, 600)
        if (bitmap != null) {
            imagePhoto.setImageBitmap(bitmap)
            imagePhoto.visibility = View.VISIBLE
            imageType.visibility = View.GONE
        } else {
            imagePhoto.visibility = View.GONE
            imageType.visibility = View.VISIBLE
        }
        if (evidence.type == EvidenceType.VIDEO) {
            textBadge.text = itemView.context.getString(R.string.folder_option_video)
            cardBadge.visibility = View.VISIBLE
        } else {
            cardBadge.visibility = View.GONE
        }
        itemView.setOnClickListener {
            itemClickListener.onEvidenceClick(evidence)
        }
    }
}