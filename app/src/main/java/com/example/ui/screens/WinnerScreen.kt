package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MemberEntity
import com.example.data.WinnerEntity
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WinnerScreen(
    members: List<MemberEntity>,
    allWinners: List<WinnerEntity>,
    selectedMonth: String,
    availableMonths: List<String>,
    currentWinner: WinnerEntity?,
    onMonthSelected: (String) -> Unit,
    onSaveWinner: (String, Long, String, Double, String, String) -> Unit
) {
    var monthDropdownExpanded by remember { mutableStateOf(false) }
    var showDrawWinnerDialog by remember { mutableStateOf(false) }

    fun formatRs(amount: Double): String {
        return "Rs. " + NumberFormat.getNumberInstance(Locale.US).format(amount.toLong())
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDrawWinnerDialog = true },
                icon = { Icon(Icons.Default.Casino, contentDescription = "Draw / Declare Winner") },
                text = { Text(if (currentWinner == null) "Draw Winner" else "Update Winner") },
                containerColor = GoldWinner,
                contentColor = Color.White,
                modifier = Modifier.testTag("draw_winner_fab")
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
            // Header & Month Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Committee Winner Draw",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Lucky Draw & Prize Distribution",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }

                Box {
                    Button(
                        onClick = { monthDropdownExpanded = true },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldWinnerContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = selectedMonth,
                            color = GoldWinner,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = GoldWinner)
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

            Spacer(modifier = Modifier.height(16.dp))

            // Current Month Winner Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("winner_hero_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFF8F00), Color(0xFFFF6F00))
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Winner for $selectedMonth",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.9f)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        if (currentWinner != null) {
                            Text(
                                text = currentWinner.memberName,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Prize Amount: ${formatRs(currentWinner.amount)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldWinner,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Win Date: ${currentWinner.winDate} ${if (currentWinner.notes.isNotBlank()) "• " + currentWinner.notes else ""}",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        } else {
                            Text(
                                text = "No Winner Declared",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Total Committee Pot: ${formatRs((members.size * 10000.0))}",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { showDrawWinnerDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    Icons.Default.Casino,
                                    contentDescription = null,
                                    tint = GoldWinner,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Conduct Lucky Draw Now",
                                    color = GoldWinner,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Previous Committee Winners Log",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (allWinners.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No past winners recorded yet", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(allWinners, key = { it.id }) { winner ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(GoldWinnerContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.MilitaryTech,
                                            contentDescription = null,
                                            tint = GoldWinner,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(
                                            text = winner.memberName,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${winner.monthYear} • Won ${formatRs(winner.amount)}",
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Surface(
                                    color = PurpleContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = winner.winDate,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = PurplePrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Draw Winner Dialog with Lucky Draw Animation!
    if (showDrawWinnerDialog) {
        DrawWinnerDialog(
            members = members,
            pastWinners = allWinners,
            initialMonth = selectedMonth,
            availableMonths = availableMonths,
            onDismiss = { showDrawWinnerDialog = false },
            onSaveWinner = { month, memberId, memberName, amount, winDate, notes ->
                onSaveWinner(month, memberId, memberName, amount, winDate, notes)
                showDrawWinnerDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawWinnerDialog(
    members: List<MemberEntity>,
    pastWinners: List<WinnerEntity>,
    initialMonth: String,
    availableMonths: List<String>,
    onDismiss: () -> Unit,
    onSaveWinner: (String, Long, String, Double, String, String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var selectedMonth by remember { mutableStateOf(initialMonth) }
    var selectedMember by remember { mutableStateOf<MemberEntity?>(members.firstOrNull()) }
    var prizeAmountText by remember { mutableStateOf((members.size * 10000.0).toLong().toString()) }
    var winDate by remember { mutableStateOf("2026-07-26") }
    var notes by remember { mutableStateOf("Lucky Draw Winner") }

    var isSpinning by remember { mutableStateOf(false) }
    var spunNameDisplay by remember { mutableStateOf("") }

    var memberDropdownExpanded by remember { mutableStateOf(false) }
    var monthDropdownExpanded by remember { mutableStateOf(false) }

    // Exclude members who have already won
    val pastWinnerMemberIds = pastWinners.map { it.memberId }.toSet()
    val eligibleMembers = remember(members, pastWinnerMemberIds) {
        val eligible = members.filter { it.id !in pastWinnerMemberIds }
        if (eligible.isEmpty()) members else eligible
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = GoldWinner)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Select / Draw Winner", fontWeight = FontWeight.Bold, color = GoldWinner)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Month Selector
                Text("Month:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { monthDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth()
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

                // Random Lucky Draw Feature
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldWinnerContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (spunNameDisplay.isNotBlank()) {
                            Text(
                                text = spunNameDisplay,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldWinner
                            )
                        } else {
                            Text(
                                text = "Fair Committee Lucky Draw",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                if (eligibleMembers.isNotEmpty()) {
                                    coroutineScope.launch {
                                        isSpinning = true
                                        for (i in 1..20) {
                                            val randomM = eligibleMembers.random()
                                            spunNameDisplay = "🎲 ${randomM.name}"
                                            delay(100)
                                        }
                                        val finalWinner = eligibleMembers.random()
                                        selectedMember = finalWinner
                                        spunNameDisplay = "🎉 Selected: ${finalWinner.name}"
                                        isSpinning = false
                                    }
                                }
                            },
                            enabled = !isSpinning && eligibleMembers.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldWinner)
                        ) {
                            Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSpinning) "Spinning..." else "Random Spin Draw")
                        }
                    }
                }

                // Manual Member Select Dropdown
                Text("Select Winner Member:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { memberDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedMember?.name ?: "Select Member", color = TextPrimary)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }

                    DropdownMenu(
                        expanded = memberDropdownExpanded,
                        onDismissRequest = { memberDropdownExpanded = false }
                    ) {
                        eligibleMembers.forEach { m ->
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

                // Prize Amount
                OutlinedTextField(
                    value = prizeAmountText,
                    onValueChange = { prizeAmountText = it },
                    label = { Text("Prize Amount (Rs.)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("prize_amount_input")
                )

                OutlinedTextField(
                    value = winDate,
                    onValueChange = { winDate = it },
                    label = { Text("Win Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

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
                    val member = selectedMember
                    if (member != null) {
                        val amount = prizeAmountText.toDoubleOrNull() ?: (members.size * 10000.0)
                        onSaveWinner(selectedMonth, member.id, member.name, amount, winDate, notes)
                    }
                },
                enabled = selectedMember != null,
                colors = ButtonDefaults.buttonColors(containerColor = GoldWinner)
            ) {
                Text("Save Winner")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
