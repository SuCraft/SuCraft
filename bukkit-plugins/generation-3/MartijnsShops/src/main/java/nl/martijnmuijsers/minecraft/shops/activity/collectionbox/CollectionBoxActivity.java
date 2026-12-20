package nl.martijnmuijsers.minecraft.shops.activity.collectionbox;

import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.minecraft.shops.activity.sub.chat.InputFiniteAmountActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.chat.InputFiniteAmountActivityCaller;
import nl.martijnmuijsers.minecraft.shops.collectionbox.CollectionBoxItemSlot;
import nl.martijnmuijsers.minecraft.shops.collectionbox.CollectionBoxManager;
import nl.martijnmuijsers.minecraft.shops.economy.EconomyManager;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.util.sound.MartijnsShopsSound;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableCompositeActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizeableSelectionActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class CollectionBoxActivity extends FinishableCompositeActivity {
	
	private final Logger logger;
	
	private static final Component inventoriesUpperTitle = Component.text("Collection box");
	
	@Setter
	private ItemDescription chosenItemToCollect;
	@Setter
	private boolean dropChosenItemToCollectIfNotFit = false;
	
	private final CachedSupplier<? extends ItemizeableSelectionActivity<CollectionBoxItemSlot>> subItemOverviewActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new ItemizeableSelectionActivity<CollectionBoxItemSlot>(getPlayer().getPlayer(), new ItemizedSelectionActivityCaller<CollectionBoxItemSlot>() {
				
				@SuppressWarnings("incomplete-switch")
				@Override
				public void selected(CollectionBoxItemSlot itemSlot, int offerIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
					if (!mayBeDoubleClick) {
						ItemDescription itemDescription = itemSlot.getItemDescription();
						switch (clickType) {
						case LEFT: case SHIFT_LEFT:
						{
							// Collect all
							try {
								CollectionBoxManager.instance().letPlayerCollectItemsFromCollectionBox(getPlayer().getPlayer(), itemDescription, Optional.empty(), true, true, clickType.equals(ClickType.SHIFT_LEFT));
							} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
							break;
						}
						case RIGHT: case SHIFT_RIGHT:
						{
							if (CollectionBoxManager.instance().getCollectionBoxByPlayer(getPlayer()).getItemAmount(itemDescription) > 1) {
								setChosenItemToCollect(itemDescription);
								setDropChosenItemToCollectIfNotFit(clickType.equals(ClickType.SHIFT_RIGHT));
								startSubActivity(getSubInputAmountActivitySupplier());
								return;
							}
							break;
						}
						}
					}
					startSubActivity(getSubItemOverviewActivitySupplier());
				}
				
				@Override
				public void exitButtonClicked() {
					escapeKeyPressed();
				}
				
				@Override
				public void escapeKeyPressed() {
					playerClose();
				}
				
			}, ExitButton.MINIMIZE, inventoriesUpperTitle, CollectionBoxManager.instance().getCollectionBoxByPlayer(getPlayer()).getItemSlotSupplier(), true) {
				
				@Override
				protected InterfaceInventory getInventory() throws PlayerOfflineException {
					return new ItemizeableSelectionActivityInventory() {
						
						protected static final int topBarCollectMoneyButtonIndex = 8;
						protected final ItemStack collectMoneyButtonItemStack = ItemStackBuilder.createUnusable(Material.GOLD_INGOT).setDisplayNameComponent(
								Component.text(EconomyManager.getPluralCurrencyStringSuffixFull()).color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD)
								)
								.build();
//								FormattingUtils.formatMiniMessageWithDefinitions("<gold><bold>%currency</bold></gold>", "currency", EconomyManager.getPluralCurrencyStringSuffixFull())).build();
						
						@Override
						public void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
							if (index == topBarCollectMoneyButtonIndex) {
								if (CollectionBoxManager.instance().getCollectionBoxByPlayer(getPlayer()).hasMoney()) {
									try {
										CollectionBoxManager.instance().letPlayerCollectMoneyFromCollectionBox(getPlayer().getPlayer(), true, true);
									} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
									try {
										update();
									} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
								}
								return;
							}
							super.onTopBarClick(index, clickType, mayBeDoubleClick);
						}
						
						@Override
						public ItemStack getTopBarItemStack(int index) {
							if (index == topBarCollectMoneyButtonIndex) {
								return getCollectMoneyButtonItemStack();
							}
							return super.getTopBarItemStack(index);
						}
						
						public ItemStack getCollectMoneyButtonItemStack() {
							if (!CollectionBoxManager.instance().getCollectionBoxByPlayer(getPlayer()).hasMoney()) {
								return null;
							}
							String[] lore = {ChatColor.GRAY + "Collect " + ChatColor.WHITE + CollectionBoxManager.instance().getCollectionBoxByPlayer(getPlayer()).getMoney().toStringWithCurrency("" + ChatColor.GOLD)};
							return ItemStackBuilder.createTypicalForInterfaceInventory(collectMoneyButtonItemStack).setLore(lore).build();
						}
						
					};
				}
				
			};
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	private final CachedSupplier<? extends InputFiniteAmountActivity> subInputAmountActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			// Not totally correct: now can only collect up to FiniteOfferAmount.MAX (unlikely that collection box will contain more though)
			Supplier<Optional<FiniteOfferAmount>> maxAmountSupplier = () -> Optional.of(FiniteOfferAmount.getClamped(CollectionBoxManager.instance().getCollectionBoxByPlayer(getPlayer()).getItemAmount(chosenItemToCollect)));
			return new InputFiniteAmountActivity(getPlayer().getPlayer(), new InputFiniteAmountActivityCaller() {
				
				@Override
				public void amountInputted(FiniteOfferAmount amount) {
					if (amount.equals(FiniteOfferAmount.ZERO)) {
						cancelled();
						return;
					}
					// Collect the chosen amount
					try {
						CollectionBoxManager.instance().letPlayerCollectItemsFromCollectionBox(getPlayer().getPlayer(), getChosenItemToCollect(), Optional.of(amount.getAmount()), true, true, isDropChosenItemToCollectIfNotFit());
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					startSubActivity(getSubItemOverviewActivitySupplier());
				}
				
				@Override
				public void cancelled() {
					startSubActivity(getSubItemOverviewActivitySupplier());
				}
				
				@Override
				public void walkedAway() {
					// Since this is a remote activity, walking away has no effect now
				}
				
			}, maxAmountSupplier, () -> getPlayer().getOptionalPlayer().ifPresent(player -> Locale.sendInputAmount(player, maxAmountSupplier, "amount")));
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	public CollectionBoxActivity(Player player) {
		super(player);
		this.logger = new Logger(CollectionBoxManager.logger, "Collection activity");
	}
	
	@Override
	public CachedSupplier<? extends Activity> getInitialActivity() {
		return subItemOverviewActivitySupplier;
	}
	
	public void playerClose() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	@Override
	public void start() {
		super.start();
		try {
			MartijnsShopsSound.OPEN_COLLECTION_BOX.play(getPlayer().getPlayer());
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
}
