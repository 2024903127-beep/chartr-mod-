package com.chartr.app.data.repository

import com.chartr.app.data.local.AppDatabase
import com.chartr.app.data.local.UserDataStore
import com.chartr.app.domain.model.*
import java.util.Calendar
import java.util.UUID

class AppRepository(
    private val db: AppDatabase,
    private val userDataStore: UserDataStore
) {
    // ── User ─────────────────────────────────────────────────────────────────
    val user = userDataStore.user

    suspend fun registerUser(name: String, phone: String, age: Int) {
        userDataStore.saveUser(
            User(id = UUID.randomUUID().toString(), name = name, phone = phone, age = age, walletBalance = 200.0)
        )
    }

    suspend fun addMoney(current: Double, amount: Double) {
        userDataStore.updateWallet(current + amount)
    }

    suspend fun deductMoney(current: Double, amount: Double): Boolean {
        if (current < amount) return false
        userDataStore.updateWallet(current - amount)
        return true
    }

    suspend fun logout() = userDataStore.clearUser()

    // ── Tickets ───────────────────────────────────────────────────────────────
    val tickets = db.ticketDao().getAllTickets()

    suspend fun bookTicket(
        busRoute: String,
        busRegistration: String,
        startStop: String,
        endStop: String,
        fare: Double,
        ticketCount: Int,
        isAC: Boolean
    ): BusTicket {
        val now = System.currentTimeMillis()
        val uid = UUID.randomUUID().toString().replace("-", "").take(16)
        val ticket = BusTicket(
            id               = UUID.randomUUID().toString(),
            transactionId    = "T$uid",
            busRoute         = busRoute.uppercase(),
            busRegistration  = busRegistration.uppercase(),
            startStop        = startStop,
            endStop          = endStop,
            fare             = fare,
            paid             = fare * ticketCount + 0.5,
            ticketCount      = ticketCount,
            bookingTime      = now,
            isAC             = isAC
        )
        db.ticketDao().insertTicket(ticket)
        return ticket
    }

    // ── Passes ────────────────────────────────────────────────────────────────
    val passes = db.passDao().getAllPasses()

    suspend fun buyPass(
        passType: PassType,
        passengerName: String,
        passengerAge: Int
    ): BusPass {
        val now = System.currentTimeMillis()
        val uid = UUID.randomUUID().toString().replace("-", "").take(16)
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
            if (passType == PassType.MONTHLY_1000) add(Calendar.MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }
        val pass = BusPass(
            id            = UUID.randomUUID().toString(),
            transactionId = "DP$uid",
            passType      = passType,
            passengerName = passengerName,
            passengerAge  = passengerAge,
            fare          = passType.price,
            paid          = passType.price + 1.0,
            bookingTime   = now,
            validityTime  = cal.timeInMillis
        )
        db.passDao().insertPass(pass)
        return pass
    }
}
