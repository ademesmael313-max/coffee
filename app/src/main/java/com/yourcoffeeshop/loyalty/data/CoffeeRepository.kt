package com.yourcoffeeshop.loyalty.data

import android.content.Context
import com.yourcoffeeshop.loyalty.model.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

interface CoffeeRepository {
    fun observeSnapshot(): LoyaltyState
    fun logVisit(): LoyaltyState
    fun spin(): Pair<LoyaltyState, Prize?>
    fun revealScratch(): LoyaltyState
    fun claimScratch(): LoyaltyState
    fun redeem(item: MenuItem): LoyaltyState
}

/** Local-first implementation. SharedPreferences persists balance and game cooldowns; replace with a
 * Room-backed source or Retrofit repository while retaining this UI-facing contract. */
class LocalCoffeeRepository(context: Context) : CoffeeRepository {
    private val prefs = context.getSharedPreferences("your_coffee_member", Context.MODE_PRIVATE)
    private val tiers = listOf(
        Tier("Bronze", 0, "1× points", listOf("10 points on every visit", "Birthday treat")),
        Tier("Silver", 150, "1.25× points", listOf("12 points on every visit", "Free size upgrade", "Birthday treat")),
        Tier("Gold", 400, "1.5× points", listOf("15 points on every visit", "Free size upgrade", "Monthly free drink", "Birthday treat"))
    )
    private val prizes = listOf(Prize("10 points", 10, "☕"), Prize("25 points", 25, "✨"), Prize("50 points", 50, "🎉"), Prize("100 points", 100, "💛"), Prize("Free pastry", 0, "🥐"), Prize("Free espresso shot", 0, "☕"))
    private val menu = listOf(
        MenuItem("House espresso", "Coffee", "$2.50", 80, "☕", "A rich, double-pulled house blend."),
        MenuItem("Vanilla oat latte", "Coffee", "$4.75", 150, "🥛", "Our signature espresso with oat milk."),
        MenuItem("Honey cappuccino", "Coffee", "$4.25", 130, "🍯", "Velvety foam, local honey."),
        MenuItem("Butter croissant", "Bakery", "$3.25", 100, "🥐", "Flaky, baked fresh every morning."),
        MenuItem("Cinnamon bun", "Bakery", "$3.75", 120, "🌀", "Warm cinnamon, a little glaze."),
        MenuItem("Cold brew", "Coffee", "$4.00", 125, "🧊", "Slow-steeped for 18 hours.")
    )

    private fun currentTier(points: Int) = tiers.last { points >= it.threshold }
    private fun build(): LoyaltyState {
        val points = prefs.getInt("points", 185)
        val month = prefs.getInt("month", 72)
        val tier = currentTier(points)
        val next = tiers.firstOrNull { it.threshold > points }
        val lastSpin = prefs.getLong("last_spin", 0L)
        val now = System.currentTimeMillis()
        val scratchDay = prefs.getLong("scratch_day", 0L)
        val today = now / 86_400_000L
        val claimed = prefs.getBoolean("scratch_claimed", false) && scratchDay == today
        val revealed = prefs.getBoolean("scratch_revealed", false) && scratchDay == today
        val prizeIndex = prefs.getInt("scratch_prize", 1).coerceIn(0, prizes.lastIndex)
        val entries = buildList {
            val lastVisitAt = prefs.getLong("last_visit_at", 0L)
            if (lastVisitAt > 0L) add(PointsEntry("Coffee visit", "Added to your points · ${SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(lastVisitAt))}", prefs.getInt("last_visit_points", 10), "Today"))
            addAll(listOf(
                PointsEntry("Visit · Vanilla oat latte", "Today · 9:42 AM", 12, "Today"),
                PointsEntry("Welcome bonus", "Yesterday", 50, "Yesterday"),
                PointsEntry("Redeemed · House espresso", "Jun 16", -80, "Jun 16"),
                PointsEntry("Visit · Cold brew", "Jun 14", 12, "Jun 14")
            ))
        }
        val leaderboard = listOf(
            LeaderboardEntry(1, "Maya T.", 428, "MT"), LeaderboardEntry(2, "Leo K.", 391, "LK"),
            LeaderboardEntry(3, "Nina P.", 344, "NP"), LeaderboardEntry(4, "You", month, "YO", true),
            LeaderboardEntry(5, "Sam R.", 63, "SR")
        )
        return LoyaltyState(points, month, tier, next, if (next == null) 1f else ((points - tier.threshold).toFloat() / (next.threshold - tier.threshold)).coerceIn(0f, 1f), next?.let { it.threshold - points } ?: 0,
            now - lastSpin >= 86_400_000L, if (lastSpin == 0L) 0L else lastSpin + 86_400_000L,
            !claimed, revealed, claimed, if (revealed) prizes[prizeIndex] else null, entries,
            listOf(FriendReferral("Ari M.", "Joined · bonus earned", 50), FriendReferral("Invite pending", "Waiting for first visit", 0)),
            listOf(Promo("A little something for you", "We miss you! Enjoy a free espresso or pastry treat this week.", "Not in for 30 days", "JUST FOR YOU", "💌"), Promo("Summer, served chilled", "Try a slow-steeped cold brew and earn 2× points this weekend.", "Everyone", "SEASONAL", "🧊"), Promo("Your birthday is brewing", "A complimentary birthday treat is waiting in your rewards.", "Members", "MEMBER PERK", "🎂")), leaderboard)
    }

    override fun observeSnapshot() = build()
    override fun logVisit(): LoyaltyState {
        val old = build(); val earned = when (old.tier.name) { "Gold" -> 15; "Silver" -> 12; else -> 10 }
        prefs.edit().putInt("points", old.points + earned).putInt("month", old.monthPoints + earned).putInt("last_visit_points", earned).putLong("last_visit_at", System.currentTimeMillis()).apply(); return build()
    }
    override fun spin(): Pair<LoyaltyState, Prize?> {
        val old = build(); if (!old.spinAvailable) return old to null
        val prize = prizes[Random.nextInt(prizes.size)]
        prefs.edit().putLong("last_spin", System.currentTimeMillis()).putInt("points", old.points + prize.points).putInt("month", old.monthPoints + prize.points).apply()
        return build() to prize
    }
    override fun revealScratch(): LoyaltyState {
        val old = build(); if (!old.scratchAvailable) return old
        val today = System.currentTimeMillis() / 86_400_000L
        prefs.edit().putLong("scratch_day", today).putBoolean("scratch_revealed", true).putInt("scratch_prize", Random.nextInt(prizes.size)).apply()
        return build()
    }
    override fun claimScratch(): LoyaltyState {
        val old = build(); if (!old.scratchAvailable || !old.scratchRevealed) return old
        val prize = old.activePrize ?: Prize("25 points", 25)
        prefs.edit().putBoolean("scratch_claimed", true).putInt("points", old.points + prize.points).putInt("month", old.monthPoints + prize.points).apply()
        return build()
    }
    override fun redeem(item: MenuItem): LoyaltyState {
        val old = build(); if (old.points >= item.redeemPoints) prefs.edit().putInt("points", old.points - item.redeemPoints).apply()
        return build()
    }

    companion object { val menuItems = listOf(
        MenuItem("House espresso", "Coffee", "$2.50", 80, "☕", "A rich, double-pulled house blend."), MenuItem("Vanilla oat latte", "Coffee", "$4.75", 150, "🥛", "Our signature espresso with oat milk."), MenuItem("Honey cappuccino", "Coffee", "$4.25", 130, "🍯", "Velvety foam, local honey."), MenuItem("Butter croissant", "Bakery", "$3.25", 100, "🥐", "Flaky, baked fresh every morning."), MenuItem("Cinnamon bun", "Bakery", "$3.75", 120, "🌀", "Warm cinnamon, a little glaze."), MenuItem("Cold brew", "Coffee", "$4.00", 125, "🧊", "Slow-steeped for 18 hours.")
    ) }
}
