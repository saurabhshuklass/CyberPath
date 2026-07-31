package com.example.cyberpath.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.cyberpath.R
import com.example.cyberpath.model.AvatarModel
import com.google.android.material.card.MaterialCardView

class AvatarAdapter(
    private val avatarList: MutableList<AvatarModel>,
    private val onAvatarSelected: (AvatarModel) -> Unit
) : RecyclerView.Adapter<AvatarAdapter.AvatarViewHolder>() {

    inner class AvatarViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val imgAvatar: ImageView =
            itemView.findViewById(R.id.imgAvatar)

        val imgCheck: ImageView =
            itemView.findViewById(R.id.imgCheck)

        val card: MaterialCardView =
            itemView as MaterialCardView
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AvatarViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_avatar,
                parent,
                false
            )

        return AvatarViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: AvatarViewHolder,
        position: Int
    ) {

        val avatar = avatarList[position]

        holder.imgAvatar.setImageResource(
            avatar.image
        )

        holder.imgCheck.visibility =
            if (avatar.selected)
                View.VISIBLE
            else
                View.GONE

        holder.card.strokeWidth =
            if (avatar.selected)
                6
            else
                2

        holder.itemView.setOnClickListener {

            avatarList.forEach {

                it.selected = false

            }

            avatar.selected = true

            notifyDataSetChanged()

            holder.itemView.startAnimation(
                AnimationUtils.loadAnimation(
                    holder.itemView.context,
                    R.anim.slide_in_right
                )
            )

            onAvatarSelected(avatar)

        }

    }

    override fun getItemCount() =
        avatarList.size

}