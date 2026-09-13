package com.example.hesabyar.data.local.entity

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.hesabyar.R

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconName: String,
    val type: String, // "Income" or "Expense"
    val isDeleted: Boolean = false
) {
    @Composable
    fun getLocalizedName(): String {
        val resId = getCategoryStringRes(iconName)
        return if (resId != null) stringResource(resId) else name
    }

    fun getLocalizedName(context: Context): String {
        val resId = getCategoryStringRes(iconName)
        return if (resId != null) context.getString(resId) else name
    }

    private fun getCategoryStringRes(icon: String): Int? {
        return when (icon) {
            "restaurant" -> R.string.cat_food
            "directions_car" -> R.string.cat_transport
            "home" -> R.string.cat_rent
            "shopping_bag" -> R.string.cat_shopping
            "movie" -> R.string.cat_entertainment
            "medical_services" -> R.string.cat_health
            "payments" -> R.string.cat_salary
            "card_giftcard" -> R.string.cat_gift
            "trending_up" -> R.string.cat_interest
            "category" -> R.string.cat_other
            else -> null
        }
    }
}
