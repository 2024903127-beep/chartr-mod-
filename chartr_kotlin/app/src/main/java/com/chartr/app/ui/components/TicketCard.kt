package com.chartr.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chartr.app.domain.model.BusTicket
import com.chartr.app.domain.model.TicketStatus
import com.chartr.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TicketDetailCard(ticket: BusTicket) {
    var showQr by remember { mutableStateOf(false) }
    val isValid = ticket.status == TicketStatus.VALID
    val sdf = SimpleDateFormat("dd MMM, yy | hh:mm a", Locale.getDefault())

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // ── Card body ─────────────────────────────────────────────────────
            Column(Modifier.padding(20.dp)) {

                // Header
                Text(
                    "Transport Dept. of Delhi",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextDark,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))

                // Registration & paid
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(ticket.busRegistration, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TextDark)
                    Text("₹${"%.2f".format(ticket.paid)}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                }

                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Divider)

                // Content with INVALID stamp overlay
                Box {
                    Column {
                        // Route & Fare
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column {
                                Text("Bus Route", fontSize = 11.sp, color = TextGrey)
                                Text(ticket.busRoute, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = TextDark)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Fare", fontSize = 11.sp, color = TextGrey)
                                Text("₹${"%.1f".format(ticket.fare)}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                            }
                        }
                        Spacer(Modifier.height(12.dp))

                        // Booking Time & Ticket count
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column {
                                Text("Booking Time", fontSize = 11.sp, color = TextGrey)
                                Text(sdf.format(Date(ticket.bookingTime)), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextDark)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Tickets", fontSize = 11.sp, color = TextGrey)
                                Text("${ticket.ticketCount}", fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = TextDark)
                            }
                        }
                        Spacer(Modifier.height(12.dp))

                        Text("Starting stop", fontSize = 11.sp, color = TextGrey)
                        Text(ticket.startStop, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextDark)
                        Spacer(Modifier.height(10.dp))

                        Text("Ending stop", fontSize = 11.sp, color = TextGrey)
                        Text(ticket.endStop, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextDark)
                        Spacer(Modifier.height(12.dp))

                        Text(ticket.transactionId, fontSize = 11.sp, color = TextGrey,
                            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                    }

                    // INVALID stamp
                    if (!isValid) {
                        Box(
                            Modifier.matchParentSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier
                                    .rotate(-20f)
                                    .border(3.5.dp, StampRed.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    "INVALID",
                                    color = StampRed.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 36.sp,
                                    letterSpacing = 4.sp
                                )
                            }
                        }
                    }
                }
            }

            // ── Dashed divider ────────────────────────────────────────────────
            DashedDivider()

            // ── QR Section ────────────────────────────────────────────────────
            Column(Modifier.padding(16.dp)) {
                if (showQr) {
                    // Simple QR placeholder (real QR needs zxing lib)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.QrCode2, contentDescription = null,
                            modifier = Modifier.size(130.dp), tint = TextDark)
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Show QR button
                OutlinedButton(
                    onClick = { showQr = !showQr },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = LightGreen,
                        contentColor = Green
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Green.copy(alpha = 0.4f))
                ) {
                    Icon(if (showQr) Icons.Default.QrCode2 else Icons.Default.QrCode,
                        contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (showQr) "Hide QR code" else "Show QR code",
                        fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }

                Spacer(Modifier.height(12.dp))
                OndcNetworkLogo()
            }
        }
    }
}

@Composable
fun PassDetailCard(pass: com.chartr.app.domain.model.BusPass) {
    var showQr by remember { mutableStateOf(false) }
    val isValid = pass.isCurrentlyValid
    val sdf = SimpleDateFormat("dd MMM, yy | hh:mm a", Locale.getDefault())

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Column(Modifier.padding(20.dp)) {
                Text("Transport Dept. of Delhi",
                    fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(pass.passType.label, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp,
                        color = TextDark, modifier = Modifier.weight(1f))
                    Text("₹${"%.1f".format(pass.paid)}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                }

                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Divider)

                Box {
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column {
                                Text("Passenger Name", fontSize = 11.sp, color = TextGrey)
                                Text(pass.passengerName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Fare", fontSize = 11.sp, color = TextGrey)
                                Text("₹${"%.1f".format(pass.fare)}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                            }
                        }
                        Spacer(Modifier.height(12.dp))

                        Text("Passenger Age", fontSize = 11.sp, color = TextGrey)
                        Text("${pass.passengerAge}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                        Spacer(Modifier.height(12.dp))

                        Text("Booking Time", fontSize = 11.sp, color = TextGrey)
                        Text(sdf.format(Date(pass.bookingTime)), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextDark)
                        Spacer(Modifier.height(12.dp))

                        Text("Validity Time", fontSize = 11.sp, color = TextGrey)
                        Text(sdf.format(Date(pass.validityTime)), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextDark)
                        Spacer(Modifier.height(12.dp))

                        Text(pass.transactionId, fontSize = 11.sp, color = TextGrey,
                            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                    }

                    if (!isValid) {
                        Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                            Box(
                                Modifier
                                    .rotate(-20f)
                                    .border(3.5.dp, StampRed.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text("INVALID", color = StampRed.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Black, fontSize = 36.sp, letterSpacing = 4.sp)
                            }
                        }
                    }
                }
            }

            DashedDivider()

            Column(Modifier.padding(16.dp)) {
                if (showQr) {
                    Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.QrCode2, contentDescription = null,
                            modifier = Modifier.size(130.dp), tint = TextDark)
                    }
                    Spacer(Modifier.height(10.dp))
                }
                OutlinedButton(
                    onClick = { showQr = !showQr },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = LightGreen, contentColor = Green),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Green.copy(alpha = 0.4f))
                ) {
                    Icon(if (showQr) Icons.Default.QrCode2 else Icons.Default.QrCode,
                        contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (showQr) "Hide QR code" else "Show QR code", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
                Spacer(Modifier.height(12.dp))
                OndcNetworkLogo()
            }
        }
    }
}

@Composable
fun DashedDivider() {
    Row(Modifier.fillMaxWidth().height(28.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.width(14.dp).fillMaxHeight()
                .background(Background, RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp))
        )
        Box(Modifier.weight(1f).height(1.5.dp).background(Divider))
        Box(
            Modifier.width(14.dp).fillMaxHeight()
                .background(Background, RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp))
        )
    }
}

@Composable
fun OndcNetworkLogo() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.QrCode, contentDescription = null, tint = Green.copy(0.7f), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("ON", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Green)
        Text("DC", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFFFF6D00))
        Text(" NETWORK", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
    }
}


