package com.example.bankchellengemobileapp.ui.common

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import android.content.res.ColorStateList
import com.example.bankchellengemobileapp.R

object OptionRow {

    fun bind(
        row: View,
        @DrawableRes icon: Int,
        @StringRes title: Int,
        onDark: Boolean = false,
        onClick: () -> Unit
    ) {
        val iconView = row.findViewById<ImageView>(R.id.option_icon)
        val titleView = row.findViewById<TextView>(R.id.option_title)

        iconView.setImageResource(icon)
        titleView.setText(title)

        if (onDark) {
            val white = ContextCompat.getColor(row.context, R.color.pixel_white)
            titleView.setTextColor(white)
            ImageViewCompat.setImageTintList(iconView, ColorStateList.valueOf(white))
        }

        row.setOnClickListener { onClick() }
    }
}
