package com.chartr.app.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PassType {
    NON_AC_DAILY_40,
    AC_DAILY_50,
    MONTHLY_1000;

    val label: String get() = when (this) {
        NON_AC_DAILY_40  -> "DAILY ALL ROUTE PASS"
        AC_DAILY_50      -> "DAILY ALL ROUTE AC PASS"
        MONTHLY_1000     -> "MONTHLY ALL ROUTE PASS"
    }

    val price: Double get() = when (this) {
        NON_AC_DAILY_40 -> 40.0
        AC_DAILY_50     -> 50.0
        MONTHLY_1000    -> 1000.0
    }
}

enum class PassStatus { VALID, INVALID }

@Entity(tableName = "passes")
data class BusPass(
    @PrimaryKey val id: String,
    val transactionId: String,
    val passType: PassType,
    val passengerName: String,
    val passengerAge: Int,
    val fare: Double,
    val paid: Double,
    val bookingTime: Long,
    val validityTime: Long,
    val status: PassStatus = PassStatus.VALID
) {
    val isCurrentlyValid: Boolean
        get() = status == PassStatus.VALID && System.currentTimeMillis() < validityTime
}
