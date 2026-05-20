package com.chartr.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chartr.app.domain.model.*
import com.chartr.app.ui.theme.*
import com.chartr.app.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    vm: MainViewModel,
    onBookTicket: () -> Unit,
    onBuyPass: () -> Unit,
    onTicketClick: (String) -> Unit,
    onPassClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    val user     by vm.user.collectAsState()
    val tickets  by vm.tickets.collectAsState()
    val passes   by vm.passes.collectAsState()
    var tab      by remember { mutableIntStateOf(0) }
    var showAdd  by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = NavBg,
                tonalElevation = 0.dp
            ) {
                listOf(
                    Triple("Home",       Icons.Filled.Home,            Icons.Outlined.Home),
                    Triple("Ticket",     Icons.Filled.ConfirmationNum, Icons.Outlined.ConfirmationNum),
                    Triple("Pass",       Icons.Filled.CardMembership,  Icons.Outlined.CardMembership),
                    Triple("My Tickets", Icons.Filled.ReceiptLong,     Icons.Outlined.ReceiptLong),
                    Triple("Profile",    Icons.Filled.Person,          Icons.Outlined.Person),
                ).forEachIndexed { i, (label, selIcon, unselIcon) ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick  = {
                            when (i) {
                                1 -> onBookTicket()
                                2 -> onBuyPass()
                                else -> tab = i
                            }
                        },
                        icon = {
                            Icon(if (tab == i) selIcon else unselIcon, contentDescription = label,
                                modifier = Modifier.size(22.dp))
                        },
                        label = { Text(label, fontSize = 9.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = Green,
                            selectedTextColor   = Green,
                            unselectedIconColor = Color(0xFF9E9E9E),
                            unselectedTextColor = Color(0xFF9E9E9E),
                            indicatorColor      = Green.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                0 -> DashboardTab(user, tickets, passes, onBookTicket, onBuyPass,
                        onTicketClick, onPassClick, onAddMoney = { showAdd = true })
                3 -> MyTicketsTab(tickets, passes, onTicketClick, onPassClick)
                4 -> ProfileTab(user, onAddMoney = { showAdd = true }, onLogout = onLogout)
            }
        }
    }

    if (showAdd) {
        AddMoneySheet(onDismiss = { showAdd = false }) { amount ->
            vm.addMoney(amount)
            showAdd = false
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// DASHBOARD TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun DashboardTab(
    user: com.chartr.app.domain.model.User?,
    tickets: List<BusTicket>,
    passes: List<BusPass>,
    onBookTicket: () -> Unit,
    onBuyPass: () -> Unit,
    onTicketClick: (String) -> Unit,
    onPassClick: (String) -> Unit,
    onAddMoney: () -> Unit
) {
    val activeTickets = tickets.filter { it.status == TicketStatus.VALID }
    val activePasses  = passes.filter  { it.isCurrentlyValid }

    LazyColumn(Modifier.fillMaxSize().background(Background)) {
        item {
            // Header
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Green, DarkGreen)))
                    .padding(top = 36.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
            ) {
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(34.dp).background(Color.White.copy(0.25f), RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Default.DirectionsBus, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                            Spacer(Modifier.width(8.dp))
                            Text("chartr", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color.White)
                        }
                        Box(
                            Modifier.background(Color.White.copy(0.2f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.AccountBalanceWallet, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("₹${"%.2f".format(user?.walletBalance ?: 0.0)}", color = Color.White,
                                    fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Hello, ${user?.name?.split(" ")?.firstOrNull() ?: "Traveller"} 👋",
                        color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    Text("Where are you travelling today?", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
            }
        }

        item {
            // Quick actions
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction(icon = Icons.Outlined.ConfirmationNum, label = "Book\nTicket",
                    color = Color(0xFF1565C0), modifier = Modifier.weight(1f), onClick = onBookTicket)
                QuickAction(icon = Icons.Outlined.CardMembership, label = "Buy\nPass",
                    color = Color(0xFF6A1B9A), modifier = Modifier.weight(1f), onClick = onBuyPass)
                QuickAction(icon = Icons.Outlined.ReceiptLong, label = "History",
                    color = Color(0xFFE65100), modifier = Modifier.weight(1f), onClick = {})
                QuickAction(icon = Icons.Outlined.AccountBalanceWallet, label = "Add\nMoney",
                    color = Color(0xFF00796B), modifier = Modifier.weight(1f), onClick = onAddMoney)
            }
        }

        if (activePasses.isNotEmpty()) {
            item { SectionHeader("Active Passes") }
            items(activePasses.take(2)) { pass ->
                PassListItem(pass = pass, onClick = { onPassClick(pass.id) })
            }
        }

        if (activeTickets.isNotEmpty()) {
            item { SectionHeader("Active Tickets") }
            items(activeTickets.take(3)) { ticket ->
                TicketListItem(ticket = ticket, onClick = { onTicketClick(ticket.id) })
            }
        }

        if (activeTickets.isEmpty() && activePasses.isEmpty()) {
            item { EmptyState(onBookTicket) }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
fun QuickAction(icon: ImageVector, label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(38.dp).background(color.copy(0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = TextDark,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 13.sp)
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Row(Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
    }
    Spacer(Modifier.height(6.dp))
}

@Composable
fun TicketListItem(ticket: BusTicket, onClick: () -> Unit) {
    val barColor = if (ticket.isAC) BlueAC else OrangeNonAC
    val sdf = SimpleDateFormat("dd MMM yy, hh:mm a", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row {
            Box(Modifier.width(6.dp).height(80.dp).background(barColor,
                RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)))
            Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Route ${ticket.busRoute}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = barColor)
                    Text("${ticket.startStop} → ${ticket.endStop}", fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp, color = TextDark, maxLines = 1)
                    Text(sdf.format(Date(ticket.bookingTime)), fontSize = 10.sp, color = TextGrey)
                }
                Column(horizontalAlignment = Alignment.End) {
                    StatusBadge(ticket.status == TicketStatus.VALID)
                    Spacer(Modifier.height(4.dp))
                    Text("₹${"%.0f".format(ticket.fare)}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = TextDark)
                }
            }
        }
    }
}

@Composable
fun PassListItem(pass: BusPass, onClick: () -> Unit) {
    val isValid = pass.isCurrentlyValid
    val sdf = SimpleDateFormat("dd MMM yy", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row {
            Box(Modifier.width(6.dp).height(80.dp)
                .background(if (isValid) PassGreen else PassRed,
                    RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)))
            Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(pass.passType.label, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextDark)
                    Text(pass.passengerName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextDark)
                    Text("Valid till: ${sdf.format(Date(pass.validityTime))}", fontSize = 10.sp, color = TextGrey)
                }
                Column(horizontalAlignment = Alignment.End) {
                    StatusBadge(isValid)
                    Spacer(Modifier.height(4.dp))
                    Text("₹${"%.0f".format(pass.fare)}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = TextDark)
                }
            }
        }
    }
}

@Composable
fun StatusBadge(isValid: Boolean) {
    Box(
        Modifier.background(
            if (isValid) LightGreen else Color.Red.copy(0.1f),
            RoundedCornerShape(20.dp)
        ).padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(if (isValid) "VALID" else "INVALID", fontSize = 9.sp, fontWeight = FontWeight.Bold,
            color = if (isValid) Green else Color.Red)
    }
}

@Composable
fun EmptyState(onBook: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Outlined.DirectionsBus, contentDescription = null,
            modifier = Modifier.size(72.dp), tint = TextGrey.copy(0.4f))
        Spacer(Modifier.height(16.dp))
        Text("No active tickets or passes", fontSize = 15.sp, color = TextGrey, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        Text("Book a ticket or buy a pass to get started", fontSize = 12.sp, color = TextGrey)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onBook, shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green)) {
            Text("Book Now", fontWeight = FontWeight.SemiBold)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// MY TICKETS TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun MyTicketsTab(tickets: List<BusTicket>, passes: List<BusPass>,
                 onTicketClick: (String) -> Unit, onPassClick: (String) -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Active Tickets", "Past Tickets", "Active Passes", "Past Passes")

    Column(Modifier.fillMaxSize().background(Background)) {
        // AppBar
        Box(Modifier.fillMaxWidth().background(Color.White).padding(top = 36.dp, start = 16.dp, end = 16.dp, bottom = 12.dp)) {
            Text("My Tickets & Passes", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = TextDark)
        }
        ScrollableTabRow(selectedTabIndex = selectedTab, containerColor = Color.White,
            contentColor = Green, edgePadding = 0.dp) {
            tabs.forEachIndexed { i, title ->
                Tab(selected = selectedTab == i, onClick = { selectedTab = i },
                    text = { Text(title, fontSize = 11.sp, fontWeight = if (selectedTab == i) FontWeight.Bold else FontWeight.Normal) })
            }
        }

        val listItems: List<Any> = when (selectedTab) {
            0 -> tickets.filter { it.status == TicketStatus.VALID }
            1 -> tickets.filter { it.status == TicketStatus.INVALID }
            2 -> passes.filter  { it.isCurrentlyValid }
            3 -> passes.filter  { !it.isCurrentlyValid }
            else -> emptyList()
        }

        if (listItems.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nothing here yet", color = TextGrey, fontSize = 14.sp)
            }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 12.dp)) {
                items(listItems) { item ->
                    when (item) {
                        is BusTicket -> TicketListItem(item) { onTicketClick(item.id) }
                        is BusPass   -> PassListItem(item)   { onPassClick(item.id) }
                    }
                }
                item { Spacer(Modifier.height(40.dp)) }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PROFILE TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ProfileTab(user: com.chartr.app.domain.model.User?, onAddMoney: () -> Unit, onLogout: () -> Unit) {
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize().background(Background), contentPadding = PaddingValues(16.dp)) {
        item { Spacer(Modifier.height(36.dp)) }
        item {
            // Profile card
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Green, DarkGreen)))
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        Modifier.size(72.dp).background(Color.White.copy(0.3f), RoundedCornerShape(36.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(user?.name?.take(1)?.uppercase() ?: "U",
                            fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = Color.White)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(user?.name ?: "", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                    Text(user?.phone ?: "", fontSize = 14.sp, color = Color.White.copy(0.85f))
                    Text("Age: ${user?.age ?: ""}", fontSize = 13.sp, color = Color.White.copy(0.75f))
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    ProfileRow(icon = Icons.Outlined.AccountBalanceWallet, label = "Wallet Balance",
                        value = "₹${"%.2f".format(user?.walletBalance ?: 0.0)}", valueColor = Green)
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    ProfileAction(icon = Icons.Outlined.AddCircle, label = "Add Money to Wallet",
                        color = Green, onClick = onAddMoney)
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    ProfileAction(icon = Icons.Outlined.Logout, label = "Logout",
                        color = Color.Red, onClick = { showLogoutConfirm = true })
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Logout?", fontWeight = FontWeight.Bold) },
            text  = { Text("Are you sure you want to logout?") },
            confirmButton = {
                Button(onClick = { showLogoutConfirm = false; onLogout() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun ProfileRow(icon: ImageVector, label: String, value: String, valueColor: Color = TextDark) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = TextGrey, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 14.sp, color = TextDark, modifier = Modifier.weight(1f))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
fun ProfileAction(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 14.sp, color = if (color == Color.Red) Color.Red else TextDark,
            fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextGrey.copy(0.5f))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ADD MONEY SHEET
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMoneySheet(onDismiss: () -> Unit, onAdd: (Double) -> Unit) {
    var amount by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(Modifier.padding(24.dp)) {
            Text("Add Money to Wallet", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(50, 100, 200, 500).forEach { amt ->
                    OutlinedButton(onClick = { amount = amt.toString() },
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Green),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                        Text("₹$amt", color = Green, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = amount, onValueChange = { amount = it },
                placeholder = { Text("Enter amount") },
                prefix = { Text("₹ ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Green, unfocusedBorderColor = Divider))
            Spacer(Modifier.height(20.dp))
            Button(onClick = {
                val d = amount.toDoubleOrNull()
                if (d != null && d > 0) onAdd(d)
            }, modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green)) {
                Text("Add Money", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
