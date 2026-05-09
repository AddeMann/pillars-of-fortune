package com.cubedcraft.fortuneMC.entities

import com.cubedcraft.fortuneMC.game.Game
import com.sk89q.worldedit.math.BlockVector3
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.block.data.type.Sign
import org.bukkit.block.data.type.Fence
import org.bukkit.block.data.type.Slab
import org.bukkit.block.data.type.Stairs
import org.bukkit.block.data.type.TrapDoor
import org.bukkit.block.data.type.Wall
import org.bukkit.block.data.type.WallSign
import kotlin.random.Random

class GameWorld(
    val match: Game?,
    val bukkitWorld: World,
    private val gameMap: GameMap
) {
    private val gameObjects: MutableList<GameObject> = mutableListOf()
    private val objectPlacements = gameMap.config.objectPlacements

    val generators: List<GeneratorGameObject>
        get() = gameObjects.filterIsInstance<GeneratorGameObject>()

    val hooks: List<HookGameObject>
        get() = gameObjects.filterIsInstance<HookGameObject>()

    val lockers: List<LockerGameObject>
        get() = gameObjects.filterIsInstance<LockerGameObject>()

    val gates: List<GateGameObject>
        get() = gameObjects.filterIsInstance<GateGameObject>()

    val keypads: List<KeypadGameObject>
        get() = gameObjects.filterIsInstance<KeypadGameObject>()

    init {
        createGameObjects(objectPlacements.generator, ::GeneratorGameObject)
        createGameObjects(objectPlacements.hook, ::HookGameObject)
        createGameObjects(objectPlacements.locker, ::LockerGameObject)
        createGameObjects(objectPlacements.gate, ::GateGameObject)

        createKeypadGameObjects(objectPlacements.keypad)
    }

    private fun <T : GameObject> createGameObjects(
        placements: List<Array<Int>>,
        entityConstructor: (Location) -> T
    ) {
        placements.forEach {
            val (x, y, z, direction) = it

            val location = Location(
                bukkitWorld,
                x.toDouble(),
                y.toDouble(),
                z.toDouble(),
                direction * 90F,
                0F
            )

            val gameObject = entityConstructor(location)
            gameObjects.add(gameObject)
        }
    }

    private fun createKeypadGameObjects(placements: List<Array<Int>>) {
        placements.forEach {
            val (x, y, z, direction, gateIndex) = it

            val keypadLocation = Location(
                bukkitWorld,
                x.toDouble(),
                y.toDouble(),
                z.toDouble(),
                direction * 90F,
                0F
            )

            val gate = gates.getOrNull(gateIndex) ?: throw Error("Gate index for keypad is invalid, out of bounds.")
            val keypad = KeypadGameObject(keypadLocation, gate)
            gameObjects.add(keypad)
        }
    }

    fun findGameObjectFromVector(vector: BlockVector3): GameObject? {
        return gameObjects.find { obj ->
            isVectorInPhysicalArea(obj.physicalArea, vector)
        }
    }

    fun lavaify(baseLocation: Location, spread: Int) {
        val world: World = baseLocation.world ?: return

        val minX = baseLocation.blockX - spread
        val maxX = baseLocation.blockX + spread
        val minY = baseLocation.blockY - spread
        val maxY = baseLocation.blockY + spread
        val minZ = baseLocation.blockZ - spread
        val maxZ = baseLocation.blockZ + spread

        val blocksToReplace = spread * spread
        val illegalMaterials = listOf(
            Material.AIR,
            Material.ANVIL,
            Material.BARRIER,
            Material.MAGMA_BLOCK,
            Material.COAL_BLOCK,
            Material.RED_NETHER_BRICK_SLAB,
            Material.RED_NETHER_BRICK_STAIRS,
            Material.RED_NETHER_BRICK_WALL,
            Material.CRIMSON_FENCE,
            Material.LAVA,
            Material.INFESTED_STONE
        )

        val gameObjectVectors = gameObjects.flatMap { it.physicalArea.toList() }.toSet()

        repeat(blocksToReplace) {
            val randomX = Random.nextInt(minX, maxX + 1)
            val randomY = Random.nextInt(minY, maxY + 1)
            val randomZ = Random.nextInt(minZ, maxZ + 1)

            val randomLocation = Location(world, randomX.toDouble(), randomY.toDouble(), randomZ.toDouble())
            val block = randomLocation.block
            val isGameObject = gameObjectVectors.any {
                it.x() == block.x && it.y() == block.y && it.z() == block.z
            }

            if (block.type !in illegalMaterials && !isGameObject) {
                lavaifyBlock(block)
            }
        }
    }

    private fun lavaifyBlock(block: Block) {
        val blockData = block.type.createBlockData()

        when {
            blockData is Slab -> {
                val newSlab = Material.RED_NETHER_BRICK_SLAB.createBlockData() as Slab
                newSlab.type = blockData.type
                block.blockData = newSlab
            }
            blockData is Stairs -> {
                val newStairs = Material.RED_NETHER_BRICK_STAIRS.createBlockData() as Stairs
                newStairs.facing = blockData.facing
                newStairs.shape = blockData.shape
                block.blockData = newStairs
            }
            blockData is Wall -> {
                val newWall = Material.RED_NETHER_BRICK_WALL.createBlockData() as Wall
                block.blockData = newWall
            }
            blockData is Fence -> {
                val newFence = Material.CRIMSON_FENCE.createBlockData() as Fence
                block.blockData = newFence
            }
            blockData is WallSign -> {
                block.breakNaturally()
            }
            blockData is Sign -> {
                block.breakNaturally()
            }
            blockData is TrapDoor -> {
                block.breakNaturally()
            }
            block.type == Material.WATER -> {
                block.type = Material.LAVA
            }
            block.isSolid && block.type != Material.MAGMA_BLOCK -> {
                block.type = if (Random.nextInt(0, 4) == 0) {
                    Material.COAL_BLOCK
                } else {
                    Material.MAGMA_BLOCK
                }
            }
        }
    }

    fun distributePlayers(players: List<GamePlayer>) {
        val spawnPoints = gameMap.config.spawnPoints
        val mutableSurvivorSpawnPoints = spawnPoints.survivor.toMutableList()

        for (player in players) {
            if (player.isKiller) {
                val (x, y, z, yaw, pitch) = spawnPoints.killer.random()
                teleportPlayerToLocation(player, x, y, z, yaw, pitch)
                continue
            }

            if (player.isSurvivor) {
                val point = mutableSurvivorSpawnPoints.random()
                mutableSurvivorSpawnPoints.remove(point)

                try {
                    val (x, y, z, yaw, pitch) = point
                    print(point)
                    teleportPlayerToLocation(player, x, y, z, yaw, pitch)
                } catch(e: Error) {
                    println(point)
                }

                continue
            }
        }
    }

    private fun teleportPlayerToLocation(player: GamePlayer, x: Int, y: Int, z: Int, yaw: Int, pitch: Int) {
        val location = Location(
            bukkitWorld,
            x.toDouble(),
            y.toDouble(),
            z.toDouble(),
            yaw.toFloat(),
            pitch.toFloat()
        )
        player.bukkitPlayer.teleport(location)
    }

    fun bootstrapGameObjects() {
        val randomGenerators = generators
            .shuffled()
            .take(7)

        randomGenerators.forEach { it.place() }

        val randomLockers = lockers
            .shuffled()
            .take((lockers.size * 0.8).toInt())

        randomLockers.forEach { it.place() }

        hooks.forEach { it.place() }
        gates.forEach { it.place() }
        keypads.forEach { it.place() }
    }

    private fun isVectorInPhysicalArea(space: Array<BlockVector3>, vector: BlockVector3): Boolean {
        return space.any { area ->
            area.isAt(vector.x(), vector.y(), vector.z())
        }
    }
}