package com.cubedcraft.fortuneMC.registries

import com.cubedcraft.fortuneMC.PillarsOfFortune
import org.bukkit.NamespacedKey

data object NSKeyRegistry {
    private val plugin = PillarsOfFortune.instance

    val canPickup = NamespacedKey(plugin, "can_pickup")
    val itemId = NamespacedKey(plugin, "game_item_id")
    val itemRarity = NamespacedKey(plugin, "game_item_rarity")
    val itemMaxCharges = NamespacedKey(plugin, "item_max_charges")
    val itemCharges = NamespacedKey(plugin, "item_charges")
}