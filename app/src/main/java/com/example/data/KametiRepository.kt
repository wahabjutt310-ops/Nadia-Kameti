package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class KametiRepository(
    private val memberDao: MemberDao,
    private val collectionDao: CollectionDao,
    private val winnerDao: WinnerDao
) {
    val allMembers: Flow<List<MemberEntity>> = memberDao.getAllMembers()
    val memberCount: Flow<Int> = memberDao.getMemberCount()
    val allWinners: Flow<List<WinnerEntity>> = winnerDao.getAllWinners()
    val allCollections: Flow<List<CollectionEntity>> = collectionDao.getAllCollections()

    suspend fun getMemberById(id: Long): MemberEntity? {
        return memberDao.getMemberById(id)
    }

    suspend fun addMember(member: MemberEntity): Long {
        return memberDao.insertMember(member)
    }

    suspend fun updateMember(member: MemberEntity) {
        memberDao.updateMember(member)
    }

    suspend fun deleteMember(id: Long) {
        memberDao.deleteMemberById(id)
    }

    fun getCollectionsByMonth(monthYear: String): Flow<List<CollectionEntity>> {
        return collectionDao.getCollectionsByMonth(monthYear)
    }

    fun getCollectionsByMember(memberId: Long): Flow<List<CollectionEntity>> {
        return collectionDao.getCollectionsByMember(memberId)
    }

    suspend fun saveCollection(collection: CollectionEntity): Long {
        return collectionDao.insertCollection(collection)
    }

    suspend fun markCollectionStatus(
        memberId: Long,
        monthYear: String,
        isPaid: Boolean,
        amount: Double = 10000.0,
        paymentDate: String = "",
        paymentMethod: String = "Cash",
        notes: String = ""
    ) {
        val existing = collectionDao.getCollection(memberId, monthYear)
        if (existing != null) {
            val updated = existing.copy(
                isPaid = isPaid,
                amount = amount,
                paymentDate = if (isPaid && paymentDate.isBlank()) "2026-07-26" else paymentDate,
                paymentMethod = paymentMethod,
                notes = notes
            )
            collectionDao.updateCollection(updated)
        } else {
            val newColl = CollectionEntity(
                memberId = memberId,
                monthYear = monthYear,
                amount = amount,
                isPaid = isPaid,
                paymentDate = if (isPaid && paymentDate.isBlank()) "2026-07-26" else paymentDate,
                paymentMethod = paymentMethod,
                notes = notes
            )
            collectionDao.insertCollection(newColl)
        }
    }

    fun getWinnerForMonth(monthYear: String): Flow<WinnerEntity?> {
        return winnerDao.getWinnerForMonth(monthYear)
    }

    suspend fun saveWinner(winner: WinnerEntity): Long {
        return winnerDao.insertWinner(winner)
    }
}
