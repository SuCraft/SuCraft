package nl.martijnmuijsers.util.minecraft.item;

import org.bukkit.Material;

import lombok.experimental.UtilityClass;

@UtilityClass
public class MaterialFromOldNewEnumValueStrings {
	
	public Material getMaterialByOldOrNewEnumValueString(String string) {
		switch (string) {
		case "GRASS_PATH":
			return Material.DIRT_PATH;
		}
		return Material.valueOf(string);
	}
	
}
