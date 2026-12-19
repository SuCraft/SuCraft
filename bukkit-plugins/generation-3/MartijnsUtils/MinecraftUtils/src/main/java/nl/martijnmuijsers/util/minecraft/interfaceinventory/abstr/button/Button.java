package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.item.Itemizeable;

@RequiredArgsConstructor
@Getter
public class Button implements Itemizeable {
	
	private final ItemStack itemStack;
	
	public Button(ItemStack itemStack, Component displayName) {
		this(ItemStackBuilder.createTypicalForInterfaceInventory(itemStack).setDisplayNameComponent(displayName).build());
	}
	
	/*public Button(Material type, int durability, String displayName) {
		this(ItemStackBuilder.createUnusable(type, 1, durability).setDisplayName(displayName).build());
	}*/
	
	public Button(Material type, Component displayName) {
		this(ItemStackBuilder.createUnusable(type).setDisplayNameComponent(displayName).build());
	}
	
	@Override
	public ItemStack itemize() {
		return itemStack.clone();
	}
	
}
