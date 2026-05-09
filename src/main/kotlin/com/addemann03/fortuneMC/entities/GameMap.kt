package com.cubedcraft.fortuneMC.entities

import com.cubedcraft.deadByBlocklight.utils.ConfigUtils
import java.io.File

class GameMap(
    val folder: File,
) {
    private val dataFile = File("${folder.path}${File.separatorChar}cubed-data.yml")
    val config = ConfigUtils.loadGameMapConfig(dataFile)
}