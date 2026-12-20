package nl.martijnmuijsers.minecraft.achievements.main.runnable;

import org.bukkit.DyeColor;

import lombok.experimental.UtilityClass;

@UtilityClass
public class GetDyeColorRGB {
	
	public static void main(String[] args) {
		for (DyeColor dyeColor : DyeColor.values()) {
			System.out.println(dyeColor.name() + " = " + dyeColor.getColor().asRGB());
		}
	}
	
}
