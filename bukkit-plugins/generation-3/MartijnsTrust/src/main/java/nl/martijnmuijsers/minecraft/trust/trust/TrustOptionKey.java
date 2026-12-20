package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import lombok.Getter;
import lombok.Value;
import lombok.experimental.NonFinal;
import net.kyori.adventure.text.format.TextColor;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;

@Value@NonFinal
public abstract class TrustOptionKey<V> implements Comparable<TrustOptionKey<?>> {
	
	private static Map<String, TrustOptionKey<?>> keysByName = new HashMap<>();
	@Getter
	private static List<TrustOptionKey<?>> orderedKeys = new ArrayList<>();
	
	public static @Nullable TrustOptionKey<?> getKeyByName(String name) {
		return keysByName.get(name);
	}
	
	public static void registerKey(TrustOptionKey<?> key) {
		keysByName.put(key.getName(), key);
		orderedKeys.add(key);
		Collections.sort(orderedKeys);
	}
	
	public static final TrustOptionKey<Boolean>
	IGNORE_GRIEF_WARNINGS = new BooleanTrustOptionKey(-100, "ignore_grief_warnings", false, ItemStackBuilder.create(Material.IRON_AXE).build(), "Ignore grief warnings", "Allow %p to break blocks without getting a grief warning"),
	//GIVE_OTHERS_ACCESS = new BooleanTrustOptionKey(800, "give_others_access", false, ItemStackBuilder.create(Material.FEATHER).build(), "Give others access", "Allow %p to do /cmodify on all protections they can also access"),
	//REMOVE_ACCESSIBLE_PROTECTIONS = new BooleanTrustOptionKey(20, "remove_accessible_protections", false, ItemStackBuilder.create(Material.PAPER).build(), "Remove accessible protections", "Allow %p to /cremove and break all protections they can also access"),
	TELEPORT_WITHOUT_CONFIRM = new BooleanTrustOptionKey(100, "teleport_without_confirm", false, ItemStackBuilder.create(Material.ENDER_PEARL).build(), "Always bring", "Always /bring %p when they /call");
	
	public static final TrustOptionKey<CanAccessOrRemoveTrustOptionKeyValue>
	OPEN_DOORS_ETC = new CanAccessOrRemoveTrustOptionKey(0, "open_doors_etc", CanAccessOrRemoveTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.BIRCH_DOOR).build(), "Open doors", "Allow %p to open doors, trapdoors, fence gates, etc."),
	USE_TOOL_BLOCKS = new CanAccessOrRemoveTrustOptionKey(1, "use_tool_blocks", CanAccessOrRemoveTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.ENCHANTING_TABLE).build(), "Use tool blocks", "Allow %p to use enchantment tables, stonecutters, etc."),
	USE_DETERIORATING_TOOL_BLOCKS = new CanAccessOrRemoveTrustOptionKey(2, "use_deteriorating_tool_blocks", CanAccessOrRemoveTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.ANVIL).build(), "Use anvils", "Allow %p to use anvils"),
	USE_INVENTORY_TOOL_BLOCKS = new CanAccessOrRemoveTrustOptionKey(3, "use_inventory_tool_blocks", CanAccessOrRemoveTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.BREWING_STAND).build(), "Use tool blocks with inventory", "Allow %p to use furnaces, brewing stands, etc."),
	OPEN_CONTAINERS = new CanAccessOrRemoveTrustOptionKey(4, "open_containers", CanAccessOrRemoveTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.CHEST).build(), "Share storage", "Allow %p to open chests, shulker boxes, barrels, etc."),
	USE_BUTTONS_ETC = new CanAccessOrRemoveTrustOptionKey(5, "use_buttons_etc", CanAccessOrRemoveTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.LEVER).build(), "Use redstone switches", "Allow %p to click buttons, switch levers, use pressure plates, etc."),
	MODIFY_REDSTONE_COMPONENTS = new CanAccessOrRemoveTrustOptionKey(6, "modify_redstone_components", CanAccessOrRemoveTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.REDSTONE).build(), "Modify redstone circuits"/*'settings' instead of 'circuits'?*/, "Allow %p to modify redstone repeaters, comparators, etc."),
	GROW_PLANTS = new CanAccessOrRemoveTrustOptionKey(7, "grow_plants", CanAccessOrRemoveTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.BONE_MEAL).build(), "Bone meal plants", "Allow %p to use bone meal on plants");
	
	public static final TrustOptionKey<CanRemoveTrustOptionKeyValue>
	REMOVE_INFORMATION_PROTECTIONS = new CanRemoveTrustOptionKey(20, "remove_information_protections", CanRemoveTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.DARK_OAK_SIGN).build(), "Remove blocks with information", "Allow %p to remove signs, banners, player heads, etc."),
	REMOVE_NON_INFORMATION_PROTECTIONS = new CanRemoveTrustOptionKey(21, "remove_non_information_protections", CanRemoveTrustOptionKeyValue.NO, ItemStackBuilder.create(Material./*IRON_BLOCK*/DRAGON_HEAD).build(), "Remove other blocks", "Allow %p to remove all other protected blocks, like observers, dragon heads, iron blocks and more");
	
	public static final TrustOptionKey<ArmorStandInteractionTrustOptionKeyValue>
	INTERACT_WITH_ARMOR_STANDS = new ArmorStandInteractionTrustOptionKey(30, "interact_with_armor_stands", ArmorStandInteractionTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.ARMOR_STAND).build(), "Modify armor stands", "Allow %p to change and break armor stands");
	
	public static final TrustOptionKey<ItemFrameInteractionTrustOptionKeyValue>
	INTERACT_WITH_ITEM_FRAMES = new ItemFrameInteractionTrustOptionKey(31, "interact_with_item_frames", ItemFrameInteractionTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.ITEM_FRAME).build(), "Modify item frames", "Allow %p to change and break item frames");
	
	public static final TrustOptionKey<PaintingInteractionTrustOptionKeyValue>
	INTERACT_WITH_PAINTINGS = new PaintingInteractionTrustOptionKey(32, "interact_with_paintings", PaintingInteractionTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.PAINTING).build(), "Break paintings", "Allow %p to break paintings");
	
	public static final TrustOptionKey<LeashHitchInteractionTrustOptionKeyValue>
	INTERACT_WITH_LEASH_HITCHES = new LeashHitchInteractionTrustOptionKey(33, "interact_with_leash_hitches", LeashHitchInteractionTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.OAK_FENCE).build(), "Untie leash hitches", "Allow %p to take leash hitches from fences");
	
	private static final ItemStack chestHeadItemStack = ItemStackBuilder.create(Material.PLAYER_HEAD).setSkullTextures("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDVjNmRjMmJiZjUxYzM2Y2ZjNzcxNDU4NWE2YTU2ODNlZjJiMTRkNDdkOGZmNzE0NjU0YTg5M2Y1ZGE2MjIifX19"/*, "Chest"*/).build();
	
	public static final TrustOptionKey<AllOrNothingOwnableAnimalTrustOptionKeyValue>
	HANDLE_FARM_ANIMALS = new AllOrNothingOwnableAnimalTrustOptionKey(40, "handle_farm_animals", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.WHEAT).build(), "Handle farm animals", "Allow %p to breed, move and damage farm animals"),
	HANDLE_BEES = new AllOrNothingOwnableAnimalTrustOptionKey(41, "handle_bees", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.BEE_NEST).build(), "Handle bees", "Allow %p to breed, move and damage bees"),
	HANDLE_TURTLES = new AllOrNothingOwnableAnimalTrustOptionKey(42, "handle_turtles", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.TURTLE_EGG).build(), "Handle turtles", "Allow %p to breed, move and damage turtles"),
	HANDLE_VEHICLE_ANIMALS = new AllOrNothingOwnableAnimalTrustOptionKey(43, "handle_vehicle_animals", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.SADDLE).build(), "Handle horses", "Allow %p to breed, move, ride and damage horses and striders"),
	HANDLE_INVENTORY_ANIMALS = new AllOrNothingOwnableAnimalTrustOptionKey(44, "handle_inventory_animals", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, chestHeadItemStack, "Handle carriers", "Allow %p to breed, move, damage and open the chest on donkeys, mules and llamas"),
	HANDLE_INVENTORY_MINECARTS = new AllOrNothingOwnableAnimalTrustOptionKey(45, "handle_inventory_minecarts", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.CHEST_MINECART).build(), "Handle inventory vehicles", "Allow %p to open and break minecarts and boats with a chest, furnace or hopper"),
	HANDLE_ALLAYS = new AllOrNothingOwnableAnimalTrustOptionKey(46, "handle_allays", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.NOTE_BLOCK).build(), "Handle allays", "Allow %p to breed, move and damage allays"),
	HANDLE_TRADERS = new AllOrNothingOwnableAnimalTrustOptionKey(47, "handle_traders", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.EMERALD).build(), "Handle merchants", "Allow %p to breed, move and damage villagers, wandering traders and piglins"),
	HANDLE_SNOW_GOLEMS = new AllOrNothingOwnableAnimalTrustOptionKey(48, "handle_snow_golems", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.SNOWBALL).build(), "Handle snow golems", "Allow %p to move and damage snow golems"),
	HANDLE_PETS = new AllOrNothingOwnableAnimalTrustOptionKey(49, "handle_pets", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.PARROT_SPAWN_EGG).build(), "Handle regular pets", "Allow %p to breed, move and damage dogs, cats and parrots (but only you can make them sit down or stand up)"),
	HANDLE_OTHER_PETS = new AllOrNothingOwnableAnimalTrustOptionKey(50, "handle_other_pets", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.PANDA_SPAWN_EGG).build(), "Handle other pets", "Allow %p to breed, move and damage other animals like foxes, pandas, polar bears, rabbits and more"),
	HANDLE_AXOLOTLS = new AllOrNothingOwnableAnimalTrustOptionKey(51, "handle_axolotls", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.AXOLOTL_BUCKET).build(), "Handle axolotls", "Allow %p to breed, move and damage axolotls"),
	HANDLE_FROGS = new AllOrNothingOwnableAnimalTrustOptionKey(52, "handle_frogs", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.TADPOLE_BUCKET).build(), "Handle frogs", "Allow %p to breed, move and damage frogs and tadpoles"),
	HANDLE_FISH = new AllOrNothingOwnableAnimalTrustOptionKey(53, "handle_fish", AllOrNothingOwnableAnimalTrustOptionKeyValue.NO, ItemStackBuilder.create(Material.TROPICAL_FISH_BUCKET).build(), "Handle fish", "Allow %p to move and damage fish");
	
	static {
		registerKey(IGNORE_GRIEF_WARNINGS);
		registerKey(OPEN_DOORS_ETC);
		registerKey(USE_TOOL_BLOCKS);
		registerKey(USE_DETERIORATING_TOOL_BLOCKS);
		registerKey(USE_INVENTORY_TOOL_BLOCKS);
		registerKey(OPEN_CONTAINERS);
		registerKey(USE_BUTTONS_ETC);
		registerKey(MODIFY_REDSTONE_COMPONENTS);
		registerKey(GROW_PLANTS);
		registerKey(REMOVE_INFORMATION_PROTECTIONS);
		registerKey(REMOVE_NON_INFORMATION_PROTECTIONS);
		registerKey(INTERACT_WITH_ARMOR_STANDS);
		registerKey(INTERACT_WITH_ITEM_FRAMES);
		registerKey(INTERACT_WITH_PAINTINGS);
		registerKey(INTERACT_WITH_LEASH_HITCHES);
		registerKey(HANDLE_FARM_ANIMALS);
		registerKey(HANDLE_BEES);
		registerKey(HANDLE_TURTLES);
		registerKey(HANDLE_VEHICLE_ANIMALS);
		registerKey(HANDLE_INVENTORY_ANIMALS);
		registerKey(HANDLE_INVENTORY_MINECARTS);
		registerKey(HANDLE_ALLAYS);
		registerKey(HANDLE_TRADERS);
		registerKey(HANDLE_SNOW_GOLEMS);
		registerKey(HANDLE_PETS);
		registerKey(HANDLE_OTHER_PETS);
		registerKey(HANDLE_AXOLOTLS);
		registerKey(HANDLE_FROGS);
		registerKey(HANDLE_FISH);
		registerKey(TELEPORT_WITHOUT_CONFIRM);
	}
	
	final long orderIndex;
	final String name;
	final V defaultValue;
	final ItemStack baseItemStack;
	final String itemStackDisplayName;
	final String itemStackDescriptionLore;
	
	public abstract String serializeValue(V value);
	
	@SuppressWarnings("unchecked")
	public String serializeValueUnchecked(Object value) {
		return serializeValue((V) value);
	}
	
	public abstract V deserializeValue(String serial);
	
	@Override
	public int compareTo(TrustOptionKey<?> o) {
		return Long.compare(orderIndex, o.orderIndex);
	}
	
	public abstract List<V> getPossibleValues();
	
	public V getNextValue(V value) {
		List<V> possibleValues = getPossibleValues();
		for (int i = 0; i < possibleValues.size(); i++) {
			if (possibleValues.get(i).equals(value)) {
				i++;
				if (i == possibleValues.size()) {
					i = 0;
				}
				return possibleValues.get(i);
			}
		}
		throw new IllegalArgumentException("Tried to get next value for a value that is not in the possible values");
	}
	
	public abstract String getValueDisplayString(V value);
	
	@SuppressWarnings("unchecked")
	public String getValueDisplayStringUnchecked(Object value) {
		return getValueDisplayString((V) value);
	}
	
	public abstract @Nullable TextColor getValueDisplayTextColor(V value);
	
	@SuppressWarnings("unchecked")
	public TextColor getValueDisplayTextColorUnchecked(Object value) {
		return getValueDisplayTextColor((V) value);
	}
	
	@Deprecated
	public abstract @Nullable ChatColor getValueDisplayChatColor(V value);
	
	@SuppressWarnings("unchecked")
	@Deprecated
	public ChatColor getValueDisplayChatColorUnchecked(Object value) {
		return getValueDisplayChatColor((V) value);
	}
	
}
