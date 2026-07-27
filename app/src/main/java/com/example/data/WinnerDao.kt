package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WinnerDao {
    @Query("SELECT * FROM winners ORDER BY id DESC")
    fun getAllWinners(): Flow<List<WinnerEntity>>

    @Query("SELECT * FROM winners WHERE monthYear = :monthYear LIMIT 1")
    fun getWinnerForMonth(monthYear: String): Flow<WinnerEntity?>

    @Query("SELECT * FROM winners WHERE monthYear = :monthYear LIMIT 1")
    suspend fun getWinnerForMonthSync(monthYear: String): WinnerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWinner(winner: WinnerEntity): Long

    @Update
    suspend fun updateWinner(winner: WinnerEntity)

    @Delete
    suspend fun deleteWinner(winner: WinnerEntity)
}
