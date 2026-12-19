package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.item.Itemizeable;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum ExitButton implements Itemizeable {
	
//	BACK(Material.SPRUCE_DOOR, ChatColor.GRAY + "" + ChatColor.BOLD + /*"➥ " + */"Back"),
//	MINIMIZE(Material.SPRUCE_DOOR, ChatColor.GRAY + "" + ChatColor.BOLD + /*"↓ " + */"Minimize"),
//	CANCEL(Material.BARRIER, ChatColor.RED + "" + ChatColor.BOLD + /*"∅ " + */"Cancel");
	
	BACK(Material.SPRUCE_DOOR,
			Component.text("Back").color(NamedTextColor.GRAY).decorate(TextDecoration.BOLD)
			),
	MINIMIZE(Material.SPRUCE_DOOR,
			Component.text("Minimize").color(NamedTextColor.GRAY).decorate(TextDecoration.BOLD)
			),
	CANCEL(Material.BARRIER,
			Component.text("Cancel").color(NamedTextColor.RED).decorate(TextDecoration.BOLD)
			);
	
	private final ItemStack itemStack;
	
	private ExitButton(ItemStack itemStack, Component displayNameComponent) {
		this(ItemStackBuilder.createTypicalForInterfaceInventory(itemStack).setDisplayNameComponent(displayNameComponent).build());
	}
	
	/*private ExitButton(Material type, int durability, String displayName) {
		this(ItemStackBuilder.createUnusable(type, 1, durability).setDisplayName(displayName).build());
	}*/
	
	private ExitButton(Material type, Component displayNameComponent) {
		this(ItemStackBuilder.createUnusable(type).setDisplayNameComponent(displayNameComponent).build());
	}
	
	@Override
	public ItemStack itemize() {
		return itemStack.clone();
	}
	
}
