/*
 * Copyright (c) SuCraft 2022 sucraft.org
 */

package org.sucraft.common.itemstack.material

import org.bukkit.Material
import org.bukkit.NamespacedKey

val Material.keyKey
	get() = key.key

private fun nonLegacyMaterials() = Material.values().filter { !it.isLegacy }

private val materialByNamespacedKey: Map<NamespacedKey, Material> = nonLegacyMaterials().associateBy { it.key }

fun NamespacedKey.getMaterial() = materialByNamespacedKey[this]
