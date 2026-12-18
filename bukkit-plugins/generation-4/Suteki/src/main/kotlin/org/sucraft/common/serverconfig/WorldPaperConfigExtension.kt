/*
 * Copyright (c) SuCraft 2022 sucraft.org
 */

package org.sucraft.common.serverconfig

import org.bukkit.World
import org.bukkit.craftbukkit.CraftWorld

val World.paperConfig get() = (this as CraftWorld).handle.paperConfig()
