package com.cubedcraft.pillarsOfFortune.managers

import com.cubedcraft.deadByBlocklight.DeadByBlocklight
import com.cubedcraft.pillarsOfFortune.PillarsOfFortune
import java.io.File

class SchematicManager {
    companion object {
        val instance: SchematicManager by lazy { SchematicManager() }
    }

    private val schematics = mutableMapOf<String, File>()
    private val worldContainer = PillarsOfFortune.instance.server.worldContainer

    fun get(key: String): File? {
        return schematics.get(key)
    }

    fun loadAll() {
        val directory = File(worldContainer, "schematics")

        if (!directory.exists() || !directory.isDirectory) {
            throw Error("No top-level schematics folder found!")
        }

        val files = directory.listFiles() ?: throw Error("Failed to list worlds")

        for (file in files) {
            if(file.isDirectory) continue
            schematics[file.nameWithoutExtension] = file
        }

        println("Loaded ${files.size} schematics!")
    }

}