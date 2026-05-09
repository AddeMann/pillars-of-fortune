package com.cubedcraft.fortuneMC.managers

import GamePool
import com.cubedcraft.fortuneMC.game.Game
import kotlin.reflect.KClass

object GamePoolManager {
    val pools: MutableList<GamePool<out Game>> = mutableListOf()

    fun <G: Game>createGamePool(size: Int, gameClass: KClass<G>): GamePool<G> {
        return GamePool(size, gameClass)
    }

    fun addGamePool(pool: GamePool<out Game>) {
        pools.add(pool)
    }
}