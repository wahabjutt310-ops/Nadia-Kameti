package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardStats(
    val totalMembers: Int = 0,
    val monthlyInstallment: Double = 10000.0,
    val totalCollectedThisMonth: Double = 0.0,
    val totalPendingThisMonth: Double = 0.0,
    val paidMembersCount: Int = 0,
    val pendingMembersCount: Int = 0,
    val currentMonth: String = "July 2026",
    val monthWinner: WinnerEntity? = null
)

data class MemberCollectionStatus(
    val member: MemberEntity,
    val collection: CollectionEntity?
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class KametiViewModel(private val repository: KametiRepository) : ViewModel() {

    val availableMonths = listOf(
        "January 2026", "February 2026", "March 2026", "April 2026",
        "May 2026", "June 2026", "July 2026", "August 2026",
        "September 2026", "October 2026", "November 2026", "December 2026"
    )

    private val _selectedMonth = MutableStateFlow("July 2026")
    val selectedMonth: StateFlow<String> = _selectedMonth.asStateFlow()

    val members: StateFlow<List<MemberEntity>> = repository.allMembers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWinners: StateFlow<List<WinnerEntity>> = repository.allWinners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCollections: StateFlow<List<CollectionEntity>> = repository.allCollections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collectionsForSelectedMonth: StateFlow<List<CollectionEntity>> = _selectedMonth
        .flatMapLatest { month -> repository.getCollectionsByMonth(month) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val winnerForSelectedMonth: StateFlow<WinnerEntity?> = _selectedMonth
        .flatMapLatest { month -> repository.getWinnerForMonth(month) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val memberCollectionStatuses: StateFlow<List<MemberCollectionStatus>> = combine(
        members,
        collectionsForSelectedMonth
    ) { memberList, collectionList ->
        val collectionMap = collectionList.associateBy { it.memberId }
        memberList.map { member ->
            MemberCollectionStatus(
                member = member,
                collection = collectionMap[member.id]
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardStats: StateFlow<DashboardStats> = combine(
        members,
        collectionsForSelectedMonth,
        winnerForSelectedMonth,
        _selectedMonth
    ) { memberList, collectionList, winner, month ->
        val totalMembers = memberList.size
        val installment = 10000.0
        val paidCount = collectionList.count { it.isPaid }
        val totalCollected = collectionList.filter { it.isPaid }.sumOf { it.amount }
        val pendingCount = totalMembers - paidCount
        val totalPending = pendingCount * installment

        DashboardStats(
            totalMembers = totalMembers,
            monthlyInstallment = installment,
            totalCollectedThisMonth = totalCollected,
            totalPendingThisMonth = totalPending,
            paidMembersCount = paidCount,
            pendingMembersCount = pendingCount,
            currentMonth = month,
            monthWinner = winner
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    fun setSelectedMonth(month: String) {
        _selectedMonth.value = month
    }

    // Member Operations
    fun addMember(name: String, mobile: String, address: String, joinDate: String, notes: String) {
        viewModelScope.launch {
            val newMember = MemberEntity(
                name = name.trim(),
                mobile = mobile.trim(),
                address = address.trim(),
                joinDate = if (joinDate.isBlank()) "2026-07-26" else joinDate.trim(),
                notes = notes.trim()
            )
            repository.addMember(newMember)
        }
    }

    fun updateMember(id: Long, name: String, mobile: String, address: String, joinDate: String, notes: String) {
        viewModelScope.launch {
            val updated = MemberEntity(
                id = id,
                name = name.trim(),
                mobile = mobile.trim(),
                address = address.trim(),
                joinDate = joinDate.trim(),
                notes = notes.trim()
            )
            repository.updateMember(updated)
        }
    }

    fun deleteMember(id: Long) {
        viewModelScope.launch {
            repository.deleteMember(id)
        }
    }

    // Collection Operations
    fun markPaymentStatus(
        memberId: Long,
        monthYear: String,
        isPaid: Boolean,
        amount: Double = 10000.0,
        paymentDate: String = "",
        paymentMethod: String = "Cash",
        notes: String = ""
    ) {
        viewModelScope.launch {
            repository.markCollectionStatus(
                memberId = memberId,
                monthYear = monthYear,
                isPaid = isPaid,
                amount = amount,
                paymentDate = paymentDate,
                paymentMethod = paymentMethod,
                notes = notes
            )
        }
    }

    fun saveCollection(
        memberId: Long,
        monthYear: String,
        amount: Double,
        isPaid: Boolean,
        paymentDate: String,
        paymentMethod: String,
        notes: String
    ) {
        viewModelScope.launch {
            val coll = CollectionEntity(
                memberId = memberId,
                monthYear = monthYear,
                amount = amount,
                isPaid = isPaid,
                paymentDate = paymentDate,
                paymentMethod = paymentMethod,
                notes = notes
            )
            repository.saveCollection(coll)
        }
    }

    // Winner Operations
    fun saveWinner(
        monthYear: String,
        memberId: Long,
        memberName: String,
        amount: Double,
        winDate: String,
        notes: String
    ) {
        viewModelScope.launch {
            val winner = WinnerEntity(
                monthYear = monthYear,
                memberId = memberId,
                memberName = memberName,
                amount = amount,
                winDate = if (winDate.isBlank()) "2026-07-26" else winDate,
                notes = notes
            )
            repository.saveWinner(winner)
        }
    }
}

class KametiViewModelFactory(private val repository: KametiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(KametiViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return KametiViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
