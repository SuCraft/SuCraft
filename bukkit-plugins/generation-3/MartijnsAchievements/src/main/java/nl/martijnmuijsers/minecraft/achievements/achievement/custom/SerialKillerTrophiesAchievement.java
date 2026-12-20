package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class SerialKillerTrophiesAchievement extends CustomAchievement {
	
	private static final NamespacedKey customMobHeadKey = new NamespacedKey("sucraft", "custom_mob_head");
	
	private static final long checkIntervalInTicks = 20; // 1 second
	private static final int differentHeadsNeeded = 10;
	
	@Override
	public String getAchievementId() {
		return "serial_killer_trophies";
	}
	
	public SerialKillerTrophiesAchievement() {
		super();
		logger.info(Logger.schedulingTasksText);
		SchedulerUtils.runTimerWhenPlayersAreOnline(MartijnsAchievementsPlugin.instance(), () -> {
			for (Player player : Bukkit.getOnlinePlayers()) {
				if (!hasBeenCompletedBy(player)) {
					List<ItemStack> heads = new ArrayList<>();
					forContents: for (ItemStack itemStack : player.getInventory().getContents()) {
						if (itemStack != null) {
							if (itemStack.getType() == Material.PLAYER_HEAD) {
								if (itemStack.hasItemMeta()) {
									ItemMeta meta = itemStack.getItemMeta();
									if (meta != null) {
										if (meta.getPersistentDataContainer().has(customMobHeadKey)) {
											continue forContents;
										}
									}
								}
								for (ItemStack otherHead : heads) {
									if (otherHead.isSimilar(itemStack)) {
										continue forContents;
									}
								}
								heads.add(itemStack);
								if (heads.size() >= differentHeadsNeeded) {
									break forContents;
								}
							}
						}
					}
					if (heads.size() >= differentHeadsNeeded) {
						markAsCompleted(player);
					}
				}
			}
		}, checkIntervalInTicks);
	}
	
}
