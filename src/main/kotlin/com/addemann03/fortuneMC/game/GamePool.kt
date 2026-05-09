import com.cubedcraft.fortuneMC.game.Game
import org.bukkit.NamespacedKey
import kotlin.reflect.KClass
import kotlin.reflect.full.createInstance

class GamePool<G : Game>(
    val size: Int,
    private val gameClazz: KClass<G>
) : AutoCloseable {

    // Använd en Queue (t.ex. ArrayDeque) för poolen – det är mer logiskt för "först in, först ut"
    private val pool: ArrayDeque<G> = ArrayDeque(size)
    private val activeGames = mutableMapOf<NamespacedKey, G>()

    init {
        repeat(size) {
            // .createInstance() är säkrare och renare för noll-arguments-konstruktorer
            pool.add(gameClazz.createInstance())
        }
    }

    fun acquire(): G? {
        val game = pool.removeFirstOrNull() ?: return null
        activeGames.put(game.key() as NamespacedKey, game)
        return game
    }

    fun release(game: G) {
        activeGames.remove(game.key())?.let {
            pool.addLast(it)
        }
    }

    override fun close() {
        // Implementera stängning av alla spel
        activeGames.values.forEach { (it as? AutoCloseable)?.close() }
        pool.forEach { (it as? AutoCloseable)?.close() }
        activeGames.clear()
        pool.clear()
    }
}