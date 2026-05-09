package com.cubedcraft.fortuneMC.managers

import GamePool
import com.cubedcraft.deadByBlocklight.entities.Match
import com.cubedcraft.fortuneMC.registries.PlayerRegistry
import com.cubedcraft.fortuneMC.entities.GamePlayer
import com.cubedcraft.fortuneMC.game.Game

class GameManager {
    companion object {
        val instance: GameManager by lazy { GameManager() }
    }

    private val games: MutableList<Game> = mutableListOf()

    fun joinGame(players: List<GamePlayer>, pool: GamePool<Game>): Game {

        for (player in players) {
            val entity = PlayerRegistry.getPlayerById(player.uniqueId) ?: continue
            entity.currentGame = game
            player.bukkitPlayer.sendMessage("Added you to match")
        }

        games.add(game)
        return game
    }

    fun getMatches(): List<Match> {
        return matches;
    }

    fun removeMatch(match: Match) {
        val players = PlayerRegistry.getPlayersByMatch(match)

        for (player in players) {
            player.currentMatch = null
        }

        InviteManager.instance.removeAllMatchInvites(match)

        matches.remove(match)
    }
}