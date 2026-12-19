package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;

@Getter
public class RunnableStaticButton extends StaticButton {
	
	private final BiConsumer<ClickType, Boolean> clickTypeAndDoubleClickConsumer;
	
	public RunnableStaticButton(ItemStack itemStack, int index, BiConsumer<ClickType, Boolean> clickTypeAndDoubleClickConsumer) {
		super(itemStack, index);
		this.clickTypeAndDoubleClickConsumer = clickTypeAndDoubleClickConsumer;
	}
	
	public RunnableStaticButton(ItemStack itemStack, int index, Consumer<ClickType> clickTypeConsumer, boolean filterDoubleClicks) {
		this(itemStack, index, wrapWithDoubleClickFilter(clickTypeConsumer, filterDoubleClicks));
	}
	
	public RunnableStaticButton(ItemStack itemStack, int index, Consumer<ClickType> clickTypeConsumer) {
		this(itemStack, index, clickTypeConsumer, true);
	}
	
	public RunnableStaticButton(ItemStack itemStack, Component displayNameComponent, int index, BiConsumer<ClickType, Boolean> clickTypeAndDoubleClickConsumer) {
		super(itemStack, displayNameComponent, index);
		this.clickTypeAndDoubleClickConsumer = clickTypeAndDoubleClickConsumer;
	}
	
	public RunnableStaticButton(ItemStack itemStack, Component displayNameComponent, int index, Consumer<ClickType> clickTypeConsumer, boolean filterDoubleClicks) {
		this(itemStack, displayNameComponent, index, wrapWithDoubleClickFilter(clickTypeConsumer, filterDoubleClicks));
	}
	
	public RunnableStaticButton(ItemStack itemStack, Component displayNameComponent, int index, Consumer<ClickType> clickTypeConsumer) {
		this(itemStack, displayNameComponent, index, clickTypeConsumer, true);
	}
	
	/*public RunnableStaticButton(Material type, byte data, String displayName, int index, Consumer<ClickType> clickTypeConsumer) {
		super(type, data, displayName, index);
		this.clickTypeConsumer = clickTypeConsumer;
	}*/
	
	public RunnableStaticButton(Material type, Component displayNameComponent, int index, BiConsumer<ClickType, Boolean> clickTypeAndDoubleClickConsumer) {
		super(type, displayNameComponent, index);
		this.clickTypeAndDoubleClickConsumer = clickTypeAndDoubleClickConsumer;
	}
	
	public RunnableStaticButton(Material type, Component displayNameComponent, int index, Consumer<ClickType> clickTypeConsumer, boolean filterDoubleClicks) {
		this(type, displayNameComponent, index, wrapWithDoubleClickFilter(clickTypeConsumer, filterDoubleClicks));
	}
	
	public RunnableStaticButton(Material type, Component displayNameComponent, int index, Consumer<ClickType> clickTypeConsumer) {
		this(type, displayNameComponent, index, clickTypeConsumer, true);
	}
	
	public static BiConsumer<ClickType, Boolean> wrapWithDoubleClickFilter(Consumer<ClickType> clickTypeConsumer, boolean filterDoubleClicks) {
		return (clickType, mayBeDoubleClick) -> {
			if (!filterDoubleClicks || !mayBeDoubleClick) {
				clickTypeConsumer.accept(clickType);
			}
		};
	}
	
}
