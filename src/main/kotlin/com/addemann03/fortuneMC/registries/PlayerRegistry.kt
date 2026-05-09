package com.cubedcraft.fortuneMC.registries

import com.cubedcraft.deadByBlocklight.entities.Match
import com.cubedcraft.fortuneMC.entities.GamePlayer
import org.bukkit.entity.Player
import java.util.UUID

object PlayerRegistry : Collection<GamePlayer> {
    private val players: MutableList<GamePlayer> = mutableListOf()

    override val size get() = players.size
    override fun isEmpty() = players.isEmpty()
    override fun iterator() = players.iterator()
    override fun containsAll(elements: Collection<GamePlayer>) = players.containsAll(elements)
    override fun contains(element: GamePlayer) = players.contains(element)

    fun getPlayerById(id: UUID): GamePlayer? {
        return players.find { it.uniqueId == id }
    }

    fun getPlayersByMatch(match: Match): List<GamePlayer> {
        return players.filter { it.currentMatch == match }
    }

    fun addPlayer(player: Player): GamePlayer {
        val instance = GamePlayer(player)
        players.add(instance)
        return instance
    }

    fun removePlayer(player: Player) {
        players.removeIf { it.uniqueId == player.uniqueId }
    }
}