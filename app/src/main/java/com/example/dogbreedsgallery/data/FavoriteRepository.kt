package com.example.dogbreedsgallery.data

import android.content.Context
import androidx.core.content.edit

class FavoriteRepository(context: Context) {

    private val preferences = context.getSharedPreferences(
        "favorite_breeds",
        Context.MODE_PRIVATE
    )

    fun getFavoriteIds(): Set<Int> {
        return preferences.getStringSet("ids", emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    fun saveFavoriteIds(ids: Set<Int>) {
        preferences.edit {
            putStringSet("ids", ids.map { it.toString() }.toSet())
        }
    }
}