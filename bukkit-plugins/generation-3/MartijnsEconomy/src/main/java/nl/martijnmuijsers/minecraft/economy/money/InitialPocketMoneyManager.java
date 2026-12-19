package nl.martijnmuijsers.minecraft.economy.money;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import nl.martijnmuijsers.minecraft.economy.api.MartijnsEconomyAPI;
import nl.martijnmuijsers.minecraft.economy.main.MartijnsEconomyPlugin;

public class InitialPocketMoneyManager implements Listener {
	
	private static final double initialPocketMoney = 10;
	
	private static InitialPocketMoneyManager instance = null;
	public static InitialPocketMoneyManager instance() {
		if (instance == null) {
			instance = new InitialPocketMoneyManager();
		}
		return instance;
	}
	
	private InitialPocketMoneyManager() {
		super();
		Bukkit.getPluginManager().registerEvents(this, MartijnsEconomyPlugin.instance());
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		if (!player.hasPlayedBefore()) {
			MartijnsEconomyAPI.addMoney(player, initialPocketMoney);
		}
	}
	
}
