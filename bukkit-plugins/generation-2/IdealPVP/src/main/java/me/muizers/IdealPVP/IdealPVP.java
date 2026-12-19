package me.muizers.IdealPVP;

import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.projectiles.ProjectileSource;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

public class IdealPVP extends JavaPlugin implements Listener {

	public static final String pvpRegionNamePrefix = "scpvp";

	private WorldGuardPlugin wg = null;

	@Override
	public void onEnable() {
		log("Confirming folders...");
		log("Searching for WorldGuard...");
		wg = (WorldGuardPlugin) getServer().getPluginManager().getPlugin("WorldGuard");
		if (wg != null) {
			log(ChatColor.GREEN + "Hooked into " + wg.getDescription().getName() + " " + wg.getDescription().getVersion() + "!");
		} else {
			log(ChatColor.RED + "Could not load WorldGuard!");
		}
		log("Registering events...");
		getServer().getPluginManager().registerEvents(this, this);
		log(getDescription().getName() + " " + getDescription().getVersion() + " enabled!");
		log("Made by " + ChatColor.GREEN + "Muizers" + ChatColor.WHITE + " :)");
	}

	@Override
	public void onDisable() {
		log(getDescription().getName() + " " + getDescription().getVersion() + " disabled.");
		log("Made by " + ChatColor.GREEN + "Muizers" + ChatColor.WHITE + " :)");
	}

	void log(String msg) {
		getServer().getConsoleSender().sendMessage(ChatColor.WHITE + "[" + getDescription().getName() + "] " + msg);
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onPlayerItemDamage(PlayerItemDamageEvent event) {
		if (isInPVPArena(event.getPlayer().getLocation())) {
			event.setCancelled(true);
		}
	}

	public static final String pvpAlwaysOnPermission = "idealpvp.alwayson";
	public static final String pvpAlwaysOffPermission = "idealpvp.alwaysoff";

	@EventHandler(priority = EventPriority.LOW)
	public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
		Entity entityVictim = event.getEntity();
		if (entityVictim instanceof Player) {
			Player victim = (Player) entityVictim;
			Player damager = null;
			Entity entityDamager = event.getDamager();
			if (entityDamager instanceof Player) {
				damager = (Player) entityDamager;
			} else if (entityDamager instanceof Projectile) {
				ProjectileSource shooter = ((Projectile) entityDamager).getShooter();
				if (shooter instanceof Player) {
					damager = (Player) shooter;
				}
			}
			if (damager != null) {
				if (!damager.getUniqueId().equals(victim.getUniqueId())) {
					boolean cancel = false;
					if (victim.hasPermission(pvpAlwaysOffPermission)) {
						cancel = true;
					} else if (!damager.hasPermission(pvpAlwaysOnPermission) || !victim.hasPermission(pvpAlwaysOnPermission)) {
						Location damagerLocation = damager.getLocation();
						Location victimLocation = victim.getLocation();
						if (!isInSamePVPArena(damagerLocation, victimLocation)) {
							cancel = true;
						}
					}
					if (cancel) {
						event.setDamage(0);
						event.setCancelled(true);
					}
				}
			}
		}
	}

	public static boolean isInPVPArena(Location location) {
		World world = location.getWorld();
		RegionManager region_manager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(world));
		Map<String, ProtectedRegion> regions = region_manager.getRegions();
		Iterator<Entry<String, ProtectedRegion>> i = regions.entrySet().iterator();
		while (i.hasNext()) {
			Entry<String, ProtectedRegion> entry = i.next();
			if (entry.getKey().toLowerCase().startsWith(pvpRegionNamePrefix)) {
				if (entry.getValue().contains(location.getBlockX(), location.getBlockY(), location.getBlockZ())) {
					return true;
				}
			}
		}
		return false;
	}

	public static boolean isInSamePVPArena(Location location1, Location location2) {
		World world = location1.getWorld();
		RegionManager region_manager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(world));
		Map<String, ProtectedRegion> regions = region_manager.getRegions();
		Iterator<Entry<String, ProtectedRegion>> i = regions.entrySet().iterator();
		while (i.hasNext()) {
			Entry<String, ProtectedRegion> entry = i.next();
			if (entry.getKey().toLowerCase().startsWith(pvpRegionNamePrefix)) {
				if (entry.getValue().contains(location1.getBlockX(), location1.getBlockY(), location1.getBlockZ())) {
					if (entry.getValue().contains(location2.getBlockX(), location2.getBlockY(), location2.getBlockZ())) {
						return true;
					}
				}
			}
		}
		return false;
	}

	// when a command is executed
	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String commandLabel, String[] args) {
		if (sender instanceof Player) {
			readCommand((Player) sender, commandLabel, args);
		} else {
			readConsoleCommand(commandLabel, args);
		}
		return false;
	}

	// player commands
	@SuppressWarnings("unused")
	public void readCommand(Player p, String cmd, String[] args) {
		/*if (cmd.equalsIgnoreCase("setpvpspawn")) {
			if (p.hasPermission("idealpvp.setpvpspawn")) {
				pvpSpawnLocations.add(p.getLocation());
				p.sendMessage(ChatColor.GREEN + "PVP Spawn location added!");
			} else {
				p.sendMessage(ChatColor.RED + "You don't have permission for that.");
			}
		} else if (cmd.equalsIgnoreCase("ispvpworld")) {
			p.sendMessage(ChatColor.WHITE + "Is this world (\"" + ChatColor.GRAY + p.getWorld().getName() + ChatColor.WHITE + "\") PVP? " + (p.getWorld().getPVP()?(ChatColor.GREEN + "TRUE"):(ChatColor.RED + "FALSE")));
		}*/
	}

	// console commands
	@SuppressWarnings("unused")
	public void readConsoleCommand(String cmd, String[] args) {}

	// old debug
	/*@EventHandler(priority = EventPriority.LOWEST)
	public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Player) {
			Entity damager = event.getDamager();
			if (damager instanceof Player) {
				Player entityPlayer = (Player) entity;
				Player damagerPlayer = (Player) damager;
				System.out.println("IdealPVP debug | " + damagerPlayer.getName() + " is trying to hit " + entityPlayer.getName() + " a damge of " + event.getDamage() + " (cancelled=" + event.isCancelled() + ")");
				System.out.println("The listeners are:");
				RegisteredListener[] listeners = EntityDamageByEntityEvent.getHandlerList().getRegisteredListeners();
				for (RegisteredListener listener : listeners) {
					System.out.println("[Class='" + listener.getClass().getName() + "', Plugin='" + listener.getPlugin().getName() + "', Priority = '" + listener.getPriority().name() + "']");
				}
			}
		}
	}*/

}
