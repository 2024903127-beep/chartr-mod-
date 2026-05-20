package com.chartr.app.data.local

import androidx.room.*
import com.chartr.app.domain.model.*
import kotlinx.coroutines.flow.Flow

// ── Type Converters ──────────────────────────────────────────────────────────
class Converters {
    @TypeConverter fun ticketStatusToString(v: TicketStatus) = v.name
    @TypeConverter fun stringToTicketStatus(v: String) = TicketStatus.valueOf(v)
    @TypeConverter fun passTypeToString(v: PassType) = v.name
    @TypeConverter fun stringToPassType(v: String) = PassType.valueOf(v)
    @TypeConverter fun passStatusToString(v: PassStatus) = v.name
    @TypeConverter fun stringToPassStatus(v: String) = PassStatus.valueOf(v)
}

// ── DAOs ─────────────────────────────────────────────────────────────────────
@Dao
interface TicketDao {
    @Query("SELECT * FROM tickets ORDER BY bookingTime DESC")
    fun getAllTickets(): Flow<List<BusTicket>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: BusTicket)

    @Query("UPDATE tickets SET status = 'INVALID' WHERE id = :id")
    suspend fun markInvalid(id: String)
}

@Dao
interface PassDao {
    @Query("SELECT * FROM passes ORDER BY bookingTime DESC")
    fun getAllPasses(): Flow<List<BusPass>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPass(pass: BusPass)
}

// ── Database ──────────────────────────────────────────────────────────────────
@Database(
    entities = [BusTicket::class, BusPass::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ticketDao(): TicketDao
    abstract fun passDao(): PassDao

    companion object {
        const val DATABASE_NAME = "chartr_db"
    }
}
