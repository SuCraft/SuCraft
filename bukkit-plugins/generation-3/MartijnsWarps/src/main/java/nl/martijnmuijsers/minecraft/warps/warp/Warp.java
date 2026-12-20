package nl.martijnmuijsers.minecraft.warps.warp;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.json.JSONArray;
import org.json.JSONObject;
import org.sucraft.common.chunk.ChunkCoordinates;

import lombok.Getter;
import lombok.Setter;
import nl.martijnmuijsers.minecraft.warps.player.permission.MartijnsWarpsPermission;
import nl.martijnmuijsers.minecraft.warps.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;
import nl.martijnmuijsers.util.minecraft.world.WorldDoesNotExistException;

public class Warp implements Comparable<Warp> {
	
	static final String idDatabaseKey = "id";
	static final String locationDatabaseKey = "location";
	static final String aliasesDatabaseKey = "aliases";
	static final String overviewVisibilityDatabaseKey = "overview_visibility";
	static final String displayOrderIndexDatabaseKey = "display_order_index";
	static final String displayNameDatabaseKey = "display_name";
	static final String displayItemDescriptionDatabaseKey = "display_item_description";
	static final String displayLoreDatabaseKey = "display_lore";
	static final String keepLoadedDatabaseKey = "keep_loaded";
	static final String keepLoadedRadiusDatabaseKey = "keep_loaded_radius";
	
	static final DecimalFormat loreCoordinatesDecimalFormat = new DecimalFormat("0.00");
	
	public Warp(String id, LocationCoordinates location) {
		this.id = id;
		this.location = location;
	}
	
	@Getter
	private final String id;
	@Getter@Setter
	private LocationCoordinates location;
	@Getter@Setter
	private Optional<List<String>> aliases = Optional.empty();
	@Getter@Setter
	private Optional<OverviewVisibility> overviewVisibility = Optional.empty();
	@Getter@Setter
	private Optional<Long> displayOrderIndex = Optional.empty();
	@Getter@Setter
	private Optional<String> displayName = Optional.empty();
	@Getter@Setter
	private Optional<ItemDescription> displayItemDescription = Optional.empty();
	@Getter@Setter
	private Optional<List<String>> displayLore = Optional.empty();
	@Getter@Setter
	private Optional<KeepLoaded> keepLoaded = Optional.empty();
	@Getter@Setter
	private Optional<Integer> keepLoadedRadius = Optional.empty();
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(idDatabaseKey, id);
		json.put(locationDatabaseKey, location.toJSON());
		if (aliases.isPresent()) {
			JSONArray aliasesJSON = new JSONArray();
			aliases.get().forEach(aliasesJSON::put);
			json.put(aliasesDatabaseKey, aliasesJSON);
		}
		if (overviewVisibility.isPresent()) {
			json.put(overviewVisibilityDatabaseKey, overviewVisibility.get().name());
		}
		if (displayOrderIndex.isPresent()) {
			json.put(displayOrderIndexDatabaseKey, displayOrderIndex.get());
		}
		if (displayName.isPresent()) {
			json.put(displayNameDatabaseKey, displayName.get());
		}
		if (displayItemDescription.isPresent()) {
			json.put(displayItemDescriptionDatabaseKey, displayItemDescription.get().toJSON());
		}
		if (displayLore.isPresent()) {
			JSONArray displayLoreJSON = new JSONArray();
			displayLore.get().forEach(displayLoreJSON::put);
			json.put(displayLoreDatabaseKey, displayLoreJSON);
		}
		if (keepLoaded.isPresent()) {
			json.put(keepLoadedDatabaseKey, keepLoaded.get().name());
		}
		if (keepLoadedRadius.isPresent()) {
			json.put(keepLoadedRadiusDatabaseKey, keepLoadedRadius.get());
		}
		return json;
	}
	
	public static Warp fromJSON(JSONObject json) {
		String id = json.getString(idDatabaseKey);
		LocationCoordinates location = LocationCoordinates.fromJSON(json.getJSONObject(locationDatabaseKey));
		Warp warp = new Warp(id, location);
		if (json.has(aliasesDatabaseKey)) {
			JSONArray aliasesJSON = json.getJSONArray(aliasesDatabaseKey);
			List<String> aliases = new ArrayList<>();
			for (Object aliasObject : aliasesJSON) {
				aliases.add((String) aliasObject);
			}
			warp.aliases = Optional.of(aliases);
		}
		if (json.has(overviewVisibilityDatabaseKey)) {
			warp.overviewVisibility = Optional.of(OverviewVisibility.valueOf(json.getString(overviewVisibilityDatabaseKey)));
		}
		if (json.has(displayOrderIndexDatabaseKey)) {
			warp.displayOrderIndex = Optional.of(json.getLong(displayOrderIndexDatabaseKey));
		}
		if (json.has(displayNameDatabaseKey)) {
			warp.displayName = Optional.of(json.getString(displayNameDatabaseKey));
		}
		if (json.has(displayItemDescriptionDatabaseKey)) {
			warp.displayItemDescription = Optional.of(ItemDescription.fromJSON(json.getJSONObject(displayItemDescriptionDatabaseKey)));
		}
		if (json.has(displayLoreDatabaseKey)) {
			JSONArray displayLoreJSON = json.getJSONArray(displayLoreDatabaseKey);
			List<String> displayLore = new ArrayList<>();
			for (Object displayLoreLineObject : displayLoreJSON) {
				displayLore.add((String) displayLoreLineObject);
			}
			warp.displayLore = Optional.of(displayLore);
		}
		if (json.has(keepLoadedDatabaseKey)) {
			warp.keepLoaded = Optional.of(KeepLoaded.valueOf(json.getString(keepLoadedDatabaseKey)));
		}
		if (json.has(keepLoadedRadiusDatabaseKey)) {
			warp.keepLoadedRadius = Optional.of(json.getInt(keepLoadedRadiusDatabaseKey));
		}
		return warp;
	}
	
	public ItemStack getDisplayItemStack(Player player) {
		ItemStackBuilder builder = ItemStackBuilder.create(displayItemDescription.map(ItemDescription::itemizeUnusable).orElse(new ItemStack(Material.ENDER_PEARL)));
		builder.setDisplayName(displayName.orElse(ChatColor.WHITE + id));
		if (displayLore.isPresent()) {
			builder.addLoreWithPossibleSeparatorLine(displayLore.get());
		}
		if (MartijnsWarpsPermission.EDIT_WARPS.has(player)) {
			builder.addLoreWithPossibleSeparatorLine(ChatColor.GRAY + "Id: " + ChatColor.WHITE + id);
			builder.addLore(ChatColor.GRAY + "Location: " + ChatColor.WHITE + loreCoordinatesDecimalFormat.format(location.x) + ChatColor.GRAY + ", " + ChatColor.WHITE + loreCoordinatesDecimalFormat.format(location.y) + ChatColor.GRAY + ", " + ChatColor.WHITE + loreCoordinatesDecimalFormat.format(location.z) + ChatColor.GRAY + " (" + ChatColor.WHITE + location.worldName + ChatColor.GRAY + ")");
			if (!displayItemDescription.isPresent()) {
				builder.addLore(ChatColor.RED + "MISSING display item");
			}
			if (!displayName.isPresent()) {
				builder.addLore(ChatColor.RED + "MISSING display name");
			}
			if (!displayLore.isPresent()) {
				builder.addLore(ChatColor.RED + "MISSING display lore");
			}
			if (aliases.isPresent()) {
				builder.addLore(ChatColor.GRAY + "Aliases: " + ChatColor.WHITE + aliases.get().size());
				for (String alias : aliases.get()) {
					builder.addLore(ChatColor.GRAY + "* " + ChatColor.WHITE + alias);
				}
			} else {
				builder.addLore(ChatColor.RED + "MISSING aliases");
			}
			builder.addLore(overviewVisibility.isPresent() ? ChatColor.GRAY + "Visibility: " + ChatColor.WHITE + overviewVisibility.get().name() : ChatColor.RED + "MISSING visibility");
			builder.addLore(displayOrderIndex.isPresent() ? ChatColor.GRAY + "Order index: " + ChatColor.WHITE + displayOrderIndex.get() : ChatColor.RED + "MISSING order index");
			builder.addLore(keepLoaded.isPresent() ? ChatColor.GRAY + "Keep loaded: " + ChatColor.WHITE + keepLoaded.get().name() : ChatColor.RED + "MISSING keep loaded");
			if (keepLoadedRadius.isPresent() || (keepLoaded.isPresent() && keepLoaded.get() != KeepLoaded.NEVER)) {
				builder.addLore(keepLoadedRadius.isPresent() ? ChatColor.GRAY + "Keep loaded radius: " + ChatColor.WHITE + keepLoadedRadius.get() : ChatColor.RED + "MISSING keep loaded radius");
			}
		}
		return builder.build();
	}
	
	public boolean isIncomplete() {
		if (!aliases.isPresent()) {
			return true;
		}
		if (!overviewVisibility.isPresent()) {
			return true;
		}
		if (!displayOrderIndex.isPresent()) {
			return true;
		}
		if (!displayName.isPresent()) {
			return true;
		}
		if (!displayItemDescription.isPresent()) {
			return true;
		}
		if (!displayLore.isPresent()) {
			return true;
		}
		if (!keepLoaded.isPresent()) {
			return true;
		}
		if (keepLoaded.get() != KeepLoaded.NEVER) {
			if (!keepLoadedRadius.isPresent()) {
				return true;
			}
		}
		return false;
	}
	
	public boolean isVisibleTo(Player player) {
		if (MartijnsWarpsPermission.EDIT_WARPS.has(player)) {
			return true;
		}
		try {
			location.getLocation();
		} catch (@SuppressWarnings("unused") WorldDoesNotExistException e) {
			return false;
		}
		if (isIncomplete()) {
			return false;
		}
		switch (this.getOverviewVisibility().get()) {
		case ALWAYS:
			return true;
		case IF_USED:
			return hasBeenUsedBy(player);
		case NEVER:
		default:
			return false;
		}
	}
	
	public boolean hasBeenUsedBy(Player player) {
		return PlayerSettingsManager.instance().getPlayerSettings(player).getUsedWarpIds().orElse(Collections.emptyList()).contains(id);
	}
	
	public double getDistance(@SuppressWarnings("hiding") Location location) throws WorldDoesNotExistException {
		return this.location.getLocation().distance(location);
	}
	
	public org.sucraft.common.location.LocationCoordinates getNewLocation() {
		return this.location.getNew();
	}
	
	public ChunkCoordinates getChunk() {
		return getNewLocation().getChunkCoordinates();
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof Warp)) {
			return false;
		}
		return ((Warp) obj).id.equals(id);
	}
	
	@Override
	public int hashCode() {
		return id.hashCode();
	}
	
	@Override
	public String toString() {
		return id;
	}
	
	@Override
	public int compareTo(Warp o) {
		int displayOrderIndexCompare = Long.compare(this.getDisplayOrderIndex().orElse(Long.MAX_VALUE), o.getDisplayOrderIndex().orElse(Long.MAX_VALUE));
		if (displayOrderIndexCompare != 0) {
			return displayOrderIndexCompare;
		}
		int displayNameCompare = this.getDisplayName().orElse("").compareTo(o.getDisplayName().orElse(""));
		if (displayNameCompare != 0) {
			return displayNameCompare;
		}
		return id.compareTo(o.getId());
	}
	
}
