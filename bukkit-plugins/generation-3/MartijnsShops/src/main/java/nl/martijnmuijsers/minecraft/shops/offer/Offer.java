package nl.martijnmuijsers.minecraft.shops.offer;

import java.util.Comparator;
import java.util.List;

import org.apache.commons.lang3.text.WordUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.json.JSONObject;

import lombok.Getter;
import net.kyori.adventure.text.format.TextColor;
import nl.martijnmuijsers.minecraft.shops.collectionbox.CollectionBox;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShopManager;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShopManager;
import nl.martijnmuijsers.minecraft.shops.util.item.OfficialItemStackList;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public abstract class Offer {
	
	/**
	 * Do not access this constructor outside of Offer or subclasses
	 */
	protected Offer(OfferId id, OfferType type, Money price, PlayerIdentifier owner) {
		this.id = id;
		this.type = type;
		this.price = price;
		this.owner = owner;
	}
	
	/**
	 * Do not access this constructor outside of Offer or subclasses
	 */
	protected Offer(Offer offer) {
		this(offer.id, offer.type, offer.price, offer.owner);
	}
	
	static final String idDatabaseKey = "id";
	static final String typeDatabaseKey = "type";
	static final String priceDatabaseKey = "price";
	static final String ownerDatabaseKey = "owner";
	
	protected boolean exists = true;
	@Getter
	protected OfferId id;
	@Getter
	protected OfferType type;
	@Getter
	protected Money price;
	@Getter
	protected PlayerIdentifier owner;
	
	public boolean exists() {
		return exists;
	}
	
	public void setNoLongerExists() {
		exists = false;
	}
	
	public List<LinkedShop> getLinkedShops() {
		return LinkedShopManager.instance().getLinkedShopsByOffer(this);
	}
	
	public List<BlockShop> getBlockShops() {
		return BlockShopManager.instance().getBlockShopsByOffer(this);
	}
	
	public void setPrice(Money price) {
		Money oldPrice = this.price;
		this.price = price;
		OfferManager.instance().offerPriceChanged(this, oldPrice);
	}
	
	public void setOwner(PlayerIdentifier owner) {
		PlayerIdentifier oldOwner = this.owner;
		this.owner = owner;
		OfferManager.instance().offerOwnerChanged(this, oldOwner);
	}
	
	public void setOwner(Player player) {
		setOwner(PlayerIdentifier.getByPlayer(player));
	}
	
	public boolean belongsTo(PlayerIdentifier playerIdentifier) {
		return owner.equals(playerIdentifier);
	}
	
	public boolean belongsTo(Player player) {
		return belongsTo(PlayerIdentifier.getByPlayer(player));
	}
	
	public abstract ItemStack itemize(boolean clearSellTypeIdentifier, boolean includeOwnerName, boolean includeOwnerAtType, boolean includeOwnerAtBottom, boolean includeId);
	
	/**
	 * For use in interfaces, dropped items, etc.
	 */
	public ItemStack itemizeUnusable(boolean clearSellTypeIdentifier, boolean includeOwnerName, boolean includeOwnerAtType, boolean includeOwnerAtBottom, boolean includeId) {
		return ItemStackBuilder.createTypicalForInterfaceInventory(itemize(clearSellTypeIdentifier, includeOwnerName, includeOwnerAtType, includeOwnerAtBottom, includeId)).build();
	}
	
	public abstract String getOneLineDescription();
	
	public abstract String getLowerCaseUseWord();
	
	@Deprecated
	public abstract ChatColor getPreferredChatColor();
	
	public abstract TextColor getPreferredTextColor();
	
	public String getCapitalizedUseWord() {
		return WordUtils.capitalize(getLowerCaseUseWord());
	}
	
	public abstract void addContentsToCollectionBox(CollectionBox collectionBox, boolean addMoneyToPlayerDirectly);
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(idDatabaseKey, id.toJSON());
		json.put(typeDatabaseKey, type.name());
		json.put(priceDatabaseKey, price.toJSON());
		json.put(ownerDatabaseKey, owner.getUUID().toString());
		return json;
	}
	
	@Override
	public int hashCode() {
		return id.hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		if (obj instanceof Offer) {
			return ((Offer) obj).id.equals(id);
		}
		return false;
	}
	
	public static final Comparator<Offer> COMPARATOR = (offer1, offer2) -> {
		int offerTypeComparison = -Integer.compare(offer1.getType().getIndex(), offer2.getType().getIndex());
		if (offerTypeComparison != 0) {
			return offerTypeComparison;
		}
		int officialItemStackIndexComparison = OfficialItemStackList.INDEX_COMPARATOR_OFFER.compare(offer1, offer2);//Integer.compare(OfficialItemStackList.getIndex(offer1), OfficialItemStackList.getIndex(offer2));
		if (officialItemStackIndexComparison != 0) {
			return officialItemStackIndexComparison;
		}
		return Integer.compare(offer1.getId().getNumber(), offer2.getId().getNumber());
	};
	
}
