package me.muizers.DonatorManagement;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.ChatColor;

public enum DonatorType {

	NONE(0x0),
	STONE(0x1),
	IRON(0x2),
	GOLD(0x3),
	DIAMOND(0x4);

	private final byte data;
	private final static Map<Byte, DonatorType> BY_DATA = new HashMap<>();

	private DonatorType(final int data) {
		this.data = (byte) data;
	}

	byte getData() {
		return data;
	}

	static {
		for (DonatorType type : values()) {
			BY_DATA.put(type.data, type);
		}
	}

	@Override
	public String toString() {
		switch (this) {
		default: case NONE: return "not a Donator";
		case STONE: return "Stone Donator";
		case IRON: return "Iron Donator";
		case GOLD: return "Gold Donator";
		case DIAMOND: return "Diamond Donator";
		}
	}

	public String toStringColor() {
		switch (this) {
		default: case NONE: return ChatColor.WHITE + "not a Donator";
		case STONE: return ChatColor.DARK_GRAY + "Stone Donator";
		case IRON: return ChatColor.GRAY + "Iron Donator";
		case GOLD: return ChatColor.YELLOW + "Gold Donator";
		case DIAMOND: return ChatColor.AQUA + "Diamond Donator";
		}
	}

	public String toStringColorPlural() {
		switch (this) {
		default: case NONE: return ChatColor.WHITE + "non-Donators";
		case STONE: return ChatColor.DARK_GRAY + "Stone Donators";
		case IRON: return ChatColor.GRAY + "Iron Donators";
		case GOLD: return ChatColor.YELLOW + "Gold Donators";
		case DIAMOND: return ChatColor.AQUA + "Diamond Donators";
		}
	}

}
