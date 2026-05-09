package com.cubedcraft.fortuneMC.entities

import com.cubedcraft.deadByBlocklight.handlers.CrawlHandler
import com.cubedcraft.deadByBlocklight.managers.SoundManager
import com.cubedcraft.fortuneMC.game.Game
import com.destroystokyo.paper.profile.PlayerProfile
import com.destroystokyo.paper.profile.ProfileProperty
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.attribute.Attribute
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.BookMeta
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import java.util.*


class GamePlayer {
    val uniqueId: UUID
    var currentGame: Game? = null
    val bukkitPlayer: Player

    var hasEscaped: Boolean = false;
    var lives = 2
        set(value) {
            if(value <= 0) {
                kill()
            }
            field = value
        }

    private val originalProfile: PlayerProfile

    var healCharges = 0

    val isKiller: Boolean
        get() = selectedCharacter?.type == CharacterType.KILLER

    val isSurvivor: Boolean
        get() = selectedCharacter?.type == CharacterType.SURVIVOR

    val isDead: Boolean
        get() = lives <= 0

    var isImmobile: Boolean = false
        set(value) {
            if (value) {
                val witherEffect = PotionEffect(
                    PotionEffectType.WITHER,
                    Int.MAX_VALUE,
                    1,
                    true,
                    false,
                    false,
                )

                bukkitPlayer.addPotionEffect(witherEffect)
                bukkitPlayer.isInvulnerable = true
            } else {
                bukkitPlayer.isInvulnerable = false
                bukkitPlayer.removePotionEffect(PotionEffectType.WITHER)
            }
            field = value
        }

    var crawlHandler: CrawlHandler? = null
        private set

    var isCrawling: Boolean
        get() = crawlHandler != null
        set(value) {
            if (value && crawlHandler == null) {
                crawlHandler = CrawlHandler(bukkitPlayer)
            } else if (!value) {
                crawlHandler?.disable()
                crawlHandler = null
            }
        }

    var selectedCharacter: Character? = null

    constructor(player: Player) {
        this.uniqueId = player.uniqueId
        this.bukkitPlayer = player
        originalProfile = player.playerProfile
    }

    constructor(playerId: UUID) : this(
    Bukkit.getPlayer(playerId) ?: throw Error("Failed to get player")
    )

    private fun kill() {
        val match = currentMatch ?: return

        bukkitPlayer.gameMode = GameMode.SPECTATOR
        isImmobile = false
        bukkitPlayer.clearActivePotionEffects()

        val spectatorTarget = match.survivors
            .filter { s -> s != this }
            .randomOrNull()
            ?.bukkitPlayer

        if (spectatorTarget != null) {
            bukkitPlayer.spectatorTarget = spectatorTarget
        }

        match.audience.sendMessage(
            Component
                .text("${selectedCharacter?.name} (${bukkitPlayer.name}) has been killed.")
                .color(NamedTextColor.RED)
        )

        SoundManager.playSinglePreset("HURT", match.audience)
    }

    fun openCharacterSelection(type: CharacterType, onClose: (() -> Unit)? = null) {
        val match = currentMatch ?: throw Error("Player must be in a match to open the character selection menu.")

        if(type == CharacterType.KILLER) {
            match.gui.killerCharacterSelection.open(bukkitPlayer, onClose)
        }

        if(type == CharacterType.SURVIVOR) {
            match.gui.survivorCharacterSelection.open(bukkitPlayer, onClose)
        }
    }

    fun applySelectedCharacter() {
        val character = selectedCharacter ?: throw Error("${bukkitPlayer.name} does not have a selected character!")

        bukkitPlayer.walkSpeed = character.walkSpeed
        bukkitPlayer.getAttribute(Attribute.MAX_HEALTH)?.apply {
            baseValue = character.hearts
        }
        bukkitPlayer.getAttribute(Attribute.SCALE)?.apply {
            baseValue = character.scale
        }

        bukkitPlayer.healthScale = character.hearts
        bukkitPlayer.health = character.hearts

        bukkitPlayer.inventory.clear()

        for ((slot, item) in character.inventory()) {
            bukkitPlayer.inventory.setItem(slot, item)
        }

        if(character.skinSignature != null) {
            val profile = bukkitPlayer.playerProfile

            profile.setProperty(
                ProfileProperty(
                    "textures",
                    character.skinSignature.value,
                    character.skinSignature.signature
                )
            )

            bukkitPlayer.playerProfile = profile
        }
    }

    fun giveSpawnItems() {
        val dbbItem = ItemStack.of(Material.OMINOUS_TRIAL_KEY)
        dbbItem.editMeta(ItemMeta::class.java){
            it.displayName(Component.text("Play").color(NamedTextColor.YELLOW).decoration(TextDecoration.BOLD, true).decoration(TextDecoration.ITALIC, false))
            it.lore(listOf(Component.text("Create or join a match.").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)))
        }
        val writtenBook = ItemStack(Material.WRITTEN_BOOK)
        val bookMeta = writtenBook.itemMeta as BookMeta
        bookMeta.title = "Thank you for play testing"
        bookMeta.author = "DontRush & Smirn0ffQ"

        bookMeta.pages(
            Component.text("Welcome to\n")
                .append(Component.text("Dead by Blocklight").decoration(TextDecoration.BOLD, true))
                .append(Component.text("\n\n").decoration(TextDecoration.BOLD, false))
                .append(Component.text("An early concept game inspired by the popular video game Dead by Daylight."))
                .append(Component.text("\n\n"))
                .append(Component.text("Use the 'Play' item to create a match and invite up to 4 friends."))
                .append(Component.text("\n\n"))
                .append(Component.text("HOW TO PLAY >>>").color(NamedTextColor.DARK_GREEN)),
            Component.text("When a new game starts one player will be assigned to play the killer.")
                .append(Component.text("\n\n"))
                .append(Component.text("It is the killer's job to eliminate all other players (survivors) before they have a chance to escape."))
                .append(Component.text("\n\n"))
                .append(Component.text("The survivors must repair a total of 5 ..")),
            Component.text("generators before they are able to open the gates. There are two gates on each side of the map.")
                .append(Component.text("\n\n"))
                .append(Component.text("If the killer manages to successfully down a survivor, the killer must pick them up and bring them to the nearest hook."))
                .append(Component.text("\n\n"))
                .append(Component.text("Once a survivor has ...")),
            Component.text("been hooked, they can either wait to be saved by another survivor, or risk trying to get off by holding sneak. ")
                .append(Component.text("(5% chance of survival, not recommended)").color(NamedTextColor.RED))
                .append(Component.text("\n\n").color(NamedTextColor.BLACK))
                .append(Component.text("Sounds complicated?"))
                .append(Component.text("\n\n"))
                .append(Component.text("Play a game or two and you will get the hang of it :)"))
        )

        writtenBook.setItemMeta(bookMeta)
        bukkitPlayer.inventory.setItem(4, dbbItem)

        bukkitPlayer.inventory.setItem(0, writtenBook)
    }

    fun reset(includeProfile: Boolean = false) {
        bukkitPlayer.gameMode = GameMode.ADVENTURE
        bukkitPlayer.clearActivePotionEffects()
        bukkitPlayer.inventory.clear()
        giveSpawnItems()
        bukkitPlayer.allowFlight = false
        bukkitPlayer.isFlying = false
        bukkitPlayer.flySpeed = 0.2F
        bukkitPlayer.walkSpeed = 0.2F
        bukkitPlayer.level = 0
        bukkitPlayer.exp = 0F
        selectedCharacter = null
        hasEscaped = false
        lives = 2

        bukkitPlayer.getAttribute(Attribute.MAX_HEALTH)?.apply {
            baseValue = 20.0
        }

        bukkitPlayer.getAttribute(Attribute.SCALE)?.apply {
            baseValue = 1.0
        }

        bukkitPlayer.healthScale = 20.0
        bukkitPlayer.health = 20.0

        isCrawling = false
        isImmobile = false

        if(includeProfile) {
            bukkitPlayer.playerProfile = originalProfile
        }
    }

 }