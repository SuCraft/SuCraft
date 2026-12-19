package nl.martijnmuijsers.util.minecraft.interfaceinventory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class InterfaceInventory {
	
	public static final Component simulationUpperTitle = Component.text("$SIM");
	
	private PlayerIdentifier player;
	private transient List<InterfaceInventoryListener> listeners = new ArrayList<>();
	private Component upperTitle;
	
	private InterfaceInventory(PlayerIdentifier player, Component upperTitle, InterfaceInventoryListener... listeners) {
		this.player = player;
		this.upperTitle = upperTitle;
		addListeners(listeners);
	}
	
	protected InterfaceInventory(Player player, Component upperTitle, InterfaceInventoryListener... listeners) {
		this(upperTitle.equals(simulationUpperTitle) ? null : PlayerIdentifier.getByPlayer(player), upperTitle, listeners);
	}
	
	public void addListeners(@SuppressWarnings("hiding") InterfaceInventoryListener... listeners) {
		for (InterfaceInventoryListener listener : listeners) {
			this.listeners.add(listener);
		}
	}
	
	public void applyToListeners(Consumer<InterfaceInventoryListener> consumer) {
		for (InterfaceInventoryListener listener : listeners) {
			consumer.accept(listener);
		}
	}
	
	public void applyToListeners(Function<InterfaceInventoryListener, Boolean> conditionFunction, Consumer<InterfaceInventoryListener> consumer) {
		applyToListeners(listener -> {
			if (conditionFunction.apply(listener)) {
				consumer.accept(listener);
			}
		});
	}
	
	/**
	 * @throws PlayerOfflineException if the player is not online
	 */
	public void show() throws PlayerOfflineException {
		updateData();
		InterfaceInventoryManager.instance().showInventory(player.getPlayer(), this);
	}
	
	public void onPressEscapeKey() {
		applyToListeners(listener -> listener.onPressEscapeKey());
	}
	
	public abstract void onClickUpper(int slot, ClickType clickType, boolean mayBeDoubleClick);
	
	public abstract void onClickLower(int slot, ClickType clickType, boolean mayBeDoubleClick);
	
	public abstract ItemStack[] getUpperContents();
	
	public Inventory constructUpper() {
		ItemStack[] contents = getUpperContents();
		// Do this because sometimes may forgot to create unusable in the long list of abstractions of inventories
		for (int i = 0; i < contents.length; i++) {
			contents[i] = contents[i] == null ? null : ItemStackBuilder.create(contents[i]).setUnusablePersistentData().build();
		}
		Inventory inventory = Bukkit.createInventory(null, contents.length, getUpperTitle());
		inventory.setContents(contents);
		return inventory;
	}
	
	/**
	 * @throws PlayerOfflineException when the player is not online
	 */
	public void update() throws PlayerOfflineException {
		try {
			updateData();
			// Sometimes, at this point, it seems the open inventory is only the player's own inventory - which is problematic because we then override all the contents of their inventory and go out of bounds causing an exception as below
			// So, we check if the open inventory is definitely not just a player inventory, and if it's definitely bigger than a player inventory first
			ItemStack[] contents = getUpperContents();
			boolean weAreDefinitelyNotAccidentallyOverridingThePlayerInventory = false;
			if (player.getPlayer().getOpenInventory().getTopInventory() != null) {
				if (!(player.getPlayer().getOpenInventory().getTopInventory() instanceof PlayerInventory)) {
					try {
						player.getPlayer().getOpenInventory().getItem(54); // This will throw IndexOutOfBoundsException if the player has no top inventory added on top of the bottom one
						weAreDefinitelyNotAccidentallyOverridingThePlayerInventory = true;
					} catch (@SuppressWarnings("unused") Exception e) {}
				}
			}
			if (!weAreDefinitelyNotAccidentallyOverridingThePlayerInventory) {
				InterfaceInventoryManager.instance().logger.warning("Something is wrong with an inventory the player opened - it seems there is no top inventory open for the player for some reason");
				InterfaceInventoryManager.instance().logger.warning("Because of this situation, the state of the inventory shown and the actions resulting from their clicks may be inconsistent with the state of the server-side data. This should absolutely never happen! Please determine the cause of the problem.");
				InterfaceInventoryManager.instance().logger.warning("To exit safely, we will simulate the player pressing the escape key and then close the inventory.");
				this.onPressEscapeKey();
				InterfaceInventoryManager.instance().planToCloseInterfaceInventory(getPlayer().getPlayer());
				return;
			}
			for (int i = 0; i < contents.length; i++) {
				player.getPlayer().getOpenInventory().setItem(i, contents[i]);
			}
		} catch (Exception e) {
			if (e instanceof PlayerOfflineException) {
				throw e;
			}
			// We really do not want any exception to happen here - throwing this exception into Bukkit will cause the player's inventory to be cleared!
			InterfaceInventoryManager.instance().logger.warning("Exception of type " + e.getClass().getName() + " occurred while updating player interface inventory: " + e);
			e.printStackTrace();
			InterfaceInventoryManager.instance().logger.warning("Because of this exception, the state of the inventory shown and the actions resulting from their clicks may be inconsistent with the state of the server-side data. This should absolutely never happen! Please determine the cause of the problem.");
			InterfaceInventoryManager.instance().logger.warning("To exit safely, we will simulate the player pressing the escape key and then close the inventory.");
			this.onPressEscapeKey();
			InterfaceInventoryManager.instance().planToCloseInterfaceInventory(getPlayer().getPlayer());
		}
	}
	
	public void updateData() {}
	
}
