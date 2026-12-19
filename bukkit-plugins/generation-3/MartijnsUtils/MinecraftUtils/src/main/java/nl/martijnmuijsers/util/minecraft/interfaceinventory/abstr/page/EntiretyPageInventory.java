package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class EntiretyPageInventory extends PageInventory {
	
	// EntiretyPageInventory.getPageInventory can be overridden, but note that the size parameter in the constructor must then also be changed accordingly to the set page size + 18
	public static final int defaultPageSize = 36;
	
	private static final ItemStack firstPageItemStack = ItemStackBuilder.createUnusable(Material.MAP).setDisplayNameComponent(
			Component.text("First").color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD)
			.append(
					Component.text(" page").color(NamedTextColor.GRAY)
					)
			)
			.build();
	private static final ItemStack lastPageItemStack = ItemStackBuilder.createUnusable(Material.MAP).setDisplayNameComponent(
			Component.text("Last").color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD)
			.append(
					Component.text(" page").color(NamedTextColor.GRAY)
					)
			)
			.build();
	
	private final boolean wrap;
	private int page;
	
	protected EntiretyPageInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, InterfaceInventoryListener... listeners) {
		this(player, upperTitle, exitButton, defaultPageSize+18, wrap, listeners);
	}
	
	protected EntiretyPageInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, int initialPage, InterfaceInventoryListener... listeners) {
		this(player, upperTitle, exitButton, defaultPageSize+18, wrap, initialPage, listeners);
	}
	
	protected EntiretyPageInventory(Player player, Component upperTitle, ExitButton exitButton, int size, boolean wrap, InterfaceInventoryListener... listeners) {
		this(player, upperTitle, exitButton, size, wrap, 1, listeners);
	}
	
	protected EntiretyPageInventory(Player player, Component upperTitle, ExitButton exitButton, int size, boolean wrap, int initialPage, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, size, listeners);
		this.wrap = wrap;
		setPage(initialPage);
	}
	
	@Override
	public void onClickContent(int slot, ClickType clickType, boolean mayBeDoubleClick) {
		int index = slot+(getPage()-1)*getPageSize();
		if (index < getEntiretyContents().size()) {
			onClickEntiretyItem(index, clickType, mayBeDoubleClick);
		}
	}
	
	@Override
	public void onNextPageButton(ClickType clickType, boolean mayBeDoubleClick) {
		if (!clickType.equals(ClickType.DOUBLE_CLICK) && !mayBeDoubleClick) {
			updateData();
			if (page == getMaxPage()) {
				setPage(1);
			} else {
				setPage(page+1);
			}
			try {
				update();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
	}
	
	@Override
	public boolean isNextPageButtonVisible() {
		return (wrap && getMaxPage() > 1) || getPage() < getMaxPage();
	}
	
	@Override
	public void onPreviousPageButton(ClickType clickType, boolean mayBeDoubleClick) {
		if (!clickType.equals(ClickType.DOUBLE_CLICK) && !mayBeDoubleClick) {
			updateData();
			if (page == 1) {
				setPage(getMaxPage());
			} else {
				setPage(page-1);
			}
			try {
				update();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
	}
	
	@Override
	public boolean isPreviousPageButtonVisible() {
		return (wrap && getMaxPage() > 1) || getPage() > 1;
	}
	
	protected ItemStack getItemStackWithPageChangeLoreAdded(ItemStack itemStack, @SuppressWarnings("unused") boolean next) {
		if (itemStack == null) {
			return null;
		}
		ItemStackBuilder itemStackBuilder = ItemStackBuilder.create(itemStack);
		@SuppressWarnings("hiding")
		int page = getPage();
		/*int newPage;
		if (next) {
			if (page == getMaxPage()) {
				newPage = 1;
			} else {
				newPage = page + 1;
			}
		} else {
			if (page == 1) {
				newPage = getMaxPage();
			} else {
				newPage = page - 1;
			}
		}*/
		
		//String pageChangeString = ChatColor.DARK_GRAY + "Current: " + ChatColor.GRAY + ChatColor.UNDERLINE + page + ChatColor.DARK_GRAY + " / " + net.md_5.bungee.api.ChatColor.GRAY + getMaxPage();
		Component pageChangeComponent = Component.text("Current: ").color(NamedTextColor.DARK_GRAY)
				.append(
						Component.text(page).color(NamedTextColor.GRAY).decorate(TextDecoration.UNDERLINED)
						)
				.append(
						Component.text(" / ").color(NamedTextColor.DARK_GRAY)
						)
				.append(
						Component.text(getMaxPage()).color(NamedTextColor.GRAY)
						);
		
		/*
		String pageString = ChatColor.GRAY + "" + ChatColor.UNDERLINE + page + ChatColor.RESET;
		String newPageString = ChatColor.WHITE + "" + newPage;
		String totalPagesString = ChatColor.DARK_GRAY + "/ " + ChatColor.ITALIC + getMaxPage() + ChatColor.RESET;
		//newPageString += " " + totalPagesString;
		String pageChangeString;
		if (next) {
			pageChangeString = pageString + ChatColor.DARK_GRAY + " → " + newPageString;
		} else {
			pageChangeString = newPageString + ChatColor.DARK_GRAY + " ← " + pageString;
		}
		//pageChangeString += " " + totalPagesString;
		pageChangeString += "   " + totalPagesString;*/
		
		//itemStackBuilder.addLore(pageChangeString);
		itemStackBuilder.addLoreComponent(pageChangeComponent);
		
		//itemStackBuilder.addLore(totalPagesString);
		return itemStackBuilder.build();
	}
	
	@Override
	public ItemStack getPreviousPageItemStack() {
		ItemStack itemStack;
		if (wrap && getMaxPage() > 1 && page == 1) {
			itemStack = lastPageItemStack;
		} else {
			itemStack = super.getPreviousPageItemStack();
		}
		return getItemStackWithPageChangeLoreAdded(itemStack, false);
	}
	
	@Override
	public ItemStack getNextPageItemStack() {
		ItemStack itemStack;
		if (wrap && page > 1 && page == getMaxPage()) {
			itemStack = firstPageItemStack;
		} else {
			itemStack = super.getNextPageItemStack();
		}
		return getItemStackWithPageChangeLoreAdded(itemStack, true);
	}
	
	@Override
	public ItemStack[] getContentContents() {
		int maxPage = getMaxPage();
		if (getPage() > maxPage) {
			setPage(maxPage);
		}
		int pageSize = getPageSize();
		ItemStack[] contents = new ItemStack[pageSize];
		List<ItemStack> entiretyContents = getEntiretyContents();
		for (int i = 0; i < pageSize; i++) {
			int j = i+(getPage()-1)*pageSize;
			if (j < entiretyContents.size()) {
				contents[i] = entiretyContents.get(j);
			}
		}
		return contents;
	}
	
	public int getMaxPage() {
		int contentsLength = getEntiretyContents().size();
		int pageSize = getPageSize();
		if (contentsLength == 0) {
			return 1;
		}
		if (contentsLength % pageSize == 0) {
			return contentsLength/pageSize;
		}
		return contentsLength/pageSize+1;
	}
	
	public int getPageSize() {
		return defaultPageSize;
	}
	
	public abstract List<ItemStack> getEntiretyContents();
	
	public abstract void onClickEntiretyItem(int index, ClickType clickType, boolean mayBeDoubleClick);
	
	protected void setPage(int page) {
		this.page = page;
	}
	
}
