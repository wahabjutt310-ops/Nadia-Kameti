package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.KametiViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: KametiViewModel,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    val dashboardStats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val members by viewModel.members.collectAsStateWithLifecycle()
    val memberStatuses by viewModel.memberCollectionStatuses.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val allWinners by viewModel.allWinners.collectAsStateWithLifecycle()
    val allCollections by viewModel.allCollections.collectAsStateWithLifecycle()
    val currentWinner by viewModel.winnerForSelectedMonth.collectAsStateWithLifecycle()

    val navItems = listOf(
        NavItem("Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
        NavItem("Members", Icons.Filled.People, Icons.Outlined.People),
        NavItem("Collection", Icons.Filled.Payments, Icons.Outlined.Payments),
        NavItem("Winner", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
        NavItem("Reports", Icons.Filled.Assessment, Icons.Outlined.Assessment)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Savings,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "Nadia Kameti",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Rs. 10,000 / Month",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        color = Color.White.copy(alpha = 0.15f),
                        shape = CircleShape,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = selectedMonth,
                                fontSize = 11.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Logout",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PurpleDark
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == index) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PurplePrimary,
                            selectedTextColor = PurplePrimary,
                            indicatorColor = PurpleContainer,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_${item.label.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(
                    stats = dashboardStats,
                    availableMonths = viewModel.availableMonths,
                    memberStatuses = memberStatuses,
                    onMonthSelected = { viewModel.setSelectedMonth(it) },
                    onNavigateToMembers = { selectedTab = 1 },
                    onNavigateToCollection = { selectedTab = 2 },
                    onNavigateToWinner = { selectedTab = 3 },
                    onNavigateToReports = { selectedTab = 4 }
                )
                1 -> MembersScreen(
                    members = members,
                    onAddMember = { name, mobile, address, joinDate, notes ->
                        viewModel.addMember(name, mobile, address, joinDate, notes)
                    },
                    onUpdateMember = { id, name, mobile, address, joinDate, notes ->
                        viewModel.updateMember(id, name, mobile, address, joinDate, notes)
                    },
                    onDeleteMember = { id ->
                        viewModel.deleteMember(id)
                    }
                )
                2 -> CollectionScreen(
                    members = members,
                    memberStatuses = memberStatuses,
                    selectedMonth = selectedMonth,
                    availableMonths = viewModel.availableMonths,
                    onMonthSelected = { viewModel.setSelectedMonth(it) },
                    onSaveCollection = { memberId, month, amount, isPaid, date, method, notes ->
                        viewModel.saveCollection(memberId, month, amount, isPaid, date, method, notes)
                    },
                    onTogglePaymentStatus = { memberId, month, isPaid, amount, date, method, notes ->
                        viewModel.markPaymentStatus(memberId, month, isPaid, amount, date, method, notes)
                    }
                )
                3 -> WinnerScreen(
                    members = members,
                    allWinners = allWinners,
                    selectedMonth = selectedMonth,
                    availableMonths = viewModel.availableMonths,
                    currentWinner = currentWinner,
                    onMonthSelected = { viewModel.setSelectedMonth(it) },
                    onSaveWinner = { month, memberId, memberName, amount, winDate, notes ->
                        viewModel.saveWinner(month, memberId, memberName, amount, winDate, notes)
                    }
                )
                4 -> ReportsScreen(
                    members = members,
                    memberStatuses = memberStatuses,
                    allCollections = allCollections,
                    allWinners = allWinners,
                    selectedMonth = selectedMonth,
                    availableMonths = viewModel.availableMonths,
                    onMonthSelected = { viewModel.setSelectedMonth(it) }
                )
            }
        }
    }
}

data class NavItem(
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)
