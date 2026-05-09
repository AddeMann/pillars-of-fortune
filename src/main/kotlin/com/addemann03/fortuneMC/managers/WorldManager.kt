package com.cubedcraft.fortuneMC.managers

import org.bukkit.Bukkit
import org.bukkit.GameRule
import org.bukkit.World
import org.bukkit.WorldCreator
import java.io.File

class WorldManager {
    companion object {
        val instance: WorldManager by lazy { WorldManager() }
    }

    private val mapManager = MapRegistry.instance
    private val worlds = mutableListOf<GameWorld>()

    fun create(match: Match?, gameMap: GameMap): GameWorld? {
        if (!gameMap.folder.exists() || !gameMap.folder.isDirectory) {
            throw Error("\"World does not exist or is not a directory.\"")
        }

        val tempWorldFolder = File(mapManager.containerFolder, "tmp${File.separator}${gameMap.config.metadata.name}_${System.currentTimeMillis()}")
        tempWorldFolder.mkdirs()

        copyDirectory(gameMap.folder, tempWorldFolder, listOf("uid.dat", "session.lock"))

        val worldCreator = WorldCreator(tempWorldFolder.path)
        val bukkitWorld = Bukkit.createWorld(worldCreator) ?: return null

        bukkitWorld.setGameRule(GameRule.LOCATOR_BAR, false)

        val world = GameWorld(match, bukkitWorld, gameMap)

        worlds.add(world)

        return world;
    }

    fun delete(world: World) {
        val name = world.name
        Bukkit.unloadWorld(world, false)

        val tempWorldFolder = File(name)
        deleteDirectory(tempWorldFolder)

        println("Deleted ${tempWorldFolder.path}")
    }

    fun getByBukkitWorld(world: World): GameWorld? {
        return worlds.find { it.bukkitWorld == world }
    }

    fun deleteAllTemporaryWorlds() {
        worlds.forEach {
            Bukkit.unloadWorld(it.bukkitWorld, false)
        }
        val tmpFolder = File(mapManager.containerFolder, "tmp")
        deleteDirectory(tmpFolder)
    }
}