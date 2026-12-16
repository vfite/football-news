package com.vfite.football.widget.ui

import android.content.Context
import com.vfite.football.R
import com.vfite.football.data.models.NewsCategory

fun NewsCategory.toLabel(context: Context): String =
    context.resources.getStringArray(R.array.news_categories).getOrElse(ordinal) { "" }
