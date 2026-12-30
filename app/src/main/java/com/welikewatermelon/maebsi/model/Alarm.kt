package com.welikewatermelon.maebsi.model

data class Alarm(
    val isOn: Boolean = false,
    val hour: Int = 7,
    val minute: Int = 0,
) {
    /** 예: 7:05 */
    val timeText: String
        get() = "$hour:${minute.toString().padStart(2, '0')}"

    companion object {
        val HOURS = (6..11).toList()
        val MINUTES = (0..55 step 5).toList()
    }
}
