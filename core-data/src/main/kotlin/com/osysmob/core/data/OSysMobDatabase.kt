package com.osysmob.core.data

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.osysmob.core.data.dock.DockSlotDao
import com.osysmob.core.data.dock.DockSlotEntity
import com.osysmob.core.data.layout.CardEntity
import com.osysmob.core.data.layout.HomeLayoutDao
import com.osysmob.core.data.layout.PageEntity

/**
 * Version history. Every version is exported to `core-data/schemas` and its migration is tested.
 * 1. Home pages and cards.
 * 2. Dock slots.
 */
@Database(
    entities = [PageEntity::class, CardEntity::class, DockSlotEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
internal abstract class OSysMobDatabase : RoomDatabase() {
    abstract fun homeLayout(): HomeLayoutDao

    abstract fun dockSlots(): DockSlotDao

    /** Starts a new installation with one page that shows the clock. Runs only once. */
    object FirstLayout : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            db.execSQL("INSERT INTO home_page (id, position) VALUES (1, 0)")
            db.execSQL("INSERT INTO home_card (page_id, position, type) VALUES (1, 0, 'CLOCK')")
        }
    }

    companion object {
        const val FILE_NAME = "osysmob.db"
    }
}
