package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DashboardStats
import com.example.ui.MemberCollectionStatus
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    stats: DashboardStats,
    availableMonths: List<String>,
    memberStatuses: List<MemberCollectionStatus>,
    onMonthSelected: (String) -> Unit,
    onNavigateToMembers: () -> Unit,
    onNavigateToCollection: () -> Unit,
    onNavigateToWinner: () -> Unit,
    onNavigateToReports: () -> Unit
) {
    var monthDropdownExpanded by remember { mutableStateOf(false) }
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("en", "PK")) }

    fun formatRs(amount: Double): String {
        return "Rs. " + NumberFormat.getNumberInstance(Locale.US).format(amount.toLong())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Banner & Month Selector
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_hero_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(PurpleDark, PurplePrimary)
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Welcome Back, Nadia!",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Committee Management Dashboard",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }

                            // Month Selector Chip
                            Box {
                                FilterChip(
                                    selected = true,
                                    onClick = { monthDropdownExpanded = true },
                                    label = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = stats.currentMonth,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PurplePrimary
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ArrowDropDown,
                                                contentDescription = null,
                                                tint = PurplePrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color.White,
                                        selectedLabelColor = PurplePrimary
                                    ),
                                    border = null,
                                    shape = RoundedCornerShape(12.dp)
                                )

                                DropdownMenu(
                                    expanded = monthDropdownExpanded,
                                    onDismissRequest = { monthDropdownExpanded = false }
                                ) {
                                    availableMonths.forEach { month ->
                                        DropdownMenuItem(
                                            text = { Text(month) },
                                            onClick = {
                                                onMonthSelected(month)
                                                monthDropdownExpanded = false
                                            },
                                            trailingIcon = {
                                                if (month == stats.currentMonth) {
                                                    Icon(
                                                        Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = PurplePrimary
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Progress Bar for Collections
                        val totalExpected = stats.totalMembers * stats.monthlyInstallment
                        val progressRatio = if (totalExpected > 0) (stats.totalCollectedThisMonth / totalExpected).toFloat() else 0f

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Monthly Target Progress",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "${(progressRatio * 100).toInt()}% Paid",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { progressRatio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = GoldWinner,
                            trackColor = Color.White.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }

        // Dashboard Metrics Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Card 1: Total Members
                    MetricCard(
                        title = "Total Members",
                        value = "${stats.totalMembers}",
                        subtitle = "Active Committee",
                        icon = Icons.Default.Groups,
                        iconColor = PurplePrimary,
                        containerColor = PurpleContainer,
                        onClick = onNavigateToMembers,
                        modifier = Modifier.weight(1f).testTag("card_total_members")
                    )

                    // Card 2: Monthly Installment
                    MetricCard(
                        title = "Installment",
                        value = formatRs(stats.monthlyInstallment),
                        subtitle = "Per Member / Month",
                        icon = Icons.Default.Payments,
                        iconColor = PurpleDark,
                        containerColor = PurpleLight.copy(alpha = 0.5f),
                        onClick = onNavigateToCollection,
                        modifier = Modifier.weight(1f).testTag("card_installment")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Card 3: Total Collection
                    MetricCard(
                        title = "Total Collection",
                        value = formatRs(stats.totalCollectedThisMonth),
                        subtitle = "${stats.paidMembersCount}/${stats.totalMembers} Members Paid",
                        icon = Icons.Default.AccountBalanceWallet,
                        iconColor = PaidGreen,
                        containerColor = PaidGreenContainer,
                        onClick = onNavigateToCollection,
                        modifier = Modifier.weight(1f).testTag("card_total_collection")
                    )

                    // Card 4: Pending Payments
                    MetricCard(
                        title = "Pending Payments",
                        value = formatRs(stats.totalPendingThisMonth),
                        subtitle = "${stats.pendingMembersCount} Unpaid Members",
                        icon = Icons.Default.HourglassTop,
                        iconColor = UnpaidRed,
                        containerColor = UnpaidRedContainer,
                        onClick = onNavigateToReports,
                        modifier = Modifier.weight(1f).testTag("card_pending_payments")
                    )
                }
            }
        }

        // Winner Section
        item {
            Card(
                onClick = onNavigateToWinner,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_winner_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = GoldWinnerContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(GoldWinner),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Winner Trophy",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Winner - ${stats.currentMonth}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldWinner
                        )

                        if (stats.monthWinner != null) {
                            Text(
                                text = stats.monthWinner.memberName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Won ${formatRs(stats.monthWinner.amount)} on ${stats.monthWinner.winDate}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        } else {
                            Text(
                                text = "No Winner Declared Yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Total Pot: ${formatRs((stats.totalMembers * stats.monthlyInstallment))}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = onNavigateToWinner,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldWinner),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("btn_winner_action")
                    ) {
                        Text(
                            text = if (stats.monthWinner != null) "View" else "Draw",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            Column {
                Text(
                    text = "Quick Actions",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        title = "Members",
                        icon = Icons.Default.PersonAdd,
                        color = PurplePrimary,
                        containerColor = PurpleContainer.copy(alpha = 0.5f),
                        testTag = "btn_quick_members",
                        onClick = onNavigateToMembers,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        title = "Collection",
                        icon = Icons.Default.ReceiptLong,
                        color = PaidGreen,
                        containerColor = PaidGreenContainer.copy(alpha = 0.6f),
                        testTag = "btn_quick_collection",
                        onClick = onNavigateToCollection,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        title = "Winner",
                        icon = Icons.Default.MilitaryTech,
                        color = GoldWinner,
                        containerColor = GoldWinnerContainer.copy(alpha = 0.7f),
                        testTag = "btn_quick_winner",
                        onClick = onNavigateToWinner,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        title = "Reports",
                        icon = Icons.Default.BarChart,
                        color = PurpleDark,
                        containerColor = PurpleLight.copy(alpha = 0.5f),
                        testTag = "btn_quick_reports",
                        onClick = onNavigateToReports,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Recent Member Collection Status Overview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Collection Status (${stats.currentMonth})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                TextButton(onClick = onNavigateToCollection) {
                    Text("View All", color = PurplePrimary, fontSize = 13.sp)
                }
            }
        }

        items(memberStatuses.take(5)) { status ->
            Card(
                onClick = onNavigateToCollection,
                modifier = Modifier.fillMaxWidth().testTag("status_item_${status.member.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(PurpleContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = status.member.name.take(1).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = PurplePrimary,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = status.member.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = status.member.mobile,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    val isPaid = status.collection?.isPaid == true
                    Surface(
                        color = if (isPaid) PaidGreenContainer else UnpaidRedContainer,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isPaid) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (isPaid) PaidGreen else UnpaidRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPaid) "Paid" else "Pending",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPaid) PaidGreen else UnpaidRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    icon: ImageVector,
    color: Color,
    containerColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
    }
}
