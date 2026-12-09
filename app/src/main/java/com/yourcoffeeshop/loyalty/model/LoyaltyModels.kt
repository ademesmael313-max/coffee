package com.yourcoffeeshop.loyalty.model

import java.time.Instant

data class Tier(val name: String, val threshold: Int, val bonus: String, val perks: List<String>)
data class MenuItem(val name: String, val category: String, val price: String, val redeemPoints: Int, val emoji: String, val description: String)
data class Prize(val label: String, val points: Int = 0, val emoji: String = "✨")
data class FriendReferral(val name: String, val status: String, val bonus: Int)
data class Promo(val title: String, val message: String, val audience: String, val tag: String, val emoji: String)
data class PointsEntry(val title: String, val detail: String, val points: Int, val date: String)
data class LeaderboardEntry(val rank: Int, val name: String, val points: Int, val initials: String, val isCurrentUser: Boolean = false)

data class LoyaltyState(
    val points: Int = 0,
    val monthPoints: Int = 0,
    val tier: Tier = Tier("Bronze", 0, "1× points", listOf("Earn 10 points per visit")),
    val nextTier: Tier? = null,
    val progress: Float = 0f,
    val pointsToNext: Int = 0,
    val spinAvailable: Boolean = true,
    val nextSpinAt: Long = 0L,
    val scratchAvailable: Boolean = true,
    val scratchRevealed: Boolean = false,
    val scratchClaimed: Boolean = false,
    val activePrize: Prize? = null,
    val entries: List<PointsEntry> = emptyList(),
    val referrals: List<FriendReferral> = emptyList(),
    val promos: List<Promo> = emptyList(),
    val leaderboard: List<LeaderboardEntry> = emptyList()
)

/** Backend-ready shape: map this DTO from Retrofit/Firestore without changing the UI model. */
data class LoyaltySnapshotDto(val customerId: String, val pointsBalance: Int, val monthlyPoints: Int, val tierCode: String, val lastSpinAt: String? = null)
