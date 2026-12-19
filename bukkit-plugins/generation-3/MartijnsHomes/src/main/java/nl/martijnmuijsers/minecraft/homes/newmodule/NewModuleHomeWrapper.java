package nl.martijnmuijsers.minecraft.homes.newmodule;

import org.bukkit.entity.Player;
import org.sucraft.modules.offlineplayerinformation.DetailedOfflinePlayer;

import lombok.Value;
import nl.martijnmuijsers.minecraft.homes.home.HomeSlot;

@Value
public class NewModuleHomeWrapper implements org.sucraft.modules.homes.Home {
	
	HomeSlot home;

	@Override
	public DetailedOfflinePlayer getOwner() {
		return new DetailedOfflinePlayer(home.getPlayerIdentifier().getUUID());
	}

	@Override
	public boolean isOwnedBy(DetailedOfflinePlayer player) {
		return getOwner().equals(player);
	}

	@Override
	public boolean isOwnedBy(Player player) {
		return getOwner().isPlayer(player);
	}

}
