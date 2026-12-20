package nl.martijnmuijsers.minecraft.achievements.main.runnable;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.imageio.ImageIO;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.common.io.Files;

import lombok.experimental.UtilityClass;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementDifficulty;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementManager;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.io.FileUtils;
import nl.martijnmuijsers.util.io.yaml.YAMLList;
import nl.martijnmuijsers.util.io.yaml.YAMLMap;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.io.yaml.YAMLParser;
import nl.martijnmuijsers.util.io.yaml.YAMLValue;
import nl.martijnmuijsers.util.minecraft.player.resource_pack.ResourcePackUtils;

/**
 * This class is outdated, it still works to create a resource pack locally but it should no longer be used in the running of the plugin itself because the server is no longer run locally on laptop
 * ResourcePackInformation is a static container of the information of the resource pack, determined using this class at the time of writing, that is to be used by the rest of the plugin until a more dynamic better solution is made
 */
@UtilityClass
public class RunnableMainCreateResourcePackImages {
	
	public class VisualType {
		
		VisualType(String lowerCaseName, Material baseMaterial, AchievementDifficulty difficulty) {
			this.lowerCaseName = lowerCaseName;
			this.baseMaterial = baseMaterial;
			this.difficulty = difficulty;
		}
		
		VisualType(AchievementDifficulty difficulty) {
			this(difficulty.name().toLowerCase(), difficulty.getBaseMaterial(), difficulty);
		}
		
		public final @NotNull String lowerCaseName;
		public final @NotNull Material baseMaterial;
		public final @Nullable AchievementDifficulty difficulty;
		
		public String getBackgroundPath() {
			return backgroundsFolderPath+"/"+lowerCaseName+".png";
		}
		
	}
	
	public final VisualType INCOMPLETE = new VisualType("incomplete", Material.GRAY_DYE, null);
	public final Map<AchievementDifficulty, VisualType> visualTypesByDifficulty = new HashMap<>();
	public final VisualType[] visualTypes;
	static {
		visualTypes = new VisualType[AchievementDifficulty.values().length + 1];
		for (AchievementDifficulty difficulty : AchievementDifficulty.values()) {
			visualTypes[difficulty.ordinal()] = new VisualType(difficulty);
			visualTypesByDifficulty.put(difficulty, visualTypes[difficulty.ordinal()]);
		}
		visualTypes[AchievementDifficulty.values().length] = INCOMPLETE;
	}
	
	public final int difficultyButtonCustomModelData = 999;
	
	private final int customModelDataRangeStart = 1000;
	
	/*private final int customModelDataRangeStart = 1000, customModelDataRangeSize = 300000;
	
	public int getCustomModelDataForDescriptor(String descriptor) {
		int data = descriptor.hashCode();
		data %= customModelDataRangeSize;
		if (data < 0) {
			data += customModelDataRangeSize;
		}
		data += customModelDataRangeStart;
		return data;
	}
	
	public int getCustomModelDataForFilename(String filename) {
		int lastDotIndex = filename.lastIndexOf('.');
		return getCustomModelDataForDescriptor(filename.substring(0, lastDotIndex));
	}*/
	
	Map<String, Integer> customModelDataPerDescriptor = null;
	
	@Nullable
	public Integer getCustomModelDataForDescriptor(String descriptor) {
		try {
			collectOriginalTextures();
		} catch (ZipException e) {
			e.printStackTrace();
		}
		return customModelDataPerDescriptor.get(descriptor);
	}
	
	@Nullable
	private Integer getCustomModelDataForFile(File file) {
		return getCustomModelDataForDescriptor(getDescriptorForFile(file));
	}
	
	@Nullable
	private String getDescriptorForFile(File file) {
		if (!file.getName().matches("[a-z0-9\\_]+\\.png")) {
			return null;
		}
		String descriptor = file.getName().substring(0, file.getName().length()-4);
		File folder = file;
		while (true) {
			folder = folder.getParentFile();
			if (folder.equals(originalTexturesFolder)) {
				break;
			}
			descriptor = folder.getName()+"__"+descriptor;
		}
		return descriptor;
	}
	
	private List<File> getOriginalTextureFiles() {
		List<File> originalTextureFiles = new ArrayList<>();
		LinkedList<File> foldersToExplore = new LinkedList<>();
		foldersToExplore.add(originalTexturesFolder);
		while (!foldersToExplore.isEmpty()) {
			File folder = foldersToExplore.pollFirst();
			for (File file : folder.listFiles()) {
				if (file.isDirectory()) {
					foldersToExplore.add(file);
				} else if (isValidTextureFilename(file.getName())) {
					originalTextureFiles.add(file);
				}
			}
		}
		return originalTextureFiles;
	}
	
	private boolean isValidOriginalImage(BufferedImage originalImage) {
		return originalImage.getWidth() == originalImage.getHeight();
	}
	
	private final boolean
	
	// SETTING - Whether to build the resource pack, or whether to skip it, just computing the hash
	onlyComputeHash = false,
	// SETTING - Whether to collect all the original textures from scratch (if false, we assume the contents of the original textures folder is already correct)
	forceCollectOriginalTextures = false,
	// SETTING - Whether to actually build the archive file
	createArchive = true;
	
	private final String
	
	// SETTING - Base folder
	baseFolderPath = "C:/Users/Martijn/Desktop/Martijn/Minecraft/resource_pack",
	
	// SETTING - Vanilla resource pack
	vanillaResourcePackArchivePath = baseFolderPath+"/resource+pack+template+1.16.4+V1.0.zip",
	
	// SETTING - Original textures folder and subfolders
	originalTexturesFolderPath = baseFolderPath+"/originals",
	originalTexturesVanillaItemFolderPath = originalTexturesFolderPath+"/vanilla_texture_item",
	originalTexturesVanillaBlockFolderPath = originalTexturesFolderPath+"/vanilla_texture_block",
	
	// SETTING - Backgrounds folder
	backgroundsFolderPath = baseFolderPath+"/backgrounds",
	
	// SETTING - Difficulty buttons source folder
	difficultyButtonsSourceFolderPath = baseFolderPath+"/difficulty_buttons",
	
	// SETTING (but must be valid) - Namespaced key for complete base item
	//completeItemName = completeBaseMaterial.name().toLowerCase(),
	// SETTING (but must be valid) - Namespaced key for incomplete base item
	//incompleteItemName = incompleteBaseMaterial.name().toLowerCase(),
	
	// SETTING - Parent folder for resource pack folder
	resourcePackPlacementFolderPath = baseFolderPath,
	// DEDUCED - Resource pack folder
	resourcePackFolderPath = resourcePackPlacementFolderPath+"/"+ResourcePackUtils.resourcePackName,
	
	// DEFINED - Resource pack meta filename
	resourcePackMetaFilename = "pack.mcmeta",
	// SETTING - Resource pack meta file parent folder
	resourcePackMetaParentFolderPath = baseFolderPath,
	
	// DEFINED - Resource pack icon filename
	resourcePackIconFilename = "pack.png",
	// SETTING - Resource pack icon file parent folder
	resourcePackIconParentFolderPath = baseFolderPath,
	
	// DEFINED - Resource pack internal folders
	resourcePackInternalMinecraftFolderPath = "assets/minecraft",
	resourcePackInternalTexturesFolderPath = resourcePackInternalMinecraftFolderPath+"/textures",
	resourcePackInternalTexturesItemFolderPath = resourcePackInternalTexturesFolderPath+"/item",
	resourcePackInternalTexturesBlockFolderPath = resourcePackInternalTexturesFolderPath+"/block",
	resourcePackInternalTexturesCustomFolderPath = resourcePackInternalTexturesFolderPath+"/custom",
	resourcePackInternalModelsFolderPath = resourcePackInternalMinecraftFolderPath+"/models",
	resourcePackInternalModelsItemFolderPath = resourcePackInternalModelsFolderPath+"/item",
	resourcePackInternalModelsCustomFolderPath = resourcePackInternalModelsFolderPath+"/custom";
	
	private final int
	
	modifiedImageSize = 48,
	backgroundInModifiedSize = 48,
	originalInModifiedSize = 32,
	
	backgroundInModifiedMargin = (modifiedImageSize-backgroundInModifiedSize)/2,
	originalInModifiedMargin = (modifiedImageSize-originalInModifiedSize)/2;
	
	private final Set<String> ignoredFiles = Set.of(new String[] {"water_overlay.png"});
	
	private boolean isValidTextureFilename(String filename) {
		return filename.endsWith(".png") && !ignoredFiles.contains(filename);
	}
	
	private final File
	
	//baseFolder = new File(baseFolderPath),
	
	vanillaResourcePackArchive = new File(vanillaResourcePackArchivePath),
	
	originalTexturesFolder = new File(originalTexturesFolderPath),
	originalTexturesVanillaItemFolder = new File(originalTexturesVanillaItemFolderPath),
	originalTexturesVanillaBlockFolder = new File(originalTexturesVanillaBlockFolderPath),
	
	backgroundsFolder = new File(backgroundsFolderPath),
	
	difficultyButtonsSourceFolder = new File(difficultyButtonsSourceFolderPath),
	
	//completeBackground = new File(completeBackgroundPath),
	//incompleteBackground = new File(incompleteBackgroundPath),
	
	//resourcePackPlacementFolder = new File(resourcePackPlacementFolderPath),
	resourcePackFolder = new File(resourcePackFolderPath),
	resourcePackArchive = new File(ResourcePackUtils.getDefaultResourcePackPathToLocalApacheInstance()),
	
	resourcePackMetaFileSource = new File(resourcePackMetaParentFolderPath+"/"+resourcePackMetaFilename),
	resourcePackMetaFileDestination = new File(resourcePackFolderPath+"/"+resourcePackMetaFilename),
	
	resourcePackIconFileSource = new File(resourcePackIconParentFolderPath+"/"+resourcePackIconFilename),
	resourcePackIconFileDestination = new File(resourcePackFolderPath+"/"+resourcePackIconFilename),
	
	resourcePackTexturesCustomFolder = new File(resourcePackFolder+"/"+resourcePackInternalTexturesCustomFolderPath),
	resourcePackModelsItemFolder = new File(resourcePackFolder+"/"+resourcePackInternalModelsItemFolderPath),
	resourcePackModelsCustomFolder = new File(resourcePackFolder+"/"+resourcePackInternalModelsCustomFolderPath);
	
	private Set<String> inUseDescriptors = null;
	private Set<Pair<String, VisualType>> inUseDescriptorsWithVisualType = null;
	
	public void determineDescriptorsInUse() {
		
		// Check if we have already done this, if so: return
		if (inUseDescriptors != null) {
			return;
		}
		
		inUseDescriptors = new HashSet<>();
		inUseDescriptorsWithVisualType = new HashSet<>();
		
		YAMLNode configurationYAMLNode = YAMLParser.parse(AchievementManager.getAchievementsConfigurationInputStream("C:\\Users\\Martijn\\Desktop\\Martijn\\Minecraft\\testachs\\plugins\\MartijnsAchievements"));
		YAMLMap configurationYAMLMap = (YAMLMap) configurationYAMLNode;
		YAMLList achievementsYAMLList = configurationYAMLMap.get("achievements", YAMLList.class);
		for (YAMLNode achievementYAMLNode : achievementsYAMLList) {
			YAMLMap achievementYAMLMap = (YAMLMap) achievementYAMLNode;
			boolean disabled = achievementYAMLMap.getOptional("disabled", YAMLValue.class).flatMap(disabledYAMLValue -> disabledYAMLValue.getOptional(Boolean.class)).orElse(false);
			if (disabled) {
				continue;
			}
			AchievementDifficulty difficulty = AchievementDifficulty.valueOf(
					achievementYAMLMap.get("difficulty", YAMLValue.class)
					.get(String.class)
					.toUpperCase());
			String guiInventoryItemDescriptor = achievementYAMLMap.get("gui_inventory_item_descriptor", YAMLValue.class).get(String.class);
			inUseDescriptors.add(guiInventoryItemDescriptor);
			inUseDescriptorsWithVisualType.add(new Pair<>(guiInventoryItemDescriptor, INCOMPLETE));
			inUseDescriptorsWithVisualType.add(new Pair<>(guiInventoryItemDescriptor, visualTypesByDifficulty.get(difficulty)));
		}
		
	}
	
	// Collect all the original textures for the images
	private void collectOriginalTextures() throws ZipException {
		
		// Check if we have already done this, if so: return
		if (customModelDataPerDescriptor != null) {
			return;
		}
		
		// Determine the descriptors in use
		determineDescriptorsInUse();
		
		// Create the folder
		originalTexturesFolder.mkdirs();
		
		// Only if we must update the contents of the folder
		if (forceCollectOriginalTextures) {
			
			// Add the vanilla textures
			if (vanillaResourcePackArchive.exists()) {
				ZipFile vanillaResourcePackArchiveZip = new ZipFile(vanillaResourcePackArchive);
				// Create the folders
				originalTexturesVanillaItemFolder.mkdirs();
				originalTexturesVanillaBlockFolder.mkdirs();
				vanillaResourcePackArchiveZip.extractFile(resourcePackInternalTexturesItemFolderPath+"/", originalTexturesVanillaItemFolder.getParent(), originalTexturesVanillaItemFolder.getName());
				vanillaResourcePackArchiveZip.extractFile(resourcePackInternalTexturesBlockFolderPath+"/", originalTexturesVanillaBlockFolder.getParent(), originalTexturesVanillaBlockFolder.getName());
			} else {
				new IllegalStateException("Vanilla resource pack archive does not exist").printStackTrace();
			}
		
		}
		
		// Update the custom model data numbers for all original textures
		customModelDataPerDescriptor = new HashMap<>();
		int customModelData = customModelDataRangeStart;
		for (File file : getOriginalTextureFiles()) {
			String descriptor = getDescriptorForFile(file);
			if (inUseDescriptors.contains(descriptor)) {
				customModelDataPerDescriptor.put(descriptor, customModelData);
				customModelData++;
			}
		}
		
		// Check for potential custom model data collisions
		Set<Integer> uniqueCustomModelData = new HashSet<>();
		for (Entry<String, Integer> entry : customModelDataPerDescriptor.entrySet()) {
			if (!uniqueCustomModelData.add(entry.getValue())) {
				throw new IllegalStateException("Custom model data collision: " + entry.getValue() + " (second time was acquired from " + entry.getKey() + ")");
			}
		}
		
	}
	
	private static void writeModelsCustomJSON(String name) throws IOException {
		JSONObject modelsCustomJSON = new JSONObject();
		modelsCustomJSON.put("parent", "item/generated");
		JSONObject modelsCustomTexturesJSON = new JSONObject();
		modelsCustomTexturesJSON.put("layer0", "custom/"+name);
		modelsCustomJSON.put("textures", modelsCustomTexturesJSON);
		try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(resourcePackModelsCustomFolder.getPath()+"/"+name+".json")))) {
			writer.write(modelsCustomJSON.toString());
		}
	}
	
	private static JSONObject createModelsOverrideJSON(int customModelData, String name) {
		JSONObject modelsItemOverrideJSON = new JSONObject();
		JSONObject modelsItemOverridePredicateJSON = new JSONObject();
		modelsItemOverridePredicateJSON.put("custom_model_data", customModelData);
		modelsItemOverrideJSON.put("predicate", modelsItemOverridePredicateJSON);
		modelsItemOverrideJSON.put("model", "custom/"+name);
		return modelsItemOverrideJSON;
	}
	
	public static void main(String[] args) throws IOException {
		
		if (!onlyComputeHash) {
			
			// Copy all needed textures to the originals folder
			collectOriginalTextures();
			
			// Create backgrounds folder
			backgroundsFolder.mkdirs();
			
			// Check if backgrounds exist
			File[] backgroundFiles = new File[visualTypes.length];
			for (int visualTypeI = 0; visualTypeI < visualTypes.length; visualTypeI++) {
				backgroundFiles[visualTypeI] = new File(visualTypes[visualTypeI].getBackgroundPath());
				if (!backgroundFiles[visualTypeI].exists()) {
					throw new IllegalStateException("Background file '" + visualTypes[visualTypeI].getBackgroundPath() + " does not exist");
				}
			}
			
			// Delete existing resource pack folder
			while (resourcePackFolder.exists()) {
				FileUtils.deleteDirectoryAndContents(resourcePackFolder);
				try {
					Thread.sleep(100);
				} catch (@SuppressWarnings("unused") InterruptedException e) {}
			}
			// Create resource pack folders
			resourcePackFolder.mkdirs();
			resourcePackTexturesCustomFolder.mkdirs();
			resourcePackModelsItemFolder.mkdirs();
			resourcePackModelsCustomFolder.mkdirs();
			
			// Initialize the models/item JSON
			JSONObject[] modelsItemJSON = new JSONObject[visualTypes.length];
			JSONArray[] modelsItemOverridesJSON = new JSONArray[visualTypes.length];
			for (int visualTypeI = 0; visualTypeI < visualTypes.length; visualTypeI++) {
				modelsItemJSON[visualTypeI] = new JSONObject();
				modelsItemOverridesJSON[visualTypeI] = new JSONArray();
				modelsItemJSON[visualTypeI].put("parent", "item/generated");
				JSONObject modelsItemTexturesJSON = new JSONObject();
				modelsItemTexturesJSON.put("layer0", "item/" + visualTypes[visualTypeI].baseMaterial.name().toLowerCase());
				modelsItemJSON[visualTypeI].put("textures", modelsItemTexturesJSON);
			}
			
			// Load the background images
			BufferedImage[] backgroundImage = new BufferedImage[visualTypes.length];
			for (int visualTypeI = 0; visualTypeI < visualTypes.length; visualTypeI++) {
				backgroundImage[visualTypeI] = ImageIO.read(backgroundFiles[visualTypeI]);
			}
			
			// Copy the difficulty button images (and save them and their models/custom JSON, and add them to the models/item JSON)
			for (int visualTypeI = 0; visualTypeI < visualTypes.length; visualTypeI++) {
				VisualType visualType = visualTypes[visualTypeI];
				AchievementDifficulty difficulty = visualType.difficulty;
				if (difficulty != null) {
					
					String difficultyButtonDescriptor = visualType.lowerCaseName+"_difficulty_button";
					String difficultyButtonFilename = difficultyButtonDescriptor+".png";
					File difficultyButtonFileSource = new File(difficultyButtonsSourceFolder, difficultyButtonFilename);
					Files.copy(difficultyButtonFileSource, new File(resourcePackTexturesCustomFolder, difficultyButtonFilename));
					
					modelsItemOverridesJSON[visualTypeI].put(createModelsOverrideJSON(difficultyButtonCustomModelData, difficultyButtonDescriptor));
					
					// Write the models/custom JSON
					writeModelsCustomJSON(difficultyButtonDescriptor);
					
				}
			}
			
			// Create the new textures (and save them and their models/custom JSON, and add them to the models/item JSON)
			for (File originalFile : getOriginalTextureFiles()) {
				String descriptor = getDescriptorForFile(originalFile);
				if (!inUseDescriptors.contains(descriptor)) {
					continue;
				}
				System.out.println("Processing original texture file '" + descriptor + "'...");
				BufferedImage originalImage = ImageIO.read(originalFile);
				if (isValidOriginalImage(originalImage)) {
					for (int visualTypeI = 0; visualTypeI < visualTypes.length; visualTypeI++) {
						
						if (!inUseDescriptorsWithVisualType.contains(new Pair<>(descriptor, visualTypes[visualTypeI]))) {
							continue;
						}
						
						String descriptorWithVisualType = descriptor+"__"+visualTypes[visualTypeI].lowerCaseName;
						// Determine the modified image filename
						String modifiedImageFilename = descriptorWithVisualType+".png";
						
						// Create the modified image
						BufferedImage modifiedImage = new BufferedImage(modifiedImageSize, modifiedImageSize, BufferedImage.TYPE_INT_ARGB);
						Graphics modifiedImageGraphics = modifiedImage.getGraphics();
						// Draw the background
						modifiedImageGraphics.drawImage(backgroundImage[visualTypeI], backgroundInModifiedMargin, backgroundInModifiedMargin, backgroundInModifiedSize, backgroundInModifiedSize, null);
						// Determine the version of the original to draw
						Image originalImageVersionToDraw;
						if (visualTypes[visualTypeI] == INCOMPLETE) {
							ColorSpace cs = ColorSpace.getInstance(ColorSpace.CS_GRAY);  
							ColorConvertOp op = new ColorConvertOp(cs, null);
							originalImageVersionToDraw = op.filter(originalImage, null);
						} else {
							originalImageVersionToDraw = originalImage;
						}
						// Draw the original
						modifiedImageGraphics.drawImage(originalImageVersionToDraw, originalInModifiedMargin, originalInModifiedMargin, originalInModifiedSize, originalInModifiedSize, null);
						// Finalize and store the modified image
						modifiedImageGraphics.dispose();
						ImageIO.write(modifiedImage, "PNG", new File(resourcePackTexturesCustomFolder, modifiedImageFilename));
						
						modelsItemOverridesJSON[visualTypeI].put(createModelsOverrideJSON(getCustomModelDataForDescriptor(descriptor), descriptorWithVisualType));
						
						// Write the models/custom JSON
						writeModelsCustomJSON(descriptorWithVisualType);
						
					}
				}
			}
			
			// Write the models/item JSON
			for (int visualTypeI = 0; visualTypeI < visualTypes.length; visualTypeI++) {
				modelsItemJSON[visualTypeI].put("overrides", modelsItemOverridesJSON[visualTypeI]);
				try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(resourcePackModelsItemFolder.getPath()+"/"+visualTypes[visualTypeI].baseMaterial.name().toLowerCase()+".json")))) {
					writer.write(modelsItemJSON[visualTypeI].toString());
				}
			}
			
			// Copy the meta file
			Files.copy(resourcePackMetaFileSource, resourcePackMetaFileDestination);
			// Copy the icon file
			Files.copy(resourcePackIconFileSource, resourcePackIconFileDestination);
			
			// Create the resource pack archive
			if (createArchive) {
				resourcePackArchive.delete();
				ZipFile resourcePackArchiveZip = new ZipFile(resourcePackArchive);
				for (File file : resourcePackFolder.listFiles()) {
					if (file.isDirectory()) {
						resourcePackArchiveZip.addFolder(file);
					} else {
						resourcePackArchiveZip.addFile(file);
					}
				}
			}
			
		}
		
		// Print the resource pack archive hash
		if (createArchive) {
			byte[] archiveHash = FileUtils.getSHA1Hash(new File(ResourcePackUtils.getDefaultResourcePackPathToLocalApacheInstance()));//ResourcePackUtils.getDefaultResourcePackHash(false);
			System.out.println("Resource pack archive hash: " + FileUtils.getSHA1HashChecksum(archiveHash));
		}
		
	}
	
}
