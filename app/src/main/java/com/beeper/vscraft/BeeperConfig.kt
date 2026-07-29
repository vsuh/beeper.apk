package com.beeper.vscraft

data class BeeperConfig(
    val BP_PERIOD_MINUTES: Int,
    val BP_WEEKDAYS: List<Int>, // 1 - Monday, 7 - Sunday
    val BP_BEGIN_TIME: String,  // "09:00"
    val BP_FINISH_TIME: String, // "18:00"
    val BP_DBUG: Boolean
)
