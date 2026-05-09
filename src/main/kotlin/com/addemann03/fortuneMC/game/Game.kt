package com.cubedcraft.fortuneMC.game

import com.cubedcraft.fortuneMC.PillarsOfFortune
import com.cubedcraft.fortuneMC.game.modifiers.GameModifier
import com.cubedcraft.fortuneMC.game.modifiers.MapModifier
import com.cubedcraft.fortuneMC.models.GameState
import com.cubedcraft.fortuneMC.models.MapHolder
import com.cubedcraft.fortuneMC.models.StateMachineLike
import com.cubedcraft.fortuneMC.models.Ticking
import com.cubedcraft.fortuneMC.utils.Utils.generateId
import net.kyori.adventure.key.Key
import net.kyori.adventure.key.Keyed
import org.bukkit.NamespacedKey

abstract class Game() : Ticking, StateMachineLike, MapHolder, Keyed {
    var id: String = generateId()
    override var startedAt: Long = 0L

    override var state: GameState = GameState.LOBBY

    var gameModifier: GameModifier
        get() {
            TODO()
        }
        set(value) {}
    var mapModifier: MapModifier? = null
        get() {
            TODO()
        }
        set(modifier) {
            modifier?.init()
            field = modifier
        }

    override fun key(): Key {
        return NamespacedKey(PillarsOfFortune.instance, id)
    }
}