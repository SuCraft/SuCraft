package nl.martijnmuijsers.util.minecraft.player.skin;

import com.destroystokyo.paper.profile.PlayerProfile;
import net.skinsrestorer.api.PropertyUtils;
import net.skinsrestorer.api.SkinsRestorer;
import net.skinsrestorer.api.SkinsRestorerProvider;
import net.skinsrestorer.api.property.SkinProperty;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PlayerCustomSkinManager {

// 	private static PlayerCustomSkinManager instance;
// 	@SuppressWarnings("unused")
// 	public static PlayerCustomSkinManager instance() {
// 		if (instance == null) {
// 			new PlayerCustomSkinManager();
// 		}
// 		return instance;
// 	}
//
// 	public static Logger logger;
//     public final SkinsRestorer skinsRestorerApi;
//
// 	private PlayerCustomSkinManager() {
// 		instance = this;
// 		logger = new Logger(false, "Utils / Player custom skins");
// 		logger.info(Logger.initializingText);
//         skinsRestorerApi = SkinsRestorerProvider.get();
// 	}
//
//     public CompletableFuture<Boolean> dropPlayerHead(Player player) {
//         CompletableFuture<Boolean> future = new CompletableFuture<>();
//
//         SkinsRestorer skinsRestorer = SkinsRestorerProvider.get();
//
//         UUID playerId = player.getUUID();
//         String playerName = player.getPlainTextName();
//
//         // Retrieve the skin asynchronously.
//         Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
//             try {
//                 Optional<SkinProperty> skin =
//                     skinsRestorer.getPlayerStorage()
//                         .getSkinForPlayer(playerId, playerName);
//
//                 if (skin.isEmpty()) {
//                     future.complete(false);
//                     return;
//                 }
//
//                 String textureUrl =
//                     PropertyUtils.getSkinTextureUrl(skin.get());
//
//                 // Convert the texture URL into a profile texture.
//                 var url = URI.create(textureUrl).toURL();
//
//                 // Return to the main thread for Bukkit operations.
//                 Bukkit.getScheduler().runTask(plugin, () -> {
//                     if (!player.isOnline()) {
//                         future.complete(false);
//                         return;
//                     }
//
//                     try {
//                         ItemStack head = new ItemStack(Material.PLAYER_HEAD);
//                         SkullMeta meta = (SkullMeta) head.getItemMeta();
//
//                         PlayerProfile profile = Bukkit.createPlayerProfile(
//                             UUID.randomUUID(),
//                             playerName
//                         );
//
//                         profile.getTextures().setSkin(url);
//                         meta.setPlayerProfile(profile);
//
//                         head.setItemMeta(meta);
//
//                         Location location = player.getLocation();
//                         location.getWorld().dropItemNaturally(location, head);
//
//                         future.complete(true);
//                     } catch (Exception e) {
//                         future.completeExceptionally(e);
//                     }
//                 });
//
//             } catch (DataRequestException | Exception e) {
//                 future.completeExceptionally(e);
//             }
//         });
//
//         return future;
//     }
//
// 	public ItemStack getPlayerHeadItemStack(PlayerIdentifier playerIdentifier) {
// 		ItemStack itemStack = new ItemStack(Material.PLAYER_HEAD);
// //		// TODO 1.17
// //		try {
// //			Optional<String> optionalPlayerName = playerIdentifier.getName(true);
// //			if (optionalPlayerName.isPresent()) {
// //				String playerName = optionalPlayerName.get();
// //				String skinName = SkinsRestorerAPI.getApi().getSkinName(playerName);
// //				if (skinName == null) {
// //					skinName = playerName;
// //				}
// //				Object skinData = SkinsRestorerAPI.getApi().getSkinData(skinName);
// //				if (skinData != null) {
// //					if (skinData instanceof Property) {
// //						BukkitHeadAPI.setSkull(itemStack, ((Property) skinData).getValue());
// //					}
// //				}
// //			}
// //		} catch (Exception e) {
// //			logger.info("Exception while setting skull (using SkinsRestorer's BukkitHeadAPI.setSkull) of player head of player '" + playerIdentifier.getNameOrUUIDString(false) + "':");
// //			e.printStackTrace();
// //		}
// 		// Temp replacement for other code above
// //		try {
// //			ItemMeta itemMeta = ItemUtils.getGuaranteedItemMeta(itemStack);
// //			if (itemMeta instanceof SkullMeta) {
// //				SkullMeta skullMeta = (SkullMeta) itemMeta;
// //				skullMeta.setOwningPlayer(playerIdentifier.getOfflinePlayer(false).get());
// //				itemStack.setItemMeta(skullMeta);
// //			}
// //		} catch (Exception e) {}
// 		// Try for 1.17
// 		try {
// 			Optional<String> optionalPlayerName = playerIdentifier.getName(true);
// 			if (optionalPlayerName.isPresent()) {
// 				String playerName = optionalPlayerName.get();
// 				String skinName = this.skinsRestorerApi.getSkinStorage().get.getSkinName(playerName);
// 				if (skinName == null) {
// 					skinName = playerName;
// 				}
// 				IProperty skinData = SkinsRestorerAPI.getApi().getSkinData(skinName);
// 				if (skinData != null) {
// 					if (skinData instanceof Property) {
// 						BukkitHeadAPI.setSkull(itemStack, ((Property) skinData).getValue());
// 					}
// 				}
// 			}
// 		} catch (Exception e) {
// 			logger.info("Exception while setting skull (using SkinsRestorer's BukkitHeadAPI.setSkull) of player head of player '" + playerIdentifier.getNameOrUUIDString(false) + "':");
// 			e.printStackTrace();
// 		}
// 		return itemStack;
// 	}
//
// 	private boolean isPlayerHeadPreprocessingStarted = false;
// 	private static final long playerHeadPreprocessingInterval = 5*60*20;
// 	private static final boolean preprocessPlayerHeadsLogToConsole = false;
//
// 	public void startPlayerHeadPreprocessing(TypicalPlugin plugin) {
// 		if (isPlayerHeadPreprocessingStarted) {
// 			return;
// 		}
// 		isPlayerHeadPreprocessingStarted = true;
// 		new BukkitRunnable() {
//
// 			@Override
// 			public void run() {
// 				if (preprocessPlayerHeadsLogToConsole) {
// 					logger.info("Simulating player heads...");
// 				}
// 				long startTime = System.currentTimeMillis();
// 				Set<PlayerIdentifier> playerIdentifiersToSimulate = new HashSet<>();
// 				for (Plugin existingPlugin : Bukkit.getPluginManager().getPlugins()) {
// 					if (existingPlugin instanceof TypicalPlugin) {
// 						TypicalPlugin typicalPlugin = (TypicalPlugin) existingPlugin;
// 						if (typicalPlugin.usesPlayerHeadProcessing()) {
// 							playerIdentifiersToSimulate.addAll(typicalPlugin.getPlayerHeadsToPreprocess());
// 						}
// 					}
// 				}
// 				List<PlayerIdentifier> playerIdentifiersToSimulateList = new ArrayList<>(playerIdentifiersToSimulate);
// 				for (int i = 0; i < playerIdentifiersToSimulate.size(); i += 6*9) {
// 					Inventory fakeInventory = Bukkit.createInventory(null, 6*9);
// 					for (int j = i; j < i + 6*9 && j < playerIdentifiersToSimulate.size(); j++) {
// 						ItemStack itemStack = ItemStackBuilder.create(playerIdentifiersToSimulateList.get(j).getHeadItemStack()).build();
// 						itemStack = ItemStackBuilder.createTypicalForInterfaceInventory(itemStack).build();
// 						itemStack = ItemStackBuilder.create(itemStack).setUnusablePersistentData().build();
// 						fakeInventory.setItem(j - i, itemStack);
// 					}
// 					fakeInventory.getContents();
// 					fakeInventory.clear();
// 				}
// 				long endTime = System.currentTimeMillis();
// 				if (preprocessPlayerHeadsLogToConsole) {
// 					logger.info("Finished simulating " + playerIdentifiersToSimulateList.size() + " player heads (took " + (endTime-startTime) + " ms)");
// 				}
// 			}
//
// 		}.runTaskTimerAsynchronously(plugin, 5, playerHeadPreprocessingInterval);
// 	}

    public static ItemStack getTexturedHeadItemStackSync(JavaPlugin plugin, PlayerIdentifier playerIdentifier) {
        try {
            return getTexturedHeadItemStack(plugin, playerIdentifier, false).get();
        } catch (Exception _) {
            return new ItemStack(Material.PLAYER_HEAD);
        }
    }

    public static CompletableFuture<ItemStack> getTexturedHeadItemStack(JavaPlugin plugin, PlayerIdentifier playerIdentifier, boolean async) {
        CompletableFuture<ItemStack> future = new CompletableFuture<>();

        UUID playerId = playerIdentifier.getUUID();
        String playerName = playerIdentifier.getName(false).orElse(null);
        if (playerName == null) {
            future.complete(new ItemStack(Material.PLAYER_HEAD));
        }

        SkinsRestorer skinsRestorer = SkinsRestorerProvider.get();

        Runnable lookupSkinTask = () -> {
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            try {
                Optional<SkinProperty> skin = skinsRestorer.getPlayerStorage().getSkinForPlayer(playerId, playerName);

                if (skin.isEmpty()) {
                    future.complete(head);
                    return;
                }

                String textureUrl = PropertyUtils.getSkinTextureUrl(skin.get());

                // Convert the texture URL into a profile texture.
                var url = java.net.URI.create(textureUrl).toURL();

                Runnable applySkinTask = () -> {
                    try {
                        SkullMeta meta = (SkullMeta) head.getItemMeta();

                        PlayerProfile profile = Bukkit.createProfile(
                            UUID.randomUUID(),
                            playerName
                        );

                        profile.getTextures().setSkin(url);
                        meta.setPlayerProfile(profile);

                        head.setItemMeta(meta);

                        future.complete(head);
                    } catch (Exception e) {
                        future.completeExceptionally(e);
                    }
                };
                if (async) {
                    Bukkit.getScheduler().runTask(plugin, applySkinTask);
                } else {
                    applySkinTask.run();
                }

            } catch (Exception e) {
                future.completeExceptionally(e);
            }
        };
        if (async) {
            Bukkit.getScheduler().runTaskAsynchronously(plugin, lookupSkinTask);
        } else {
            lookupSkinTask.run();
        }

        return future;
    }

    public static CompletableFuture<Boolean> dropPlayerHead(JavaPlugin plugin, Player player) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();

        SkinsRestorer skinsRestorer = SkinsRestorerProvider.get();

        UUID playerId = player.getUniqueId();
        String playerName = player.getName();

        // Retrieve the skin asynchronously.
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                Optional<SkinProperty> skin = skinsRestorer.getPlayerStorage().getSkinForPlayer(playerId, playerName);

                if (skin.isEmpty()) {
                    future.complete(false);
                    return;
                }

                String textureUrl = PropertyUtils.getSkinTextureUrl(skin.get());

                // Convert the texture URL into a profile texture.
                var url = java.net.URI.create(textureUrl).toURL();

                // Return to the main thread for Bukkit operations.
                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (!player.isOnline()) {
                        future.complete(false);
                        return;
                    }

                    try {
                        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
                        SkullMeta meta = (SkullMeta) head.getItemMeta();

                        PlayerProfile profile = Bukkit.createProfile(
                            UUID.randomUUID(),
                            playerName
                        );

                        profile.getTextures().setSkin(url);
                        meta.setPlayerProfile(profile);

                        head.setItemMeta(meta);

                        Location location = player.getLocation();
                        location.getWorld().dropItemNaturally(location, head);

                        future.complete(true);
                    } catch (Exception e) {
                        future.completeExceptionally(e);
                    }
                });

            } catch (Exception e) {
                future.completeExceptionally(e);
            }
        });

        return future;
    }

}
