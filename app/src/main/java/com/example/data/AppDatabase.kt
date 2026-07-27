package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [MemberEntity::class, CollectionEntity::class, WinnerEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun memberDao(): MemberDao
    abstract fun collectionDao(): CollectionDao
    abstract fun winnerDao(): WinnerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nadia_kameti_db"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database.memberDao(), database.collectionDao(), database.winnerDao())
                }
            }
        }

        suspend fun populateInitialData(
            memberDao: MemberDao,
            collectionDao: CollectionDao,
            winnerDao: WinnerDao
        ) {
            val initialMembers = listOf(
                MemberEntity(id = 1, name = "Nadia (Organizer)", mobile = "0300-1234567", address = "House 12, Block A, Gulberg, Lahore", joinDate = "2026-01-01", notes = "Committee Organizer"),
                MemberEntity(id = 2, name = "Aisha Khan", mobile = "0312-9876543", address = "House 45, Street 4, DHA Ph 5, Lahore", joinDate = "2026-01-01", notes = "VIP Member"),
                MemberEntity(id = 3, name = "Sana Ahmed", mobile = "0321-4567890", address = "Flat 302, Royal Icon, Johar Town", joinDate = "2026-01-01", notes = "Timely payer"),
                MemberEntity(id = 4, name = "Fatima Zahra", mobile = "0333-1122334", address = "Plot 88, Sector F, Bahria Town", joinDate = "2026-01-01", notes = "Prefers JazzCash"),
                MemberEntity(id = 5, name = "Zoya Malik", mobile = "0301-5556677", address = "House 210, Model Town, Lahore", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 6, name = "Hira Hassan", mobile = "0345-8899000", address = "Street 12, Garden Town, Lahore", joinDate = "2026-01-01", notes = "Won in May 2026"),
                MemberEntity(id = 7, name = "Maryam Siddiqui", mobile = "0322-3344556", address = "House 67, Cavalry Ground, Lahore", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 8, name = "Amna Tariq", mobile = "0334-9988776", address = "Apt 4B, Emerald Heights, Gulberg", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 9, name = "Rabia Iqbal", mobile = "0315-6677889", address = "House 14, Wapda Town, Lahore", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 10, name = "Sadia Hussain", mobile = "0308-2233445", address = "House 90, Askari 10, Lahore", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 11, name = "Kiran Naz", mobile = "0323-7788990", address = "House 5, Tech Society, Lahore", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 12, name = "Bushra Parveen", mobile = "0311-4455667", address = "House 102, PCSIR Ph 2, Lahore", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 13, name = "Tehmina Ali", mobile = "0302-8877665", address = "Street 3, Shadman, Lahore", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 14, name = "Uzma Rehan", mobile = "0346-1122445", address = "House 33, Faisal Town, Lahore", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 15, name = "Zainab Usman", mobile = "0324-5566778", address = "House 78, Lake City, Lahore", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 16, name = "Nimra Shah", mobile = "0313-9900112", address = "Villa 19, Paragon City, Lahore", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 17, name = "Sobia Farooq", mobile = "0332-4433221", address = "House 50, Valencia Town, Lahore", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 18, name = "Mahnoor Raza", mobile = "0306-7788112", address = "House 12B, State Life Society", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 19, name = "Anum Khalid", mobile = "0325-1122334", address = "House 204, Architect Society", joinDate = "2026-01-01", notes = ""),
                MemberEntity(id = 20, name = "Fareeha Rizwan", mobile = "0316-5544332", address = "House 9, Jubilee Town, Lahore", joinDate = "2026-01-01", notes = "")
            )
            memberDao.insertMembers(initialMembers)

            // Seed collections for Current Month (July 2026)
            val currentMonth = "July 2026"
            val collections = mutableListOf<CollectionEntity>()
            
            // Mark 14 members as Paid, 6 members as Pending
            for (i in 1..20) {
                val isPaid = i <= 14
                collections.add(
                    CollectionEntity(
                        memberId = i.toLong(),
                        monthYear = currentMonth,
                        amount = 10000.0,
                        isPaid = isPaid,
                        paymentDate = if (isPaid) "2026-07-10" else "",
                        paymentMethod = if (isPaid) (if (i % 2 == 0) "Bank Transfer" else "Cash") else "",
                        notes = if (isPaid) "Received with thanks" else "Pending installment"
                    )
                )
            }
            collectionDao.insertCollections(collections)

            // Seed Winner for May & June 2026
            winnerDao.insertWinner(
                WinnerEntity(
                    monthYear = "May 2026",
                    memberId = 6,
                    memberName = "Hira Hassan",
                    amount = 200000.0,
                    winDate = "2026-05-05",
                    notes = "Lucky Draw Winner for May"
                )
            )
            winnerDao.insertWinner(
                WinnerEntity(
                    monthYear = "June 2026",
                    memberId = 2,
                    memberName = "Aisha Khan",
                    amount = 200000.0,
                    winDate = "2026-06-05",
                    notes = "Lucky Draw Winner for June"
                )
            )
        }
    }
}
