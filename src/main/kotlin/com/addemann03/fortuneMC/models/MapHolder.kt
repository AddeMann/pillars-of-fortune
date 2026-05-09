package com.cubedcraft.fortuneMC.models

import com.cubedcraft.fortuneMC.entities.GameMap
import com.cubedcraft.fortuneMC.entities.GameWorld

interface MapHolder {
    var map: GameMap
    val gameWorld: GameWorld
}