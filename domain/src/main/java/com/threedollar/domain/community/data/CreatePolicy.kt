package com.threedollar.domain.community.data

data class CreatePolicy(
    val currentCount: Int,
    val limitCount: Int,
    val pollRetentionDays: Int
)