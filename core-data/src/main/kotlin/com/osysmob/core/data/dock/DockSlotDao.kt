package com.osysmob.core.data.dock

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import com.osysmob.core.data.apps.AppId
import kotlinx.coroutines.flow.Flow

/** A slot the user has changed. Without a row, the slot shows its default app. Null columns mean an empty slot. */
@Entity(tableName = "dock_slot")
internal data class DockSlotEntity(
    @PrimaryKey val position: Int,
    @ColumnInfo(name = "package_name") val packageName: String?,
    @ColumnInfo(name = "activity_name") val activityName: String?,
    val profile: Long?
) {
    val app: AppId?
        get() = if (packageName != null && activityName != null && profile != null) {
            AppId(packageName, activityName, profile)
        } else {
            null
        }

    companion object {
        fun of(position: Int, app: AppId?) = DockSlotEntity(position, app?.packageName, app?.activityName, app?.profile)
    }
}

@Dao
internal interface DockSlotDao {
    @Query("SELECT * FROM dock_slot")
    fun slots(): Flow<List<DockSlotEntity>>

    @Upsert
    suspend fun save(slot: DockSlotEntity)
}
