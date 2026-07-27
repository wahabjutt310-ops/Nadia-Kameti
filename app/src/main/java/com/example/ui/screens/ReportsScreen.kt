package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CollectionEntity
import com.example.data.MemberEntity
import com.example.data.WinnerEntity
import com.example.ui.MemberCollectionStatus
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    members: List<MemberEntity>,
    memberStatuses: List<MemberCollectionStatus>,
    allCollections: List<CollectionEntity>,
    allWinners: List<WinnerEntity>,
    selectedMonth: String,
    availableMonths: List<String>,
    onMonthSelected: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Monthly", "Pending", "Member Ledger", "Receipt")

    val context = LocalContext.current

    fun formatRs(amount: Double): String {
        return "Rs. " + NumberFormat.getNumberInstance(Locale.US).format(amount.toLong())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Reports & Receipts",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Audit, Pending Reminders & Payment Vouchers",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            // Month Selector
            var monthExpanded by remember { mutableStateOf(false) }
            Box {
                FilterChip(
                    selected = true,
                    onClick = { monthExpanded = true },
                    label = { Text(selectedMonth, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurpleContainer,
                        selectedLabelColor = PurplePrimary
                    )
                )

                DropdownMenu(
                    expanded = monthExpanded,
                    onDismissRequest = { monthExpanded = false }
                ) {
                    availableMonths.forEach { month ->
                        DropdownMenuItem(
                            text = { Text(month) },
                            onClick = {
                                onMonthSelected(month)
                                monthExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tab Row
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            contentColor = PurplePrimary,
            divider = {}
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> MonthlyReportView(
                selectedMonth = selectedMonth,
                memberStatuses = memberStatuses,
                winner = allWinners.firstOrNull { it.monthYear == selectedMonth }
            )
            1 -> PendingReportView(
                selectedMonth = selectedMonth,
                memberStatuses = memberStatuses,
                onSendReminder = { member ->
                    val msg = "Dear ${member.name}, your Nadia Kameti installment of Rs. 10,000 for $selectedMonth is currently pending. Please submit it at your earliest convenience. Thank you!"
                    val url = "https://api.whatsapp.com/send?phone=${member.mobile.replace("-", "").replace(" ", "")}&text=${Uri.encode(msg)}"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                }
            )
            2 -> MemberLedgerView(
                members = members,
                allCollections = allCollections,
                allWinners = allWinners
            )
            3 -> ReceiptView(
                members = members,
                memberStatuses = memberStatuses,
                selectedMonth = selectedMonth
            )
        }
    }
}

// 1. Monthly Report View
@Composable
fun MonthlyReportView(
    selectedMonth: String,
    memberStatuses: List<MemberCollectionStatus>,
    winner: WinnerEntity?
) {
    val totalMembers = memberStatuses.size
    val paidList = memberStatuses.filter { it.collection?.isPaid == true }
    val unpaidList = memberStatuses.filter { it.collection?.isPaid != true }

    val totalCollected = paidList.sumOf { it.collection?.amount ?: 10000.0 }
    val totalPending = unpaidList.size * 10000.0

    fun formatRs(amount: Double): String {
        return "Rs. " + NumberFormat.getNumberInstance(Locale.US).format(amount.toLong())
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PurpleDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Financial Summary - $selectedMonth",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Collection", fontSize = 11.sp, color = Color.White.copy(0.7f))
                            Text(formatRs(totalCollected), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PaidGreenContainer)
                        }

                        Column {
                            Text("Total Pending", fontSize = 11.sp, color = Color.White.copy(0.7f))
                            Text(formatRs(totalPending), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = UnpaidRedContainer)
                        }

                        Column {
                            Text("Paid Ratio", fontSize = 11.sp, color = Color.White.copy(0.7f))
                            Text("${paidList.size}/$totalMembers", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GoldWinnerContainer)
                        }
                    }

                    if (winner != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color.White.copy(0.2f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "👑 Month Winner: ${winner.memberName} (${formatRs(winner.amount)})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldWinner
                        )
                    }
                }
            }
        }

        item {
            Text("Collection Breakdown", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        items(memberStatuses) { status ->
            val isPaid = status.collection?.isPaid == true
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(status.member.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(status.member.mobile, fontSize = 12.sp, color = TextSecondary)
                    }

                    Surface(
                        color = if (isPaid) PaidGreenContainer else UnpaidRedContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isPaid) "Paid Rs. 10,000" else "Pending Rs. 10,000",
                            color = if (isPaid) PaidGreen else UnpaidRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// 2. Pending Report View
@Composable
fun PendingReportView(
    selectedMonth: String,
    memberStatuses: List<MemberCollectionStatus>,
    onSendReminder: (MemberEntity) -> Unit
) {
    val pendingMembers = memberStatuses.filter { it.collection?.isPaid != true }

    if (pendingMembers.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = PaidGreen,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "All Installments Collected for $selectedMonth!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PaidGreen
                )
            }
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(
                    color = UnpaidRedContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = UnpaidRed)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${pendingMembers.size} Members have pending payments for $selectedMonth (Total: Rs. ${pendingMembers.size * 10000})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = UnpaidRed
                        )
                    }
                }
            }

            items(pendingMembers) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.member.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Mobile: ${item.member.mobile}", fontSize = 12.sp, color = TextSecondary)
                            Text("Pending: Rs. 10,000 ($selectedMonth)", fontSize = 12.sp, color = UnpaidRed, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onSendReminder(item.member) },
                            colors = ButtonDefaults.buttonColors(containerColor = PaidGreen),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Send WhatsApp", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// 3. Member Ledger View
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberLedgerView(
    members: List<MemberEntity>,
    allCollections: List<CollectionEntity>,
    allWinners: List<WinnerEntity>
) {
    var selectedMember by remember { mutableStateOf(members.firstOrNull()) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val memberCollections = remember(selectedMember, allCollections) {
        if (selectedMember != null) {
            allCollections.filter { it.memberId == selectedMember!!.id }
        } else emptyList()
    }

    val wonDetail = remember(selectedMember, allWinners) {
        if (selectedMember != null) {
            allWinners.firstOrNull { it.memberId == selectedMember!!.id }
        } else null
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Select Member to View Ledger:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { dropdownExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selectedMember?.name ?: "Select Member", fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
            }

            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false }
            ) {
                members.forEach { m ->
                    DropdownMenuItem(
                        text = { Text(m.name) },
                        onClick = {
                            selectedMember = m
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        selectedMember?.let { member ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(member.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PurplePrimary)
                    Text("Mobile: ${member.mobile} • Joined: ${member.joinDate}", fontSize = 12.sp, color = TextSecondary)
                    Text("Address: ${member.address}", fontSize = 12.sp, color = TextSecondary)

                    if (wonDetail != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = GoldWinnerContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "🏆 Committee Winner for ${wonDetail.monthYear} (Prize: Rs. ${NumberFormat.getNumberInstance().format(wonDetail.amount.toLong())})",
                                color = GoldWinner,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("Payment History:", fontWeight = FontWeight.Bold, fontSize = 14.sp)

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(memberCollections) { coll ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(coll.monthYear, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                if (coll.isPaid) {
                                    Text("Paid Date: ${coll.paymentDate} (${coll.paymentMethod})", fontSize = 11.sp, color = PaidGreen)
                                }
                            }

                            Text(
                                text = if (coll.isPaid) "PAID Rs. 10,000" else "UNPAID",
                                color = if (coll.isPaid) PaidGreen else UnpaidRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// 4. Receipt Screen (Printable Digital Voucher Preview)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptView(
    members: List<MemberEntity>,
    memberStatuses: List<MemberCollectionStatus>,
    selectedMonth: String
) {
    var selectedMember by remember { mutableStateOf(members.firstOrNull()) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val currentStatus = remember(selectedMember, memberStatuses) {
        memberStatuses.firstOrNull { it.member.id == selectedMember?.id }
    }

    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Select Member for Receipt Voucher:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { dropdownExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selectedMember?.name ?: "Select Member", fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
            }

            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false }
            ) {
                members.forEach { m ->
                    DropdownMenuItem(
                        text = { Text(m.name) },
                        onClick = {
                            selectedMember = m
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        selectedMember?.let { member ->
            val coll = currentStatus?.collection
            val isPaid = coll?.isPaid == true

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("receipt_voucher_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Receipt Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("NADIA KAMETI", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PurplePrimary)
                            Text("Payment Receipt Voucher", fontSize = 12.sp, color = TextSecondary)
                        }

                        Surface(
                            color = PurpleContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "REC-#2026-${member.id}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PurplePrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    HorizontalDivider(color = Color.LightGray)

                    Spacer(modifier = Modifier.height(14.dp))

                    // Details Grid
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Member Name:", fontSize = 13.sp, color = TextSecondary)
                        Text(member.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Mobile Number:", fontSize = 13.sp, color = TextSecondary)
                        Text(member.mobile, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Month / Cycle:", fontSize = 13.sp, color = TextSecondary)
                        Text(selectedMonth, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Installment Amount:", fontSize = 13.sp, color = TextSecondary)
                        Text("Rs. 10,000", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PurplePrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Payment Status:", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = if (isPaid) "PAID" else "PENDING",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPaid) PaidGreen else UnpaidRed
                        )
                    }

                    if (isPaid && coll != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Payment Date:", fontSize = 13.sp, color = TextSecondary)
                            Text(coll.paymentDate, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Payment Method:", fontSize = 13.sp, color = TextSecondary)
                            Text(coll.paymentMethod, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    HorizontalDivider(color = Color.LightGray)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Signature / Stamp Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("Issued By:", fontSize = 10.sp, color = TextSecondary)
                            Text("Nadia (Organizer)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PurplePrimary)
                        }

                        Box(
                            modifier = Modifier
                                .border(1.dp, PurplePrimary, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("STAMP & SIGNED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PurplePrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Button(
                onClick = {
                    val shareMsg = "Nadia Kameti Receipt\nReceipt #: REC-#2026-${member.id}\nMember: ${member.name}\nMonth: $selectedMonth\nAmount: Rs. 10,000\nStatus: ${if (isPaid) "PAID" else "PENDING"}\nThank you!"
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, shareMsg)
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share Receipt"))
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Digital Receipt Voucher")
            }
        }
    }
}
