package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collections ORDER BY id DESC")
    fun getAllCollections(): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collections WHERE monthYear = :monthYear")
    fun getCollectionsByMonth(monthYear: String): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collections WHERE memberId = :memberId")
    fun getCollectionsByMember(memberId: Long): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collections WHERE memberId = :memberId AND monthYear = :monthYear LIMIT 1")
    suspend fun getCollection(memberId: Long, monthYear: String): CollectionEntity?

    @Query("SELECT SUM(amount) FROM collections WHERE isPaid = 1")
    fun getTotalCollectionAmount(): Flow<Double?>

    @Query("SELECT SUM(amount) FROM collections WHERE monthYear = :monthYear AND isPaid = 1")
    fun getMonthlyCollectionAmount(monthYear: String): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: CollectionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollections(collections: List<CollectionEntity>)

    @Update
    suspend fun updateCollection(collection: CollectionEntity)

    @Delete
    suspend fun deleteCollection(collection: CollectionEntity)
}
