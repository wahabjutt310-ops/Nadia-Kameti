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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MemberEntity
import com.example.ui.MemberCollectionStatus
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    members: List<MemberEntity>,
    memberStatuses: List<MemberCollectionStatus>,
    selectedMonth: String,
    availableMonths: List<String>,
    onMonthSelected: (String) -> Unit,
    onSaveCollection: (Long, String, Double, Boolean, String, String, String) -> Unit,
    onTogglePaymentStatus: (Long, String, Boolean, Double, String, String, String) -> Unit
) {
    var showRecordDialog by remember { mutableStateOf(false) }
    var selectedMemberForRecord by remember { mutableStateOf<MemberEntity?>(null) }
    var monthDropdownExpanded by remember { mutableStateOf(false) }

    fun formatRs(amount: Double): String {
        return "Rs. " + NumberFormat.getNumberInstance(Locale.US).format(amount.toLong())
    }

    val paidCount = memberStatuses.count { it.collection?.isPaid == true }
    val unpaidCount = memberStatuses.size - paidCount
    val totalCollected = memberStatuses.filter { it.collection?.isPaid == true }.sumOf { it.collection?.amount ?: 10000.0 }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    selectedMemberForRecord = members.firstOrNull()
                    showRecordDialog = true
                },
                icon = { Icon(Icons.Default.AddCard, contentDescription = "Record Collection") },
                text = { Text("Record Collection") },
                containerColor = PurplePrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("record_collection_fab")
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceLight)
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Screen Header & Month Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Monthly Collections",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Installment: Rs. 10,000 / Member",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }

                // Month Dropdown
                Box {
                    Button(
                        onClick = { monthDropdownExpanded = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleContainer),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = selectedMonth,
                            color = PurplePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = PurplePrimary
                        )
                    }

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
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Monthly Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PurpleDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Collected for $selectedMonth",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = formatRs(totalCollected),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = PaidGreen,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "$paidCount Paid",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            color = UnpaidRed,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "$unpaidCount Pending",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Member Payment Statuses",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Members Status List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(memberStatuses, key = { it.member.id }) { item ->
                    CollectionMemberCard(
                        statusItem = item,
                        selectedMonth = selectedMonth,
                        onToggleStatus = { isPaid ->
                            onTogglePaymentStatus(
                                item.member.id,
                                selectedMonth,
                                isPaid,
                                10000.0,
                                "2026-07-26",
                                "Cash",
                                "Updated status"
                            )
                        },
                        onEditCollection = {
                            selectedMemberForRecord = item.member
                            showRecordDialog = true
                        }
                    )
                }
            }
        }
    }

    // Record Collection Dialog
    if (showRecordDialog && selectedMemberForRecord != null) {
        RecordCollectionDialog(
            members = members,
            initialMember = selectedMemberForRecord!!,
            initialMonth = selectedMonth,
            availableMonths = availableMonths,
            onDismiss = { showRecordDialog = false },
            onSave = { memberId, month, amount, isPaid, date, method, notes ->
                onSaveCollection(memberId, month, amount, isPaid, date, method, notes)
                showRecordDialog = false
            }
        )
    }
}

@Composable
fun CollectionMemberCard(
    statusItem: MemberCollectionStatus,
    selectedMonth: String,
    onToggleStatus: (Boolean) -> Unit,
    onEditCollection: () -> Unit
) {
    val collection = statusItem.collection
    val isPaid = collection?.isPaid == true

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isPaid) PaidGreenContainer else UnpaidRedContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = statusItem.member.name.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = if (isPaid) PaidGreen else UnpaidRed,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = statusItem.member.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Installment: Rs. 10,000",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    if (isPaid && !collection?.paymentDate.isNullOrBlank()) {
                        Text(
                            text = "Paid on: ${collection?.paymentDate} (${collection?.paymentMethod})",
                            fontSize = 11.sp,
                            color = PaidGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEditCollection) {
                    Icon(
                        Icons.Default.EditNote,
                        contentDescription = "Edit Collection Details",
                        tint = PurplePrimary
                    )
                }

                // Interactive Switch for Paid / Unpaid
                Switch(
                    checked = isPaid,
                    onCheckedChange = { onToggleStatus(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PaidGreen,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = UnpaidRed
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordCollectionDialog(
    members: List<MemberEntity>,
    initialMember: MemberEntity,
    initialMonth: String,
    availableMonths: List<String>,
    onDismiss: () -> Unit,
    onSave: (Long, String, Double, Boolean, String, String, String) -> Unit
) {
    var selectedMember by remember { mutableStateOf(initialMember) }
    var selectedMonth by remember { mutableStateOf(initialMonth) }
    var amountText by remember { mutableStateOf("10000") }
    var isPaid by remember { mutableStateOf(true) }
    var paymentDate by remember { mutableStateOf("2026-07-26") }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var notes by remember { mutableStateOf("Paid with thanks") }

    var memberDropdownExpanded by remember { mutableStateOf(false) }
    var monthDropdownExpanded by remember { mutableStateOf(false) }

    val paymentMethods = listOf("Cash", "Bank Transfer", "JazzCash", "EasyPaisa")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Save Collection Entry", fontWeight = FontWeight.Bold, color = PurplePrimary)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Member Selector
                Text("Select Member:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { memberDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedMember.name, color = TextPrimary)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }

                    DropdownMenu(
                        expanded = memberDropdownExpanded,
                        onDismissRequest = { memberDropdownExpanded = false }
                    ) {
                        members.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m.name) },
                                onClick = {
                                    selectedMember = m
                                    memberDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Month Selector
                Text("Select Month:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { monthDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedMonth, color = TextPrimary)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }

                    DropdownMenu(
                        expanded = monthDropdownExpanded,
                        onDismissRequest = { monthDropdownExpanded = false }
                    ) {
                        availableMonths.forEach { month ->
                            DropdownMenuItem(
                                text = { Text(month) },
                                onClick = {
                                    selectedMonth = month
                                    monthDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Installment Amount
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Installment Amount (Rs.)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("installment_amount_input")
                )

                // Paid / Unpaid Status Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Payment Status:", fontWeight = FontWeight.SemiBold)
                    FilterChip(
                        selected = isPaid,
                        onClick = { isPaid = !isPaid },
                        label = { Text(if (isPaid) "PAID" else "UNPAID") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PaidGreen,
                            selectedLabelColor = Color.White,
                            containerColor = UnpaidRedContainer,
                            labelColor = UnpaidRed
                        )
                    )
                }

                if (isPaid) {
                    OutlinedTextField(
                        value = paymentDate,
                        onValueChange = { paymentDate = it },
                        label = { Text("Payment Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Payment Method Chips
                    Text("Payment Method:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        paymentMethods.forEach { method ->
                            FilterChip(
                                selected = paymentMethod == method,
                                onClick = { paymentMethod = method },
                                label = { Text(method, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 10000.0
                    onSave(selectedMember.id, selectedMonth, amount, isPaid, paymentDate, paymentMethod, notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Save Collection")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
