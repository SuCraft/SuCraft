package nl.martijnmuijsers.minecraft.rewardtokens.rewards.newhomes;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.homes.command.CommandName;
import nl.martijnmuijsers.minecraft.homes.home.HomesManager;
import nl.martijnmuijsers.minecraft.homes.home.PlayerHomesList;
import nl.martijnmuijsers.minecraft.rewardtokens.rewards.RewardPack;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class NewHomeRewardPack extends RewardPack {
	
	public NewHomeRewardPack(int price, String description, int homeNumber) {
		super("Home " + homeNumber + " pack", price, description);
		this.homeNumber = homeNumber;
	}
	
	@Getter
	protected final int homeNumber;
	
	@Override
	public void onBuy(Player player) {
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
		homesList.addSlots(1);
		HomesManager.instance().saveToDatabase(homesList);
		BuyingHomesManager.instance().incrementNumberOfBoughtHomes(playerIdentifier);
		//player.sendMessage(ChatColor.WHITE + "Home sweet home, enjoy your home " + ChatColor.GRAY + homeNumber + ChatColor.WHITE + "!");
		//player.sendMessage(ChatColor.AQUA + "Enjoy your new home :) You can set it with " + ChatColor.WHITE + "/" + CommandName.SET_HOME.name + " " + homeNumber/* + ChatColor.AQUA + "!"*/);
		String message = ChatColor.AQUA + "You now have " + ChatColor.WHITE + homeNumber + ChatColor.AQUA + " homes! You can use " + ChatColor.WHITE + "/" + CommandName.SET_HOME.name + " " + homeNumber + ChatColor.AQUA + " to set your new home.";
		player.sendMessage(message);
	}
	
}
