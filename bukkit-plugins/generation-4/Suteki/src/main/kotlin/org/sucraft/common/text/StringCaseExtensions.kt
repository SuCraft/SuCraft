/*
 * Copyright (c) SuCraft 2022 sucraft.org
 */

package org.sucraft.common.text

import org.bukkit.util.OldEnum

fun String.macroCaseToSpaceSeparatedCapitalized() =
	replace('_', ' ')
		.split(" ")
		.map { it.lowercase().replaceFirstChar(Character::toUpperCase) }
		.joinToString(" ") { it }

val <E : Any> E.nameSpaceSeparatedCapitalized
	get() =
        ((this as? Enum<*>)?.name ?: (this as OldEnum<*>).name()).macroCaseToSpaceSeparatedCapitalized()
