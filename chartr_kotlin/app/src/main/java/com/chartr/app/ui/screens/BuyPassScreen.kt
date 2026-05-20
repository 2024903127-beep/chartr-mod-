package com.chartr.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chartr.app.domain.model.PassType
import com.chartr.app.ui.theme.*
import com.chartr.app.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyPassScreen(vm: MainViewModel, onBack: () -> Unit, onBought: (String) -> Unit) {
    val user by vm.user.collectAsState()
    var selectedPass  by remember { mutableStateOf(PassType.NON_AC_DAILY_40) }
    var passengerName by remember { mutableStateOf(user?.name ?: "") }
    var passengerAge  by remember { mutableStateOf(user?.age?.toString() ?: "") }
    var loading       by remember { mutableStateOf(false) }
    var errorMsg      by remember { mutableStateOf("") }

    LaunchedEffect(user) {
        if (passengerName.isEmpty()) passengerName = user?.name ?: ""
        if (passengerAge.isEmpty())  passengerAge  = user?.age?.toString() ?: ""
    }

    val price = selectedPass.price
    val total = price + 1.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buy Pass", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) },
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
            Text("Select Pass Type", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(12.dp))

            PassOption(type = PassType.NON_AC_DAILY_40,
                subtitle = "Valid till midnight • Non-AC buses",
                icon = Icons.Default.DirectionsBus, color = Color(0xFFE65100),
                selected = selectedPass == PassType.NON_AC_DAILY_40,
                onClick = { selectedPass = PassType.NON_AC_DAILY_40 })
            Spacer(Modifier.height(10.dp))

            PassOption(type = PassType.AC_DAILY_50,
                subtitle = "Valid till midnight • AC buses only",
                icon = Icons.Default.AcUnit, color = Color(0xFF1565C0),
                selected = selectedPass == PassType.AC_DAILY_50,
                onClick = { selectedPass = PassType.AC_DAILY_50 })
            Spacer(Modifier.height(10.dp))

            PassOption(type = PassType.MONTHLY_1000,
                subtitle = "Valid for 30 days • All buses",
                icon = Icons.Default.CalendarMonth, color = Color(0xFF6A1B9A),
                selected = selectedPass == PassType.MONTHLY_1000,
                onClick = { selectedPass = PassType.MONTHLY_1000 })

            Spacer(Modifier.height(20.dp))
            Text("Passenger Details", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(12.dp))

            BookCard {
                BookField("Passenger Name", "Full name", passengerName, Icons.Outlined.Person,
                    onValueChange = { passengerName = it })
                Spacer(Modifier.height(14.dp))
                BookField("Passenger Age", "Age", passengerAge, Icons.Outlined.Cake,
                    onValueChange = { if (it.length <= 3) passengerAge = it }, keyboardType = KeyboardType.Number)
            }

            Spacer(Modifier.height(14.dp))

            Box(Modifier.fillMaxWidth().background(LightGreen, RoundedCornerShape(14.dp)).padding(16.dp)) {
                Column {
                    FareRow("Pass Price", "₹${"%.2f".format(price)}")
                    Spacer(Modifier.height(6.dp))
                    FareRow("Convenience Fee", "₹1.00")
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Green.copy(0.2f))
                    FareRow("Total", "₹${"%.2f".format(total)}", bold = true)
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
                        passengerName.isBlank() -> errorMsg = "Enter passenger name"
                        passengerAge.toIntOrNull() == null -> errorMsg = "Enter valid age"
                        (user?.walletBalance ?: 0.0) < total -> errorMsg = "Insufficient wallet balance"
                        else -> {
                            errorMsg = ""
                            loading = true
                            vm.buyPass(selectedPass, passengerName.trim(), passengerAge.toInt()) { pass ->
                                loading = false
                                onBought(pass.id)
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
                else Text("Buy Pass ₹${"%.2f".format(total)}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun PassOption(type: PassType, subtitle: String, icon: ImageVector, color: Color,
               selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .background(if (selected) color.copy(0.08f) else Color.White, RoundedCornerShape(14.dp))
            .border(if (selected) 2.dp else 1.dp, if (selected) color else Divider, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick).padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(color.copy(0.12f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(type.label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                Text(subtitle, fontSize = 11.sp, color = TextGrey)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("₹${"%.0f".format(type.price)}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = color)
                if (selected) Icon(Icons.Default.CheckCircle, null, tint = color, modifier = Modifier.size(16.dp))
            }
        }
    }
}
