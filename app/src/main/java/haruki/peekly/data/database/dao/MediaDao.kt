package haruki.peekly.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import haruki.peekly.data.database.entity.MediaEntity

@Dao
interface MediaDao {

    @Insert(
        onConflict = OnConflictStrategy.ABORT
    )
    suspend fun insertAll(
        media: List<MediaEntity>
    )

    @Query("""
        DELETE FROM media
        WHERE messageId = :messageId
    """)
    suspend fun deleteForMessage(
        messageId: Long
    )
}