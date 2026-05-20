package com.chartr.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chartr.app.ui.theme.*
import com.chartr.app.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookTicketScreen(vm: MainViewModel, onBack: () -> Unit, onBooked: (String) -> Unit) {
    var busRoute     by remember { mutableStateOf("") }
    var busReg       by remember { mutableStateOf("") }
    var startStop    by remember { mutableStateOf("") }
    var endStop      by remember { mutableStateOf("") }
    var fare         by remember { mutableStateOf("") }
    var ticketCount  by remember { mutableIntStateOf(1) }
    var isAC         by remember { mutableStateOf(false) }
    var loading      by remember { mutableStateOf(false) }
    var errorMsg     by remember { mutableStateOf("") }

    val user by vm.user.collectAsState()
    val totalFare  = (fare.toDoubleOrNull() ?: 0.0) * ticketCount
    val totalPaid  = totalFare + 0.5

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Ticket", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                actions = {
                    Box(Modifier.background(LightGreen, RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text("₹${"%.2f".format(user?.walletBalance ?: 0.0)}",
                            color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().background(Background)
                .verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            // AC / Non-AC toggle
            Row(
                Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                BusTypeBtn(selected = !isAC, label = "Non-AC", color = OrangeNonAC,
                    modifier = Modifier.weight(1f), onClick = { isAC = false })
                BusTypeBtn(selected = isAC, label = "AC Bus", color = BlueAC,
                    modifier = Modifier.weight(1f), onClick = { isAC = true })
            }
            Spacer(Modifier.height(14.dp))

            // Bus details card
            BookCard {
                BookField("Bus Route Number", "e.g. 822", busRoute, Icons.Outlined.Route,
                    onValueChange = { busRoute = it.uppercase() })
                Spacer(Modifier.height(14.dp))
                BookField("Bus Registration", "e.g. DL1PD4878", busReg, Icons.Outlined.DirectionsBus,
                    onValueChange = { busReg = it.uppercase() })
            }
            Spacer(Modifier.height(12.dp))

            // Stops card
            BookCard {
                BookField("Starting Stop", "e.g. Delhi Gate Najafgarh", startStop, Icons.Outlined.TripOrigin,
                    onValueChange = { startStop = it })
                Spacer(Modifier.height(4.dp))
                Icon(Icons.Default.KeyboardArrowDown, null,
                    tint = TextGrey.copy(0.5f), modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(4.dp))
                BookField("Ending Stop", "e.g. Nangli Dairy", endStop, Icons.Outlined.LocationOn,
                    onValueChange = { endStop = it })
            }
            Spacer(Modifier.height(12.dp))

            // Fare & count
            BookCard {
                BookField("Fare per Ticket (₹)", "e.g. 10", fare, Icons.Outlined.CurrencyRupee,
                    onValueChange = { fare = it }, keyboardType = KeyboardType.Decimal)
                Spacer(Modifier.height(14.dp))
                Text("Number of Tickets", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextDark)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CounterBtn(Icons.Default.Remove) { if (ticketCount > 1) ticketCount-- }
                    Text("$ticketCount", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp,
                        modifier = Modifier.padding(horizontal = 20.dp))
                    CounterBtn(Icons.Default.Add) { if (ticketCount < 6) ticketCount++ }
                }
            }
            Spacer(Modifier.height(12.dp))

            // Fare summary
            Box(Modifier.fillMaxWidth().background(LightGreen, RoundedCornerShape(14.dp)).padding(16.dp)) {
                Column {
                    FareRow("Fare × $ticketCount", "₹${"%.2f".format(totalFare)}")
                    Spacer(Modifier.height(6.dp))
                    FareRow("Convenience Fee", "₹0.50")
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Green.copy(0.2f))
                    FareRow("Total", "₹${"%.2f".format(totalPaid)}", bold = true)
                }
            }

            if (errorMsg.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(errorMsg, color = Color.Red, fontSize = 13.sp)
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    when {
                        busRoute.isBlank() -> errorMsg = "Enter bus route number"
                        busReg.isBlank()   -> errorMsg = "Enter bus registration"
                        startStop.isBlank()-> errorMsg = "Enter starting stop"
                        endStop.isBlank()  -> errorMsg = "Enter ending stop"
                        fare.toDoubleOrNull() == null || fare.toDouble() <= 0 -> errorMsg = "Enter valid fare"
                        (user?.walletBalance ?: 0.0) < totalPaid -> errorMsg = "Insufficient wallet balance"
                        else -> {
                            errorMsg = ""
                            loading = true
                            vm.bookTicket(busRoute, busReg, startStop, endStop,
                                fare.toDouble(), ticketCount, isAC) { ticket ->
                                loading = false
                                onBooked(ticket.id)
                            }
                        }
                    }
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green)
            ) {
                if (loading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                else Text("Book & Pay ₹${"%.2f".format(totalPaid)}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun BusTypeBtn(selected: Boolean, label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.background(if (selected) color else Color.Transparent, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick).padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp,
            color = if (selected) Color.White else TextGrey)
    }
}

@Composable
fun BookCard(content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun BookField(label: String, hint: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
              onValueChange: (String) -> Unit, keyboardType: KeyboardType = KeyboardType.Text) {
    Text(label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextDark)
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        placeholder = { Text(hint, color = TextGrey, fontSize = 13.sp) },
        leadingIcon = { Icon(icon, null, tint = Green, modifier = Modifier.size(18.dp)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Green, unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = Background, unfocusedContainerColor = Background)
    )
}

@Composable
fun CounterBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        Modifier.size(36.dp).background(LightGreen, RoundedCornerShape(10.dp)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = Green, modifier = Modifier.size(20.dp)) }
}

@Composable
fun FareRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = if (bold) TextDark else TextGrey,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontSize = 13.sp, color = if (bold) Green else TextDark,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Medium)
    }
}
