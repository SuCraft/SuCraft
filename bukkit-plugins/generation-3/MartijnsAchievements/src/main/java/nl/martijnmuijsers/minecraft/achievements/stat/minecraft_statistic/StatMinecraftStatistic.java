package nl.martijnmuijsers.minecraft.achievements.stat.minecraft_statistic;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.Getter;
import lombok.Value;
import nl.martijnmuijsers.util.math.LongOrDouble;
import nl.martijnmuijsers.util.minecraft.item.MaterialFromOldNewEnumValueStrings;

@Value
public class StatMinecraftStatistic {
	
	@Getter(onMethod=@__({@NotNull}))
	String type;
	
	@Getter(onMethod=@__({@Nullable}))
	String name;
	
	@NotNull
	public LongOrDouble getValue(Player player) {
		if (type.equals("custom")) {
			try {
				return new LongOrDouble(player.getStatistic(Statistic.valueOf(name)));
			} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
			return LongOrDouble.ZERO;
		}
		try {
			Statistic statistic = Statistic.valueOf(type);
			switch (statistic.getType()) {
			case BLOCK: case ITEM:
				return new LongOrDouble(player.getStatistic(statistic, MaterialFromOldNewEnumValueStrings.getMaterialByOldOrNewEnumValueString(name)));
			case ENTITY:
				return new LongOrDouble(player.getStatistic(statistic, EntityType.valueOf(name)));
			case UNTYPED:
				return LongOrDouble.ZERO;
			}
			return LongOrDouble.ZERO;
		} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
		return LongOrDouble.ZERO;
	}
	
	@Nullable
	public Object getSubtype() {
		if (type.equals("custom")) {
			return name;
		}
		try {
			Statistic statistic = Statistic.valueOf(type);
			switch (statistic.getType()) {
			case BLOCK: 
				try {
					Material material = MaterialFromOldNewEnumValueStrings.getMaterialByOldOrNewEnumValueString(name);
					if (material.isBlock()) {
						return material;
					}
				} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
				return null;
			case ENTITY:
				try {
					return EntityType.valueOf(name);
				} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
				return null;
			case ITEM:
				try {
					Material material = MaterialFromOldNewEnumValueStrings.getMaterialByOldOrNewEnumValueString(name);
					if (material.isItem()) {
						return material;
					}
				} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
				return null;
			case UNTYPED:
				break;
			}
		} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
		return null;
	}
	
	public static boolean isValidType(String type) {
		if (type.equals("custom")) {
			return true;
		}
		try {
			Statistic statistic = Statistic.valueOf(type);
			return statistic.getType() != Statistic.Type.UNTYPED;
		} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
		return false;
	}
	
	public static boolean isValidName(String type, String name) {
		if (!isValidType(type)) {
			return false;
		}
		if (type.equals("custom")) {
			try {
				Statistic statistic = Statistic.valueOf(name);
				return statistic.getType() == Statistic.Type.UNTYPED;
			} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
			return false;
		}
		try {
			Statistic statistic = Statistic.valueOf(type);
			switch (statistic.getType()) {
			case BLOCK: 
				try {
					Material material = MaterialFromOldNewEnumValueStrings.getMaterialByOldOrNewEnumValueString(name);
					return material.isBlock();
				} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
				return false;
			case ENTITY:
				try {
					EntityType.valueOf(name);
					return true;
				} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
				return false;
			case ITEM:
				try {
					Material material = MaterialFromOldNewEnumValueStrings.getMaterialByOldOrNewEnumValueString(name);
					return material.isItem();
				} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
				return false;
			case UNTYPED:
				break;
			}
		} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
		return false;
	}
	
	public static List<String> getNamesForType(String type) {
		if (!isValidType(type)) {
			throw new IllegalArgumentException("Cannot go over all names for invalid type '" + type + "'");
		}
		if (type.equals("custom")) {
			throw new IllegalArgumentException("Cannot go over all names for statistic type 'custom'");
		}
		try {
			Statistic statistic = Statistic.valueOf(type);
			if (statistic.getType() != Statistic.Type.UNTYPED) {
				switch (statistic.getType()) {
				case BLOCK:
					return Arrays.stream(Material.values()).filter(Material::isBlock).map(Material::name).collect(Collectors.toList());
				case ENTITY:
					return Arrays.stream(EntityType.values()).map(EntityType::name).collect(Collectors.toList());
				case ITEM:
					return Arrays.stream(Material.values()).filter(Material::isItem).map(Material::name).collect(Collectors.toList());
				case UNTYPED:
					break;
				}
			}
		} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
		throw new IllegalArgumentException("Failed to get all names for type '" + type + "': perhaps this plugin is outdated and does not know this type yet");
	}
	
}
