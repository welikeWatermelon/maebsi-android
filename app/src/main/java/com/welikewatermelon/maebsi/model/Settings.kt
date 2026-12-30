package com.welikewatermelon.maebsi.model

data class Settings(
    val category: OutfitCategory = OutfitCategory.MINIMAL,
    val alarm: Alarm = Alarm(),
)
