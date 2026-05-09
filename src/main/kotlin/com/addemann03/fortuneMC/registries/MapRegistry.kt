package com.cubedcraft.fortuneMC.registries

import com.cubedcraft.deadByBlocklight.DeadByBlocklight
import com.cubedcraft.deadByBlocklight.entities.GameMap
import java.io.File

class MapRegistry : Collection<GameMap> {
    companion object {
        val instance: MapRegistry by lazy { MapRegistry() }
    }

    val containerFolder = File("${PillarsOfFortune.instance.server.worldContainer}${File.separator}maps")
    private val maps = ArrayList<GameMap>()

    override val size get() = maps.size
    override fun isEmpty() = maps.isEmpty()
    override fun iterator() = maps.iterator()
    override fun containsAll(elements: Collection<GameMap>) = this.maps.containsAll(elements)
    override fun contains(element: GameMap) = maps.contains(element)

    fun loadAll() {
        if(!containerFolder.exists() || !containerFolder.isDirectory) {
            throw Error("Missing maps directory!")
        }

        val folders = containerFolder.listFiles() ?: throw Error("Failed to list worlds")

        for (worldFolder in folders) {
            if(worldFolder.isDirectory && worldFolder.name == "tmp") continue

            if (!worldFolder.isDirectory) {
                println("Skipping ${worldFolder.name} (is not a directory)")
                continue;
            };
            val gameMap = GameMap(worldFolder)
            maps.add(gameMap)
            println("Loaded ${gameMap.config.metadata.name}")
        }
    }
}