package nl.martijnmuijsers.minecraft.rewardtokens.rewards;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import nl.martijnmuijsers.minecraft.rewardtokens.main.MartijnsRewardTokensPlugin;
import nl.martijnmuijsers.minecraft.rewardtokens.rewards.newhomes.BuyingHomesManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class RewardsManager {
	
	private static RewardsManager instance;
	public static RewardsManager instance() {
		if (instance == null) {
			instance = new RewardsManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private RewardsManager() {
		logger = new Logger(MartijnsRewardTokensPlugin.instance(), "Rewards");
		logger.info(Logger.initializingText);
		BuyingHomesManager.instance();
	}
	
	public List<RewardPack> getRewardPacks(Player player) {
		List<RewardPack> packs = new ArrayList<>();
		packs.add(BuyingHomesManager.instance().getNewHomePack(player));
		for (RewardPack basicPack : basicPacks) {
			packs.add(basicPack);
		}
		return packs;
	}
	
	/**
	 * Saves computation time if only this needs to be known
	 */
	public int getNumberOfRewardPacks(@SuppressWarnings("unused") Player player) {
		return basicPacks.length+1;
	}
	
	static final RewardPack[] basicPacks = {
//			new ItemRewardPack("Mineral pack", 25, "Gems, rocks, ores and more", new ItemStack[][] {
//					{
//						new ItemStack(Material.REDSTONE, 32)
//					},
//					{
//						new ItemStack(Material.REDSTONE, 16)
//					},
//					{
//						new ItemStack(Material.GOLD_INGOT, 1)
//					},
//					{
//						new ItemStack(Material.GOLD_INGOT, 2)
//					},
//					{
//						new ItemStack(Material.RAW_GOLD, 2)
//					},
//					{
//						new ItemStack(Material.RAW_GOLD, 4)
//					},
//					{
//						new ItemStack(Material.IRON_INGOT, 2)
//					},
//					{
//						new ItemStack(Material.IRON_INGOT, 3)
//					},
//					{
//						new ItemStack(Material.RAW_IRON, 4)
//					},
//					{
//						new ItemStack(Material.RAW_IRON, 6)
//					},
//					{
//						new ItemStack(Material.COPPER_INGOT, 3)
//					},
//					{
//						new ItemStack(Material.COPPER_INGOT, 5)
//					},
//					{
//						new ItemStack(Material.RAW_COPPER, 6)
//					},
//					{
//						new ItemStack(Material.RAW_COPPER, 10)
//					},
//					{
//						new ItemStack(Material.STONE, 32)
//					},
//					{
//						new ItemStack(Material.STONE, 64)
//					},
//					{
//						new ItemStack(Material.DEEPSLATE, 32)
//					},
//					{
//						new ItemStack(Material.DEEPSLATE, 64)
//					},
//					{
//						new ItemStack(Material.COBBLESTONE, 64)
//					},
//					{
//						new ItemStack(Material.COBBLESTONE, 64),
//						new ItemStack(Material.COBBLESTONE, 64)
//					},
//					{
//						new ItemStack(Material.COBBLED_DEEPSLATE, 64)
//					},
//					{
//						new ItemStack(Material.COBBLED_DEEPSLATE, 64),
//						new ItemStack(Material.COBBLED_DEEPSLATE, 64)
//					},
//					{
//						new ItemStack(Material.LAPIS_LAZULI, 15)
//					},
//					{
//						new ItemStack(Material.LAPIS_LAZULI, 30)
//					},
//					{
//						new ItemStack(Material.LAPIS_LAZULI, 5),
//						new ItemStack(Material.REDSTONE, 24)
//					},
//					{
//						new ItemStack(Material.LAPIS_LAZULI, 10),
//						new ItemStack(Material.STONE, 25)
//					},
//					{
//						new ItemStack(Material.LAPIS_LAZULI, 10),
//						new ItemStack(Material.DEEPSLATE, 25)
//					},
//					{
//						new ItemStack(Material.MOSSY_COBBLESTONE, 15)
//					},
//					{
//						new ItemStack(Material.MOSSY_COBBLESTONE, 30)
//					},
//					{
//						new ItemStack(Material.DIAMOND, 2)
//					},
//					{
//						new ItemStack(Material.DIAMOND, 3)
//					},
//					{
//						new ItemStack(Material.DIAMOND, 1),
//						new ItemStack(Material.IRON_INGOT, 1)
//					},
//					{
//						new ItemStack(Material.DIAMOND, 1),
//						new ItemStack(Material.RAW_IRON, 2)
//					},
//					{
//						new ItemStack(Material.LAPIS_ORE, 5),
//						new ItemStack(Material.REDSTONE_ORE, 5)
//					},
//					{
//						new ItemStack(Material.DEEPSLATE_LAPIS_ORE, 5),
//						new ItemStack(Material.DEEPSLATE_REDSTONE_ORE, 5)
//					},
//					{
//						new ItemStack(Material.COAL_ORE, 1),
//						new ItemStack(Material.DIAMOND_ORE, 1)
//					},
//					{
//						new ItemStack(Material.DEEPSLATE_COAL_ORE, 1),
//						new ItemStack(Material.DEEPSLATE_DIAMOND_ORE, 1)
//					},
//					{
//						new ItemStack(Material.IRON_ORE, 7),
//						new ItemStack(Material.GOLD_ORE, 7)
//					},
//					{
//						new ItemStack(Material.DEEPSLATE_IRON_ORE, 7),
//						new ItemStack(Material.DEEPSLATE_GOLD_ORE, 7)
//					},
//					{
//						new ItemStack(Material.COPPER_ORE, 9),
//						new ItemStack(Material.EMERALD_ORE, 1)
//					},
//					{
//						new ItemStack(Material.DEEPSLATE_COPPER_ORE, 9),
//						new ItemStack(Material.DEEPSLATE_EMERALD_ORE, 1)
//					},
//					{
//						new ItemStack(Material.COAL, 32)
//					},
//					{
//						new ItemStack(Material.OBSIDIAN, 6)
//					},
//					{
//						new ItemStack(Material.OBSIDIAN, 12)
//					},
//					{
//						new ItemStack(Material.CLAY_BALL, 18)
//					},
//					{
//						new ItemStack(Material.CLAY_BALL, 32)
//					},
//					{
//						new ItemStack(Material.GRAVEL, 10),
//						new ItemStack(Material.FLINT, 10)
//					},
//					{
//						new ItemStack(Material.FLINT, 14)
//					}
//			}, 2),
//			new ItemRewardPack("Tool pack", 18, "All tools you could need", new ItemStack[][] {
//					{
//						new ItemStack(Material.DIAMOND_PICKAXE, 1)
//					},
//					{
//						new ItemStack(Material.DIAMOND_AXE, 1)
//					},
//					{
//						new ItemStack(Material.DIAMOND_SHOVEL, 1)
//					},
//					{
//						new ItemStack(Material.DIAMOND_SWORD, 1)
//					},
//					{
//						new ItemStack(Material.DIAMOND_HOE, 1)
//					},
//					{
//						new ItemStack(Material.IRON_PICKAXE, 1),
//						new ItemStack(Material.STONE_PICKAXE, 2)
//					},
//					{
//						new ItemStack(Material.IRON_PICKAXE, 1),
//						new ItemStack(Material.STONE_PICKAXE, 1)
//					},
//					{
//						new ItemStack(Material.IRON_PICKAXE, 1)
//					},
//					{
//						new ItemStack(Material.IRON_AXE, 1),
//						new ItemStack(Material.STONE_AXE, 2)
//					},
//					{
//						new ItemStack(Material.IRON_AXE, 1),
//						new ItemStack(Material.STONE_AXE, 1)
//					},
//					{
//						new ItemStack(Material.IRON_AXE, 1)
//					},
//					{
//						new ItemStack(Material.IRON_SHOVEL, 1),
//						new ItemStack(Material.STONE_SHOVEL, 2)
//					},
//					{
//						new ItemStack(Material.IRON_SHOVEL, 1),
//						new ItemStack(Material.STONE_SHOVEL, 1)
//					},
//					{
//						new ItemStack(Material.IRON_SHOVEL, 1)
//					},
//					{
//						new ItemStack(Material.IRON_SWORD, 1),
//						new ItemStack(Material.STONE_SWORD, 2)
//					},
//					{
//						new ItemStack(Material.IRON_SWORD, 1),
//						new ItemStack(Material.STONE_SWORD, 1)
//					},
//					{
//						new ItemStack(Material.IRON_SWORD, 1)
//					},
//					{
//						new ItemStack(Material.IRON_HOE, 1),
//						new ItemStack(Material.STONE_HOE, 2)
//					},
//					{
//						new ItemStack(Material.IRON_HOE, 1),
//						new ItemStack(Material.STONE_HOE, 1)
//					},
//					{
//						new ItemStack(Material.IRON_HOE, 1)
//					},
//					{
//						new ItemStack(Material.DIAMOND_PICKAXE, 1)
//					},
//					{
//						new ItemStack(Material.DIAMOND_AXE, 1)
//					},
//					{
//						new ItemStack(Material.IRON_SHOVEL, 1),
//						new ItemStack(Material.FLINT_AND_STEEL, 1)
//					},
//					{
//						new ItemStack(Material.IRON_SWORD, 1),
//						new ItemStack(Material.FLINT_AND_STEEL, 1)
//					},
//					{
//						new ItemStack(Material.IRON_HOE, 1),
//						new ItemStack(Material.FLINT_AND_STEEL, 1)
//					},
//					{
//						new ItemStack(Material.IRON_SHOVEL, 1),
//						new ItemStack(Material.SHEARS, 1)
//					},
//					{
//						new ItemStack(Material.IRON_SWORD, 1),
//						new ItemStack(Material.SHEARS, 1)
//					},
//					{
//						new ItemStack(Material.IRON_HOE, 1),
//						new ItemStack(Material.SHEARS, 1)
//					},
//					{
//						new ItemStack(Material.GOLDEN_SWORD)
//					},
//					{
//						new ItemStack(Material.FISHING_ROD)
//					},
//					{
//						new ItemStack(Material.LEAD, 4)
//					},
//					{
//						new ItemStack(Material.COMPASS)
//					},
//					{
//						new ItemStack(Material.CLOCK)
//					},
//					{
//						new ItemStack(Material.BUCKET)
//					},
//					{
//						new ItemStack(Material.NAME_TAG, 4)
//					}
//			}, 1),
//			new ItemRewardPack("Exp pack", 8, "Experience in a bottle", new ItemStack[][] {
//					{
//						new ItemStack(Material.EXPERIENCE_BOTTLE, 14)
//					},
//					{
//						new ItemStack(Material.EXPERIENCE_BOTTLE, 18)
//					},
//					{
//						new ItemStack(Material.EXPERIENCE_BOTTLE, 20)
//					},
//					{
//						new ItemStack(Material.EXPERIENCE_BOTTLE, 26)
//					},
//					{
//						new ItemStack(Material.EXPERIENCE_BOTTLE, 30)
//					},
//					{
//						new ItemStack(Material.EXPERIENCE_BOTTLE, 34)
//					},
//					{
//						new ItemStack(Material.EXPERIENCE_BOTTLE, 26)
//					}
//			}, 1),
			new ItemRewardPack("Bedrock pack", 100, "One bedrock block", new ItemStack[][] {
					{
						new ItemStack(Material.BEDROCK)
					}
			}, 1),
			new ItemRewardPack("End portal pack", 200, "One end portal frame block", new ItemStack[][] {
					{
						new ItemStack(Material.END_PORTAL_FRAME)
					}
			}, 1)
			/*new ItemRewardPack("Rare pack", 400, "A rare item: end portal frame, nether star, elytra or totem of undying", new ItemStack[][] {
					{
						new ItemStack(Material.END_PORTAL_FRAME)
					},
					{
						new ItemStack(Material.NETHER_STAR)
					},
					{
						new ItemStack(Material.ELYTRA)
					},
					{
						new ItemStack(Material.TOTEM_OF_UNDYING)
					},
			}, 1)*/
	};
	
}
