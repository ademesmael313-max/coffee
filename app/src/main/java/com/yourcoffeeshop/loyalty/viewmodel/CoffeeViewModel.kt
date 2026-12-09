package com.yourcoffeeshop.loyalty.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.yourcoffeeshop.loyalty.di.CoffeeApplication
import com.yourcoffeeshop.loyalty.data.LocalCoffeeRepository.Companion.menuItems
import com.yourcoffeeshop.loyalty.model.LoyaltyState
import com.yourcoffeeshop.loyalty.model.MenuItem
import com.yourcoffeeshop.loyalty.model.Prize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CoffeeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as CoffeeApplication).repository
    private val _state = MutableStateFlow(repository.observeSnapshot())
    val state: StateFlow<LoyaltyState> = _state.asStateFlow()
    val menu: List<MenuItem> = menuItems
    private val _lastPrize = MutableStateFlow<Prize?>(null)
    val lastPrize: StateFlow<Prize?> = _lastPrize.asStateFlow()

    fun refresh() { _state.value = repository.observeSnapshot() }
    fun logVisit() { _state.value = repository.logVisit() }
    fun spin(): Prize? { val (newState, prize) = repository.spin(); _state.value = newState; _lastPrize.value = prize; return prize }
    fun revealScratch() { _state.value = repository.revealScratch() }
    fun claimScratch() { _state.value = repository.claimScratch() }
    fun redeem(item: MenuItem): Boolean {
        if (_state.value.points < item.redeemPoints) return false
        _state.value = repository.redeem(item); return true
    }
}
