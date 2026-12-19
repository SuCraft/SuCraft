package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;

@Getter
public class StaticButton extends Button {
	
	private final int index;
	
	public StaticButton(ItemStack itemStack, int index) {
		super(itemStack);
		this.index = index;
	}
	
	public StaticButton(ItemStack itemStack, Component displayName, int index) {
		super(itemStack, displayName);
		this.index = index;
	}
	
	/*public StaticButton(Material type, byte data, String displayName, int index) {
		super(type, data, displayName);
		this.index = index;
	}*/
	
	public StaticButton(Material type, Component displayName, int index) {
		super(type, displayName);
		this.index = index;
	}
	
}
