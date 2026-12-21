package com.osysmob.core.data.layout

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "home_page")
internal data class PageEntity(@PrimaryKey(autoGenerate = true) val id: Long, val position: Int)

@Entity(
    tableName = "home_card",
    foreignKeys = [
        ForeignKey(
            entity = PageEntity::class,
            parentColumns = ["id"],
            childColumns = ["page_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
internal data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    @ColumnInfo(name = "page_id", index = true) val pageId: Long,
    val position: Int,
    val type: String
)

internal data class PageWithCards(
    @Embedded val page: PageEntity,
    @Relation(parentColumn = "id", entityColumn = "page_id") val cards: List<CardEntity>
)

@Dao
internal interface HomeLayoutDao {
    @Transaction
    @Query("SELECT * FROM home_page ORDER BY position")
    fun pages(): Flow<List<PageWithCards>>

    @Query("INSERT INTO home_page (position) SELECT COALESCE(MAX(position), -1) + 1 FROM home_page")
    suspend fun addPage()

    @Query("DELETE FROM home_page WHERE id = :pageId AND (SELECT COUNT(*) FROM home_page) > 1")
    suspend fun removePage(pageId: Long)

    /** Does nothing if the page was removed in the meantime. */
    @Query(
        """
        INSERT INTO home_card (page_id, position, type)
        SELECT id, (SELECT COALESCE(MAX(position), -1) + 1 FROM home_card WHERE page_id = :pageId), :type
        FROM home_page WHERE id = :pageId
        """
    )
    suspend fun addCard(pageId: Long, type: String)

    @Query("DELETE FROM home_card WHERE id = :cardId")
    suspend fun removeCard(cardId: Long)
}
