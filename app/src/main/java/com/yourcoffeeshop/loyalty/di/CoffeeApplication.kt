package com.yourcoffeeshop.loyalty.di

import android.app.Application
import com.yourcoffeeshop.loyalty.data.CoffeeRepository
import com.yourcoffeeshop.loyalty.data.LocalCoffeeRepository

/** Minimal dependency container; replace the local source here when wiring a remote service. */
class CoffeeApplication : Application() {
    val repository: CoffeeRepository by lazy { LocalCoffeeRepository(this) }
}
