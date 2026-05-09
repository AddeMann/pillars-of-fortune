package com.cubedcraft.fortuneMC.utils

import kotlin.random.Random

object Utils {
    const val GAME_ID_LENGTH = 16
    const val GAME_ID_CHARSET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz123456789"
    const val GAME_LOG_PREFIX = "G-"

    fun generateId(): String {
        val randomId = kotlin.text.StringBuilder()
        repeat(GAME_ID_LENGTH) {
            val randomIndex = Random.Default.nextInt(GAME_ID_CHARSET.length)
            randomId.append(GAME_ID_CHARSET[randomIndex])
        }
        return GAME_LOG_PREFIX + randomId.toString()
    }
}