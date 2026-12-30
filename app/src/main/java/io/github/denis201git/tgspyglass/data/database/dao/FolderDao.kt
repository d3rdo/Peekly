package io.github.denis201git.tgspyglass.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import io.github.denis201git.tgspyglass.data.database.entity.FolderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {

    @Query("""
        SELECT *
        FROM folders
        ORDER BY sortOrder ASC, id ASC
    """)
    fun observeAll(): Flow<List<FolderEntity>>

    @Query("""
        SELECT *
        FROM folders
        ORDER BY sortOrder ASC, id ASC
    """)
    suspend fun getAll(): List<FolderEntity>

    @Query("""
        SELECT *
        FROM folders
        WHERE id = :id
        LIMIT 1
    """)
    suspend fun getById(id: Long): FolderEntity?

    @Insert
    suspend fun insert(folder: FolderEntity): Long

    @Delete
    suspend fun delete(folder: FolderEntity)

    @Query("""
        UPDATE folders
        SET sortOrder = :sortOrder
        WHERE id = :id
    """)
    suspend fun updateSortOrder(
        id: Long,
        sortOrder: Int
    )

    @Query("""
        UPDATE folders
        SET name = :name
        WHERE id = :id
    """)
    suspend fun updateName(
        id: Long,
        name: String
    )
}
