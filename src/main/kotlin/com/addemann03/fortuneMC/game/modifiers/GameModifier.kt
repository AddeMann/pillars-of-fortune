package com.cubedcraft.fortuneMC.game.modifiers

import com.cubedcraft.fortuneMC.game.Game
import com.cubedcraft.fortuneMC.game.GameModifierType
import com.cubedcraft.fortuneMC.game.Modifier
import com.cubedcraft.fortuneMC.models.Ticking

open class GameModifier(game: Game) : Modifier(game) {
    override val type: GameModifierType = GameModifierType.GAME

    override fun init() {
        TODO("Not yet implemented")
    }

    override fun onItemCycle() {
        TODO("Not yet implemented")
    }

    override fun tick(tick: Ticking.Tick) {
        TODO("Not yet implemented")
    }

    override var startedAt: Long
        get() = TODO("Not yet implemented")
        set(value) {}
}