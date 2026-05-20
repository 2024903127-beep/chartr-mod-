package com.chartr.app.viewmodel

import androidx.lifecycle.*
import com.chartr.app.data.repository.AppRepository
import com.chartr.app.domain.model.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repo: AppRepository) : ViewModel() {

    val user = repo.user.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tickets = repo.tickets.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val passes = repo.passes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── User ──────────────────────────────────────────────────────────────────
    fun register(name: String, phone: String, age: Int) = viewModelScope.launch {
        repo.registerUser(name, phone, age)
    }

    fun addMoney(amount: Double) = viewModelScope.launch {
        val current = user.value?.walletBalance ?: 0.0
        repo.addMoney(current, amount)
    }

    fun logout() = viewModelScope.launch { repo.logout() }

    // ── Tickets ───────────────────────────────────────────────────────────────
    private var _lastTicket: BusTicket? = null
    val lastTicket get() = _lastTicket

    fun bookTicket(
        busRoute: String, busRegistration: String,
        startStop: String, endStop: String,
        fare: Double, ticketCount: Int, isAC: Boolean,
        onDone: (BusTicket) -> Unit
    ) = viewModelScope.launch {
        val wallet = user.value?.walletBalance ?: 0.0
        val total  = fare * ticketCount + 0.5
        val ok = repo.deductMoney(wallet, total)
        if (ok) {
            val t = repo.bookTicket(busRoute, busRegistration, startStop, endStop, fare, ticketCount, isAC)
            _lastTicket = t
            onDone(t)
        }
    }

    // ── Passes ────────────────────────────────────────────────────────────────
    private var _lastPass: BusPass? = null
    val lastPass get() = _lastPass

    fun buyPass(
        passType: PassType, passengerName: String, passengerAge: Int,
        onDone: (BusPass) -> Unit
    ) = viewModelScope.launch {
        val wallet = user.value?.walletBalance ?: 0.0
        val total  = passType.price + 1.0
        val ok = repo.deductMoney(wallet, total)
        if (ok) {
            val p = repo.buyPass(passType, passengerName, passengerAge)
            _lastPass = p
            onDone(p)
        }
    }
}

class MainViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return MainViewModel(repo) as T
    }
}
