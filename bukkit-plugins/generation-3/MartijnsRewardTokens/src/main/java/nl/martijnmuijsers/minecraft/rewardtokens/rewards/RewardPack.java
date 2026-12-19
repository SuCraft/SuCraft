package nl.martijnmuijsers.minecraft.rewardtokens.rewards;

import org.bukkit.entity.Player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class RewardPack {
	
	@Getter
	protected final String name;
	@Getter
	protected final int price;
	@Getter
	protected final String description;
	
	public abstract void onBuy(Player player);
	
}
