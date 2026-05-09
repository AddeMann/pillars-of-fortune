package com.cubedcraft.fortuneMC.models

enum class GameState {
    LOBBY,
    IN_PROGRESS_PRE_GENS,
    IN_PROGRESS_PRE_GATE,
    IN_PROGRESS_POST_GATE,
    FINISHED
}

interface StateMachineLike {
    var state: GameState

    enum class Cause{
        FINISHED
    }

    val ingame: Boolean
        get() = when (state) {
            GameState.IN_PROGRESS_PRE_GENS,
            GameState.IN_PROGRESS_PRE_GATE,
            GameState.IN_PROGRESS_POST_GATE -> true
            else -> false
        }
    fun startGame()
    fun stopGame(cause: Cause = Cause.FINISHED)
}