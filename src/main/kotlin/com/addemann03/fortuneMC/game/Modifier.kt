package com.cubedcraft.fortuneMC.game

import com.cubedcraft.fortuneMC.entities.GamePlayer
import com.cubedcraft.fortuneMC.models.Ticking
import org.bukkit.inventory.ItemStack

abstract class Modifier(val game: Game) : Ticking {
    abstract val type: GameModifierType
    abstract fun init()
    abstract fun onItemCycle()
    open fun onItemReceive(item: ItemStack): ItemStack = item
    open fun onPlayerDeath(player: GamePlayer) {}
    open fun onPostPlayerDeath(player: GamePlayer) {}
}