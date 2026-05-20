package com.chartr.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chartr.app.domain.model.TicketStatus
import com.chartr.app.ui.components.PassDetailCard
import com.chartr.app.ui.components.TicketDetailCard
import com.chartr.app.ui.theme.*
import com.chartr.app.viewmodel.MainViewModel

// ─────────────────────────────────────────────────────────────────────────────
// TICKET DETAIL SCREEN
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun TicketDetailScreen(ticketId: String, vm: MainViewModel, onBack: () -> Unit, onHome: () -> Unit) {
    val tickets by vm.tickets.collectAsState()
    val ticket  = tickets.find { it.id == ticketId } ?: return

    val bgColor = if (ticket.isAC) BlueAC else OrangeNonAC

    Box(
        Modifier.fillMaxSize().background(bgColor)
    ) {
        Column(Modifier.fillMaxSize()) {
            // Top bar
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp).statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Issue with ticket?", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                TextButton(onClick = onHome) {
                    Text("View all tickets", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Ticket card
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    TicketDetailCard(ticket = ticket)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PASS DETAIL SCREEN
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun PassDetailScreen(passId: String, vm: MainViewModel, onBack: () -> Unit, onHome: () -> Unit) {
    val passes by vm.passes.collectAsState()
    val pass   = passes.find { it.id == passId } ?: return

    val bgColor = if (pass.isCurrentlyValid) PassGreen else PassRed

    Box(Modifier.fillMaxSize().background(bgColor)) {
        Column(Modifier.fillMaxSize()) {
            // Top bar
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp).statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.Close, null, tint = Color.White)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Issue with pass?", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                TextButton(onClick = onHome) {
                    Text("All passes", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Pass card
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    PassDetailCard(pass = pass)
                }

                // DTC note
                Spacer(Modifier.height(16.dp))
                Box(
                    Modifier.padding(horizontal = 20.dp)
                        .background(Color.White.copy(0.15f), androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("This pass is valid in DTC buses only.", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
