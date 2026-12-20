package nl.martijnmuijsers.minecraft.achievements.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.lang3.text.WordUtils;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.sucraft.common.itemstack.material.MaterialCategoryExtensionsKt;

import io.papermc.paper.text.PaperComponents;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementManager;
import nl.martijnmuijsers.minecraft.achievements.achievement.custom.ExperienceInEverythingAchievement;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsList;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.achievements.activity.AchievementsGUIActivity;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.activity.ActivityManager;
import nl.martijnmuijsers.util.minecraft.command.SubArgument;
import nl.martijnmuijsers.util.minecraft.command.TabCompletion;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommand;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.item.ItemUtils;
import nl.martijnmuijsers.util.minecraft.player.AdvancementUtils;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.string.StringUtils;

public class CommandManager extends TypicalCommandManager {
	
	private static CommandManager instance;
	public static CommandManager instance() {
		if (instance == null) {
			instance = new CommandManager();
		}
		return instance;
	}
	
	private CommandManager() {
		super(MartijnsAchievementsPlugin.instance());
	}
	
	public static final TypicalCommand[] commands = {
			
			TypicalCommand.createOnlyPlayer(CommandName.CHECK_ACHIEVEMENTS.name, (player, command, label, arguments) -> {
				AchievementsGUIActivity potentialGUIActivityToOpen = new AchievementsGUIActivity(player);
				if (arguments.length > 0) {
					SubArgument subArgument = getSubArgument(arguments[0], MartijnsAchievementsSubArgument.ACHIEVEMENTS).orElse(null);
					if (subArgument != null && subArgument.equals(MartijnsAchievementsSubArgument.ACHIEVEMENTS_TOP)) {
						potentialGUIActivityToOpen.setViewTopAtOpen(true);
					} else {
						if (!(subArgument != null && subArgument.equals(MartijnsAchievementsSubArgument.ACHIEVEMENTS_SEE))) {
							Optional<Achievement> achievement = AchievementManager.instance().getAchievementByGivenArguments(arguments);
							if (achievement.isPresent()) {
								potentialGUIActivityToOpen.setChosenAchievementToView(achievement.get());
							} else {
								Optional<PlayerIdentifier> optionalFoundOtherPlayer = findPlayerElseSendNotFoundOrOnline(player, arguments[0], false, true);
								Optional<PlayerAchievementsList> optionalFoundAchievementsList = optionalFoundOtherPlayer.flatMap(foundOtherPlayer -> Optional.ofNullable(PlayerAchievementsManager.instance().getAchievementsListOrNullIfNotExists(foundOtherPlayer)));
								if (optionalFoundAchievementsList.isPresent()) {
									PlayerIdentifier foundOtherPlayer = optionalFoundOtherPlayer.get();
									potentialGUIActivityToOpen.setChosenPlayerIdentifierToView(foundOtherPlayer);
								} else {
									player.sendMessage(ChatColor.GRAY + "There is no achievement called " + ChatColor.WHITE + String.join(" ", arguments) + ChatColor.GRAY + ".");
									return;
								}
							}
						}
					}
				}
				ActivityManager.instance().startActivity(potentialGUIActivityToOpen);
			}, (player, command, alias, arguments) -> {
				List<String> completions = new ArrayList<>();
				if (arguments.length == 1) {
					addSubArgumentsToCompletions(completions, MartijnsAchievementsSubArgument.ACHIEVEMENTS);
					completions.addAll(TabCompletion.ONLINE_PLAYERS.onTabComplete(player, command, alias, arguments));
				}
				String argumentString = StringUtils.concatenateSpaced(arguments);
				@NotNull String lowerCaseArgumentString = argumentString.toLowerCase();
				String argumentStringExceptLast;
				if (arguments.length > 1) {
					String[] argumentsExceptLast = new String[arguments.length-1];
					for (int i = 0; i < argumentsExceptLast.length; i++) {
						argumentsExceptLast[i] = arguments[i];
					}
					argumentStringExceptLast = StringUtils.concatenateSpaced(argumentsExceptLast);
				} else {
					argumentStringExceptLast = null;
				}
				completions.addAll(AchievementManager.instance().getAchievementsVisibleInCommandCompletion(player).stream().map(Achievement::getName).filter(name -> name.toLowerCase().startsWith(lowerCaseArgumentString)).map(name -> argumentStringExceptLast == null ? name : name.substring(argumentStringExceptLast.length() + 1)).collect(Collectors.toList()));
				return completions;
			}),
			
			TypicalCommand.createOnlyPlayer(CommandName.CHECK_ACHIEVEMENT_HIGHSCORES.name, (player, command, label, arguments) -> {
				AchievementsGUIActivity guiActivityToOpen = new AchievementsGUIActivity(player);
				guiActivityToOpen.setViewTopAtOpen(true);
				ActivityManager.instance().startActivity(guiActivityToOpen);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.create(CommandName.GRANT_ACHIEVEMENT.name, (sender, command, label, arguments) -> {
				if (arguments.length <= 1) {
					sender.sendMessage(ChatColor.WHITE + "/" + CommandName.GRANT_ACHIEVEMENT.name + " <player> <id>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Grant an achievement to someone");
					sender.sendMessage(ChatColor.WHITE + "/" + CommandName.GRANT_ACHIEVEMENT.name + " <player> <id> --id" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Grant an achievement to someone even if currently no achievement with that id exists");
				} else {
					Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(sender, arguments[0], false, false);
					if (optionalFoundPlayer.isPresent()) {
						PlayerIdentifier foundPlayer = optionalFoundPlayer.get();
						String achievementId = arguments[1];
						Optional<Achievement> optionalAchievement = AchievementManager.instance().getAchievementById(achievementId);
						if ((arguments.length <= 2 || !arguments[2].equalsIgnoreCase("--id")) && optionalAchievement.isEmpty()) {
							sender.sendMessage(ChatColor.RED + "No achievement with the id " + ChatColor.WHITE + achievementId + ChatColor.RED + " exists.");
						} else {
							PlayerAchievementsList playerAchievementsList = PlayerAchievementsManager.instance().getAchievementsListOrNew(foundPlayer);
							boolean hasCompleted = optionalAchievement.map(playerAchievementsList::hasCompleted).orElse(playerAchievementsList.hasCompleted(achievementId));
							String achievementText = optionalAchievement.map(Achievement::getName).orElse(achievementId);
							if (hasCompleted) {
								sender.sendMessage(ChatColor.RED + "Achievement " + ChatColor.WHITE + achievementText + ChatColor.RED + " has already been completed by " + ChatColor.WHITE + arguments[0] + ChatColor.RED + ".");
							} else {
								sender.sendMessage(ChatColor.GREEN + "Marked achievement " + (optionalAchievement.isEmpty() ? "id " : "") + ChatColor.WHITE + achievementText + ChatColor.GREEN + " as completed by " + ChatColor.WHITE + arguments[0] + ChatColor.GREEN + "!");
								if (optionalAchievement.isPresent()) {
									playerAchievementsList.markAsCompleted(optionalAchievement.get());
								} else {
									playerAchievementsList.markAsCompleted(achievementId);
								}
							}
						}
					}
				}
			}, (sender, command, alias, arguments) -> {
				List<String> completions = new ArrayList<>();
				if (arguments.length <= 1) {
					completions.addAll(TabCompletion.ONLINE_PLAYERS.onTabComplete(sender, command, alias, arguments));
				} else if (arguments.length == 2) {
					completions.addAll(AchievementManager.instance().getAchievements().stream().map(Achievement::getId).collect(Collectors.toList()));
				}
				return completions;
			}),
			
			TypicalCommand.createOnlyPlayer(CommandName.TEST_EXPERIENCE_IN_EVERYTHING_ACHIEVEMENT.name, (player, command, label, arguments) -> {
				final Material[] shulkerBoxTypes = {
						Material.SHULKER_BOX,
						Material.BLACK_SHULKER_BOX,
						Material.BLUE_SHULKER_BOX,
						Material.BROWN_SHULKER_BOX,
						Material.CYAN_SHULKER_BOX,
						Material.GRAY_SHULKER_BOX,
						Material.GREEN_SHULKER_BOX,
						Material.LIGHT_BLUE_SHULKER_BOX,
						Material.LIGHT_GRAY_SHULKER_BOX,
						Material.LIME_SHULKER_BOX,
						Material.MAGENTA_SHULKER_BOX,
						Material.ORANGE_SHULKER_BOX,
						Material.PINK_SHULKER_BOX,
						Material.PURPLE_SHULKER_BOX,
						Material.RED_SHULKER_BOX,
						Material.WHITE_SHULKER_BOX,
						Material.YELLOW_SHULKER_BOX
				};
				final int shulkerBoxSize = 3 * 9;
				int shulkerBoxI = 0;
				int neededMaterialI = 0;
				while (true) {
					if (neededMaterialI >= ExperienceInEverythingAchievement.materialsNeeded.length) {
						break;
					}
					ItemStack shulkerBoxItemStack = new ItemStack(shulkerBoxTypes[shulkerBoxI < shulkerBoxTypes.length ? shulkerBoxI : 0]);
					BlockStateMeta meta = ItemUtils.getGuaranteedItemMeta(shulkerBoxItemStack, BlockStateMeta.class);
					ShulkerBox shulkerBox = (ShulkerBox) meta.getBlockState();
					fillShulkerBox: for (int shulkerBoxInventoryItemI = 0; shulkerBoxInventoryItemI < shulkerBoxSize; shulkerBoxInventoryItemI++) {
						Material neededMaterial;
						while (true) {
							if (neededMaterialI >= ExperienceInEverythingAchievement.materialsNeeded.length) {
								break fillShulkerBox;
							}
							neededMaterial = ExperienceInEverythingAchievement.materialsNeeded[neededMaterialI];
							neededMaterialI++;
							if (MaterialCategoryExtensionsKt.isUncoloredOrColoredShulkerBox(neededMaterial)) {
								continue;
							}
							break;
						}
						shulkerBox.getInventory().addItem(new ItemStack(neededMaterial));
					}
					meta.setBlockState(shulkerBox);
					shulkerBoxItemStack.setItemMeta(meta);
					player.getWorld().dropItem(player.getLocation(), shulkerBoxItemStack);
					shulkerBoxI++;
				}
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.CHECK_PROGRESS.name, (player, command, label, arguments) -> {
				boolean sendAllProgressCheckables = false;
				if (arguments.length == 0) {
					sendAllProgressCheckables = true;
				} else {
					sendAllProgressCheckables = true;
					@Nullable SubArgument subArgument = getSubArgument(arguments[0], ProgressCheckable.subArguments).orElse(null);
					if (subArgument != null) {
						@Nullable ProgressCheckable progressCheckable = ProgressCheckable.getBySubArgument(subArgument);
						if (progressCheckable != null) {
							sendAllProgressCheckables = false;
							player.sendMessage(ChatColor.GRAY + "Your progress towards " + ChatColor.WHITE + progressCheckable.getDisplayName() + ChatColor.GRAY + ":");
							switch (progressCheckable) {
							// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
							case EXPERIENCE_IN_EVERYTHING:
								{
//									Set<Material> missingMaterials = new HashSet<>(ExperienceInEverythingAchievement.getMissingUniqueNeededMaterials(player));
//									List<Material> individualNeededMaterials = new ArrayList<>();
//									boolean hasEveryAnvil = true;
//									boolean hasEveryAxe = true;
//									boolean hasEveryBannerPattern = true;
//									boolean hasEveryBed = true;
//									boolean hasEveryBoat = true;
//									boolean hasEveryBoots = true;
//									boolean hasEveryButton = true;
//									boolean hasEveryCandle = true;
//									boolean hasEveryCarpet = true;
//									boolean hasEveryNonElytraChestplate = true;
//									boolean hasEveryConcrete = true;
//									boolean hasEveryConcretePowder = true;
//									boolean hasEveryCopperBlock = true;
//									boolean hasEveryCoral = true;
//									boolean hasEveryCoralBlock = true;
//									boolean hasEveryCoralFan = true;
//									boolean hasEveryDeepslateOre = true;
//									boolean hasEveryDoor = true;
//									boolean hasEveryDye = true;
//									boolean hasEveryFence = true;
//									boolean hasEveryFenceGate = true;
//									boolean hasEveryGlazedTerracotta = true;
//									boolean hasEveryHelmet = true;
//									boolean hasEveryHoe = true;
//									boolean hasEveryHorseArmor = true;
//									boolean hasEveryLeaves = true;
//									boolean hasEveryLeggings = true;
//									boolean hasEveryMusicDisc = true;
//									boolean hasEveryNetherOre = true;
//									boolean hasEveryPickaxe = true;
//									boolean hasEveryPlanks = true;
//									boolean hasEveryPressurePlate = true;
//									boolean hasEveryShovel = true;
//									boolean hasEveryShulkerBox = true;
//									boolean hasEverySlab = true;
//									boolean hasEveryStainedGlass = true;
//									boolean hasEveryStainedGlassPane = true;
//									boolean hasEveryStairs = true;
//									boolean hasEveryBanner = true;
//									boolean hasEverySapling = true;
//									boolean hasEverySign = true;
//									boolean hasEveryStoneOre = true;
//									boolean hasEveryStrippedLog = true;
//									boolean hasEveryStrippedWood = true;
//									boolean hasEverySword = true;
//									boolean hasEveryTrapdoor = true;
//									boolean hasEveryUnglazedTerracotta = true;
//									boolean hasEveryUnstrippedLog = true;
//									boolean hasEveryUnstrippedWood = true;
//									boolean hasEveryWall = true;
//									boolean hasEveryWool = true;
//									for (Material type : ExperienceInEverythingAchievement.materialsNeeded) {
//										if (MaterialGroups.isAnvil(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryAnvil = false;
//											}
//										} else if (MaterialGroups.isAxe(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryAxe = false;
//											}
//										} else if (MaterialGroups.isBannerPattern(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryBannerPattern = false;
//											}
//										} else if (MaterialGroups.isBed(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryBed = false;
//											}
//										} else if (MaterialGroups.isBoat(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryBoat = false;
//											}
//										} else if (MaterialGroups.isBoots(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryBoots = false;
//											}
//										} else if (MaterialGroups.isButton(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryButton = false;
//											}
//										} else if (MaterialGroups.isCandle(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryCandle = false;
//											}
//										} else if (MaterialGroups.isCarpet1_17(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryCarpet = false;
//											}
//										} else if (MaterialGroups.isNonElytraChestplate(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryNonElytraChestplate = false;
//											}
//										} else if (MaterialGroups.isConcrete(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryConcrete = false;
//											}
//										} else if (MaterialGroups.isConcretePowder(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryConcretePowder = false;
//											}
//										} else if (MaterialGroups.isNonRawCopperBlock(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryCopperBlock = false;
//											}
//										} else if (MaterialGroups.isAliveOrDeadCoral(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryCoral = false;
//											}
//										} else if (MaterialGroups.isAliveOrDeadCoralBlock(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryCoralBlock = false;
//											}
//										} else if (MaterialGroups.isAliveOrDeadCoralNonWallFan(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryCoralFan = false;
//											}
//										} else if (MaterialGroups.isDeepslateOre(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryDeepslateOre = false;
//											}
//										} else if (MaterialGroups.isDoor(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryDoor = false;
//											}
//										} else if (MaterialGroups.isDye(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryDye = false;
//											}
//										} else if (MaterialGroups.isFence(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryFence = false;
//											}
//										} else if (MaterialGroups.isFenceGate(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryFenceGate = false;
//											}
//										} else if (MaterialGroups.isGlazedTerracotta(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryGlazedTerracotta = false;
//											}
//										} else if (MaterialGroups.isHelmet(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryHelmet = false;
//											}
//										} else if (MaterialGroups.isHoe(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryHoe = false;
//											}
//										} else if (MaterialGroups.isHorseArmor(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryHorseArmor = false;
//											}
//										} else if (MaterialGroups.isLeaves(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryLeaves = false;
//											}
//										} else if (MaterialGroups.isLeggings(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryLeggings = false;
//											}
//										} else if (MaterialGroups.isMusicDisc(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryMusicDisc = false;
//											}
//										} else if (MaterialGroups.isNetherOre(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryNetherOre = false;
//											}
//										} else if (MaterialGroups.isPickaxe(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryPickaxe = false;
//											}
//										} else if (MaterialGroups.isPlanks(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryPlanks = false;
//											}
//										} else if (MaterialGroups.isPressurePlate(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryPressurePlate = false;
//											}
//										} else if (MaterialGroups.isShovel(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryShovel = false;
//											}
//										} else if (MaterialGroups.isShulkerBox(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryShulkerBox = false;
//											}
//										} else if (MaterialGroups.isSlab(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEverySlab = false;
//											}
//										} else if (MaterialGroups.isStainedGlass(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryStainedGlass = false;
//											}
//										} else if (MaterialGroups.isStainedGlassPane(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryStainedGlassPane = false;
//											}
//										} else if (MaterialGroups.isStairs(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryStairs = false;
//											}
//										} else if (MaterialGroups.isStandingBanner(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryBanner = false;
//											}
//										} else if (MaterialGroups.isOverworldSapling(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEverySapling = false;
//											}
//										} else if (MaterialGroups.isStandingSign(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEverySign = false;
//											}
//										} else if (MaterialGroups.isStoneOre(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryStoneOre = false;
//											}
//										} else if (MaterialGroups.isStrippedNetherStem(type) || MaterialGroups.isStrippedOverworldLog(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryStrippedLog = false;
//											}
//										} else if (MaterialGroups.isStrippedNetherHyphae(type) || MaterialGroups.isStrippedOverworldWood(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryStrippedWood = false;
//											}
//										} else if (MaterialGroups.isSword(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEverySword = false;
//											}
//										} else if (MaterialGroups.isTrapdoor(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryTrapdoor = false;
//											}
//										} else if (MaterialGroups.isUnglazedColoredOrUncoloredTerracotta(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryUnglazedTerracotta = false;
//											}
//										} else if (MaterialGroups.isUnstrippedNetherStem(type) || MaterialGroups.isUnstrippedOverworldLog(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryUnstrippedLog = false;
//											}
//										} else if (MaterialGroups.isUnstrippedNetherHyphae(type) || MaterialGroups.isUnstrippedOverworldWood(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryUnstrippedWood = false;
//											}
//										} else if (MaterialGroups.isWall(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryWall = false;
//											}
//										} else if (MaterialGroups.isWool(type)) {
//											if (missingMaterials.contains(type)) {
//												hasEveryWool = false;
//											}
//										} else {
//											individualNeededMaterials.add(type);
//										}
//									}
//									List<Pair<String, Boolean>> textsAndCompletions = individualNeededMaterials.stream()
//											.map(material -> new Pair<>(StandardItemStackNameManager.instance().getStandardName(material).orElse(WordUtils.capitalizeFully(material.name().replace('_', ' '), new char[] {' '})), !missingMaterials.contains(material)))
//											.collect(Collectors.toList());
//									textsAndCompletions = new ArrayList<>(textsAndCompletions);
//									textsAndCompletions.add(new Pair<>("Every Anvil", hasEveryAnvil));
//									textsAndCompletions.add(new Pair<>("Every Axe", hasEveryAxe));
//									textsAndCompletions.add(new Pair<>("Every Banner Pattern", hasEveryBannerPattern));
//									textsAndCompletions.add(new Pair<>("Every Bed", hasEveryBed));
//									textsAndCompletions.add(new Pair<>("Every Boat", hasEveryBoat));
//									textsAndCompletions.add(new Pair<>("All Boots", hasEveryBoots));
//									textsAndCompletions.add(new Pair<>("Every Button", hasEveryButton));
//									textsAndCompletions.add(new Pair<>("Every Candle", hasEveryCandle));
//									textsAndCompletions.add(new Pair<>("Every Carpet", hasEveryCarpet));
//									textsAndCompletions.add(new Pair<>("Every Chestplate", hasEveryNonElytraChestplate));
//									textsAndCompletions.add(new Pair<>("Every Concrete", hasEveryConcrete));
//									textsAndCompletions.add(new Pair<>("Every Concrete Powder", hasEveryConcretePowder));
//									textsAndCompletions.add(new Pair<>("Every Copper Block", hasEveryCopperBlock));
//									textsAndCompletions.add(new Pair<>("Every Coral", hasEveryCoral));
//									textsAndCompletions.add(new Pair<>("Every Coral Block", hasEveryCoralBlock));
//									textsAndCompletions.add(new Pair<>("Every Coral Fan", hasEveryCoralFan));
//									textsAndCompletions.add(new Pair<>("Every Door", hasEveryDoor));
//									textsAndCompletions.add(new Pair<>("Every Dye", hasEveryDye));
//									textsAndCompletions.add(new Pair<>("Every Fence", hasEveryFence));
//									textsAndCompletions.add(new Pair<>("Every Fence Gate", hasEveryFenceGate));
//									textsAndCompletions.add(new Pair<>("Every Glazed Terracotta", hasEveryGlazedTerracotta));
//									textsAndCompletions.add(new Pair<>("Every Helmet", hasEveryHelmet));
//									textsAndCompletions.add(new Pair<>("Every Hoe", hasEveryHoe));
//									textsAndCompletions.add(new Pair<>("Every Horse Armor", hasEveryHorseArmor));
//									textsAndCompletions.add(new Pair<>("All Leaves", hasEveryLeaves));
//									textsAndCompletions.add(new Pair<>("All Leggings", hasEveryLeggings));
//									textsAndCompletions.add(new Pair<>("Every Music Disc", hasEveryMusicDisc));
//									textsAndCompletions.add(new Pair<>("Every Pickaxe", hasEveryPickaxe));
//									textsAndCompletions.add(new Pair<>("Every Ore in Stone", hasEveryStoneOre));
//									textsAndCompletions.add(new Pair<>("Every Ore in Deepslate", hasEveryDeepslateOre));
//									textsAndCompletions.add(new Pair<>("Every Ore in the Nether", hasEveryNetherOre));
//									textsAndCompletions.add(new Pair<>("All Planks", hasEveryPlanks));
//									textsAndCompletions.add(new Pair<>("Every Pressure Plate", hasEveryPressurePlate));
//									textsAndCompletions.add(new Pair<>("Every Shovel", hasEveryShovel));
//									textsAndCompletions.add(new Pair<>("Every Shulker Box", hasEveryShulkerBox));
//									textsAndCompletions.add(new Pair<>("Every Slab", hasEverySlab));
//									textsAndCompletions.add(new Pair<>("Every Stained Glass", hasEveryStainedGlass));
//									textsAndCompletions.add(new Pair<>("Every Stained Glass Pane", hasEveryStainedGlassPane));
//									textsAndCompletions.add(new Pair<>("All Stairs", hasEveryStairs));
//									textsAndCompletions.add(new Pair<>("Every Banner", hasEveryBanner));
//									textsAndCompletions.add(new Pair<>("Every Sapling", hasEverySapling));
//									textsAndCompletions.add(new Pair<>("Every Sign", hasEverySign));
//									textsAndCompletions.add(new Pair<>("Every Stripped Log", hasEveryStrippedLog));
//									textsAndCompletions.add(new Pair<>("Every Stripped Wood", hasEveryStrippedWood));
//									textsAndCompletions.add(new Pair<>("Every Sword", hasEverySword));
//									textsAndCompletions.add(new Pair<>("Every Trapdoor", hasEveryTrapdoor));
//									textsAndCompletions.add(new Pair<>("Every Terracotta", hasEveryUnglazedTerracotta));
//									textsAndCompletions.add(new Pair<>("Every Log", hasEveryUnstrippedLog));
//									textsAndCompletions.add(new Pair<>("Every Wood", hasEveryUnstrippedWood));
//									textsAndCompletions.add(new Pair<>("Every Wall", hasEveryWall));
//									textsAndCompletions.add(new Pair<>("Every Wool", hasEveryWool));
//									sendInlineTextsAndCompletions(player, textsAndCompletions);
									player.sendMessage(ChatColor.GRAY + "Sorry, this command is temporarily out of order due to many changes in 1.19. The achievement still works! if you have any questions about the achievement, ask Martijn.");
								}
								break;
							case ADVENTURING_TIME:
								{
									sendPerLineTextsAndCompletions(player, getTextsAndCompletionsForAdvancement(player, "adventure/adventuring_time"));
								}
								break;
							case A_BALANCED_DIET:
								{
									sendPerLineTextsAndCompletions(player, getTextsAndCompletionsForAdvancement(player, "husbandry/balanced_diet"));
								}
								break;
							case A_COMPLETE_CATALOGUE:
								{
									sendPerLineTextsAndCompletions(player, getTextsAndCompletionsForAdvancement(player, "husbandry/complete_catalogue"));
								}
								break;
							case HOT_TOURIST_DESTINATIONS:
								{
									sendPerLineTextsAndCompletions(player, getTextsAndCompletionsForAdvancement(player, "nether/explore_nether"));
								}
								break;
							case MONSTERS_HUNTED:
								{
									sendPerLineTextsAndCompletions(player, getTextsAndCompletionsForAdvancement(player, "adventure/kill_all_mobs"));
								}
								break;
							case TWO_BY_TWO:
								{
									sendPerLineTextsAndCompletions(player, getTextsAndCompletionsForAdvancement(player, "husbandry/bred_all_animals"));
								}
								break;
							}
						}
					}
					if (sendAllProgressCheckables) {
						player.sendMessage("Unknown achievement or advancement id: " + ChatColor.RED + arguments[0]);
					}
				}
				if (sendAllProgressCheckables) {
					for (ProgressCheckable progressCheckable : ProgressCheckable.values()) {
						player.sendMessage(ChatColor.WHITE + "/" + CommandName.CHECK_PROGRESS.name + " " + progressCheckable.getSubArgument().getName() + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Check your progress for " + progressCheckable.getDisplayName());
					}
				}
			}, (player, command, alias, arguments) -> {
				List<String> completions = new ArrayList<>();
				if (arguments.length == 1) {
					addSubArgumentsToCompletions(completions, ProgressCheckable.subArguments);
				}
				return completions;
			})
			
	};
	
	@Override
	public TypicalCommand[] getCommands() {
		return commands;
	}
	
	public static List<Pair<String, Boolean>> getTextsAndCompletionsForAdvancement(Player player, String advancementKey, Function<String, String> criterionTranslation) {
		Advancement advancement = AdvancementUtils.getByKey(advancementKey);
		AdvancementProgress advancementProgress = player.getAdvancementProgress(advancement);
		List<Pair<String, Boolean>> textsAndCompletions = new ArrayList<>();
		for (String criterion : advancementProgress.getRemainingCriteria()) {
			textsAndCompletions.add(new Pair<>(criterionTranslation.apply(criterion), false));
		}
		for (String criterion : advancementProgress.getAwardedCriteria()) {
			textsAndCompletions.add(new Pair<>(criterionTranslation.apply(criterion), true));
		}
		return textsAndCompletions;
	}
	
	public static List<Pair<String, Boolean>> getTextsAndCompletionsForAdvancement(Player player, String advancementKey) {
		return getTextsAndCompletionsForAdvancement(player, advancementKey, criterion -> {
			String displayCriterion = criterion;
			while (true) {
				int colonIndex = displayCriterion.indexOf(':');
				if (colonIndex != -1) {
					if (colonIndex == displayCriterion.length() - 1) {
						displayCriterion = "";
					} else {
						displayCriterion = displayCriterion.substring(colonIndex + 1);
					}
				} else {
					break;
				}
			}
			while (true) {
				int slashIndex = displayCriterion.indexOf('/');
				if (slashIndex != -1) {
					if (slashIndex == displayCriterion.length() - 1) {
						displayCriterion = "";
					} else {
						displayCriterion = displayCriterion.substring(slashIndex + 1);
					}
				} else {
					break;
				}
			}
			while (true) {
				if (displayCriterion.endsWith(".png")) {
					if (displayCriterion.length() == 4) {
						displayCriterion = "";
					} else {
						displayCriterion = displayCriterion.substring(0, displayCriterion.length() - 4);
					}
				} else {
					break;
				}
			}
			displayCriterion = WordUtils.capitalizeFully(displayCriterion.replace('_', ' '), new char[] {' '});
			return displayCriterion;
		});
	}
	
	public static List<String> getColoredSortedCompletionTexts(List<Pair<String, Boolean>> textsAndCompletions, boolean includeCheckbox) {
		return textsAndCompletions
				.stream()
				.sorted(Pair.comparator(String::compareTo, Boolean::compareTo, true))
				.map(textAndCompletion -> (textAndCompletion.second() ? ChatColor.DARK_GREEN : ChatColor.RED) + (includeCheckbox ? (textAndCompletion.second() ? "\u2611" : "\u2610") : "") + (includeCheckbox ? "" : (textAndCompletion.second() ? ChatColor.STRIKETHROUGH : "")) + textAndCompletion.first())
				.collect(Collectors.toList());
	}
	
	public static void sendInlineTextsAndCompletions(Player player, List<Pair<String, Boolean>> textsAndCompletions) {
		List<String> coloredSortedCompletionTexts = getColoredSortedCompletionTexts(textsAndCompletions, false);
		player.sendMessage(String.join(ChatColor.GRAY + ", ", coloredSortedCompletionTexts));
	}
	
	public static void sendPerLineTextsAndCompletions(Player player, List<Pair<String, Boolean>> textsAndCompletions) {
		List<String> coloredSortedCompletionTexts = getColoredSortedCompletionTexts(textsAndCompletions, true);
		Component message = Component.empty();
		boolean first = true;
		for (String text : coloredSortedCompletionTexts) {
			if (first) {
				first = false;
			} else {
				message = message.append(Component.newline());
			}
			message = message.append(PaperComponents.legacySectionSerializer().deserialize(text));
		}
		player.sendMessage(message);
	}
	
}
