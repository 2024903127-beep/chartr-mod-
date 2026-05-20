package com.chartr.app.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TicketStatus { VALID, INVALID }

@Entity(tableName = "tickets")
data class BusTicket(
    @PrimaryKey val id: String,
    val transactionId: String,
    val busRoute: String,
    val busRegistration: String,
    val startStop: String,
    val endStop: String,
    val fare: Double,
    val paid: Double,
    val ticketCount: Int,
    val bookingTime: Long, // epoch millis
    val isAC: Boolean,
    val status: TicketStatus = TicketStatus.VALID
)
