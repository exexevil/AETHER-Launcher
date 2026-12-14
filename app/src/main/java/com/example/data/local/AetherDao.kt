package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AetherDao {

    @Query("SELECT * FROM home_items ORDER BY isDock ASC, page ASC, gridY ASC, gridX ASC, dockIndex ASC")
    fun observeHomeItems(): Flow<List<HomeItemEntity>>

    @Query("SELECT * FROM home_items")
    suspend fun getAllHomeItemsOnce(): List<HomeItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomeItem(item: HomeItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomeItems(items: List<HomeItemEntity>)

    @Update
    suspend fun updateHomeItem(item: HomeItemEntity)

    @Query("DELETE FROM home_items WHERE id = :id")
    suspend fun deleteHomeItemById(id: Long)

    @Query("DELETE FROM home_items WHERE packageName = :packageName")
    suspend fun deleteHomeItemsByPackage(packageName: String)

    @Query("DELETE FROM home_items WHERE appWidgetId = :widgetId")
    suspend fun deleteHomeItemByWidgetId(widgetId: Int)

    @Query("SELECT * FROM app_customizations")
    fun observeAppCustomizations(): Flow<List<AppCustomizationEntity>>

    @Query("SELECT * FROM app_customizations")
    suspend fun getAllCustomizationsOnce(): List<AppCustomizationEntity>

    @Query("SELECT * FROM app_customizations WHERE componentKey = :componentKey LIMIT 1")
    suspend fun getCustomization(componentKey: String): AppCustomizationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomization(entity: AppCustomizationEntity)

    @Query("UPDATE app_customizations SET launchCount = launchCount + 1 WHERE componentKey = :componentKey")
    suspend fun incrementLaunchCount(componentKey: String)

    @Query("DELETE FROM app_customizations WHERE packageName = :packageName")
    suspend fun deleteCustomizationsByPackage(packageName: String)
}
