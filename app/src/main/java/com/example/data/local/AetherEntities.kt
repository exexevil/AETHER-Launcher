package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.core.model.HomeItemType

@Entity(tableName = "home_items")
data class HomeItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String = HomeItemType.APP.name,
    val page: Int = 0,
    val gridX: Int = 0,
    val gridY: Int = 0,
    val spanX: Int = 1,
    val spanY: Int = 1,
    val isDock: Boolean = false,
    val dockIndex: Int = -1,
    val packageName: String? = null,
    val activityName: String? = null,
    val appWidgetId: Int = -1
)

@Entity(tableName = "app_customizations")
data class AppCustomizationEntity(
    @PrimaryKey val componentKey: String,
    val packageName: String,
    val customLabel: String? = null,
    val customIconPath: String? = null,
    val customIconScale: Float = 1.0f,
    val customIconOffsetX: Float = 0f,
    val customIconOffsetY: Float = 0f,
    val isHidden: Boolean = false,
    val launchCount: Int = 0,
    val customOrder: Int = 0
)
