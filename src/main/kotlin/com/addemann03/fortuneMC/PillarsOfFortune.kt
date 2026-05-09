package com.cubedcraft.fortuneMC

import com.cubedcraft.fortuneMC.game.types.NormalGame
import com.cubedcraft.fortuneMC.managers.GamePoolManager
import org.bukkit.plugin.java.JavaPlugin

class PillarsOfFortune : JavaPlugin() {

    override fun onEnable() {
        // Plugin startup logic

        GamePoolManager.addGamePool(GamePoolManager.createGamePool(4, NormalGame::class))
    }

    override fun onDisable() {
        // Plugin shutdown logic
    }

    companion object {
        lateinit var instance: PillarsOfFortune
    }
}
