package nl.martijnmuijsers.minecraft.shops.activity.sub.inventory;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.Player;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.minecraft.shops.player.permission.MartijnsShopsPermission;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;

@Getter
public class OfferSelectionActivity extends ItemizedSelectionActivity<Offer> {
	
	public OfferSelectionActivity(Player player, ItemizedSelectionActivityCaller<Offer> caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<? extends List<? extends Offer>> offersSupplier, boolean showOwnerNames, boolean showOfferIds, boolean wrap) {
		this(player, caller, exitButton, inventoryUpperTitle, offersSupplier, showOwnerNames, showOfferIds, wrap, 1);
	}
	
	public OfferSelectionActivity(Player player, ItemizedSelectionActivityCaller<Offer> caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<? extends List<? extends Offer>> offersSupplier, boolean showOwnerNames, boolean showOfferIds, boolean wrap, int page) {
		super(player, caller, exitButton, inventoryUpperTitle, offersSupplier, offer -> offer.itemize(false, showOwnerNames, showOwnerNames, false, showOfferIds), wrap, page);
	}
	
	public static OfferSelectionActivity getOwnOfferSelectionActivity(Player player, ItemizedSelectionActivityCaller<Offer> caller, ExitButton exitButton, Component inventoryUpperTitle, boolean wrap) {
		return getOwnOfferSelectionActivity(player, caller, exitButton, inventoryUpperTitle, wrap, 1);
	}
	
	public static OfferSelectionActivity getOwnOfferSelectionActivity(Player player, ItemizedSelectionActivityCaller<Offer> caller, ExitButton exitButton, Component inventoryUpperTitle, boolean wrap, int page) {
		return new OfferSelectionActivity(player, caller, exitButton, inventoryUpperTitle, () -> OfferManager.instance().getOffersByOwner(player), false, MartijnsShopsPermission.SEE_OWN_OFFER_IDS.has(player), wrap, page);
	}
	
	@Override
	public Optional<Boolean> cacheItemizedObjectsAfterOneUpdate() {
		return Optional.of(true);
	}
	
}
