package nl.martijnmuijsers.minecraft.shops.activity.sub.inventory;

import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.linkedshops.ManageOfferLinkedShopsInventory;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.linkedshops.ManageOfferLinkedShopsInventoryListener;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ManageOfferLinkedShopsInventoryActivity extends ManageOptionalOfferInventoryActivity implements ManageOfferLinkedShopsInventoryListener {
	
	private final ManageOfferLinkedShopsInventoryActivityCaller caller;
	
	private Supplier<? extends Offer> offerSupplier;
	
	public ManageOfferLinkedShopsInventoryActivity(Player player, ManageOfferLinkedShopsInventoryActivityCaller caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<? extends Offer> offerSupplier, boolean canShowUnlinkButton, boolean canShowUnlinkAllButton, boolean canShowRemoveButton) {
		super(player, caller, exitButton, inventoryUpperTitle, () -> Optional.of(offerSupplier.get()), canShowUnlinkButton, canShowUnlinkAllButton, canShowRemoveButton);
		this.caller = caller;
		this.offerSupplier = offerSupplier;
	}
	
	@Override
	public void onSelect(LinkedShop itemizedObject, int itemizedObjectIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
		if (clickType == ClickType.LEFT) {
			//TODO teleport to nearest teleport
		} else if (clickType == ClickType.MIDDLE) {
			//TODO teleport to shop exactly if permission
		} else if (clickType == ClickType.RIGHT) {
			caller.specificUnlinkChosen(itemizedObject);
		}
	}
	
	@Override
	public ManageOfferLinkedShopsInventory getInventory() throws PlayerOfflineException {
		return new ManageOfferLinkedShopsInventory(getPlayer().getPlayer(), getInventoryUpperTitle(), getExitButton(), offerSupplier, 1, isCanShowUnlinkButton(), isCanShowUnlinkAllButton(), isCanShowRemoveButton(), this);
	}
	
	@Override
	public void setOptionalOfferSupplier(Supplier<? extends Optional<? extends Offer>> optionalOfferSupplier) {
		this.offerSupplier = () -> optionalOfferSupplier.get().get();
		super.setOptionalOfferSupplier(optionalOfferSupplier);
	}
	
}
