package nl.martijnmuijsers.minecraft.shops.offer.amount;

import java.util.function.Supplier;

import org.bukkit.ChatColor;
import org.json.JSONObject;

import lombok.Getter;
import net.kyori.adventure.text.format.TextColor;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.offer.ItemOffer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferId;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.math.exception.CannotAddToValueException;
import nl.martijnmuijsers.util.math.exception.CannotSubtractFromValueException;
import nl.martijnmuijsers.util.math.exception.NegativeValueException;
import nl.martijnmuijsers.util.math.exception.NotFiniteException;
import nl.martijnmuijsers.util.math.exception.ValueTooHighException;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public abstract class ItemAmountOffer extends ItemOffer {
	
	/**
	 * Do not access this constructor outside of Offer or subclasses
	 */
	protected ItemAmountOffer(OfferId id, OfferType type, Money price, PlayerIdentifier owner, ItemDescription itemDescription, OfferAmount amount) {
		super(id, type, price, owner, itemDescription);
		this.amount = amount;
	}
	
	static final String amountDatabaseKey = "amount";
	
	@Getter
	protected OfferAmount amount;
	
	/**
	 * @throws NegativeValueException if the amount given is negative
	 * @throws ValueTooHighException if the amount given is higher than allowed
	 */
	public void setAmount(long amount) throws NegativeValueException, ValueTooHighException {
		this.amount = FiniteOfferAmount.getThrowExceptions(amount);
	}
	
	public void setAmount(OfferAmount amount) {
		OfferAmount oldAmount = this.amount;
		this.amount = amount;
		OfferManager.instance().offerItemAmountChanged(this, oldAmount);
	}
	
	/**
	 * @return How much was actually added
	 * @throws NegativeValueException if the amount given is negative and that matters
	 * @throws CannotAddToValueException if this amount cannot be logically added to
	 */
	public long addToAmount(@SuppressWarnings("hiding") long amount) throws NegativeValueException, CannotAddToValueException {
		Pair<OfferAmount, Long> newAmount = this.amount.add(amount);
		setAmount(newAmount.first());
		return newAmount.second();
	}
	
	/**
	 * @return How much was actually subtracted
	 * @throws NegativeValueException if the amount given is negative and that matters
	 * @throws CannotSubtractFromValueException if this amount cannot be logically subtracted from
	 */
	public long subtractFromAmount(@SuppressWarnings("hiding") long amount) throws NegativeValueException, CannotSubtractFromValueException {
		Pair<OfferAmount, Long> newAmount = this.amount.subtract(amount);
		setAmount(newAmount.first());
		return newAmount.second();
	}
	
	/**
	 * @throws NotFiniteException if the amount of this offer is not finite
	 */
	public Money getTotalPrice() throws NotFiniteException {
		if (!(getAmount() instanceof FiniteOfferAmount)) {
			throw new NotFiniteException();
		}
		return getPrice().multiplyUnsafeNonOfferPrice((FiniteOfferAmount) getAmount());
	}
	
	/**
	 * @return null if the amount of this offer is not finite
	 */
	public Money getTotalPriceUnsafe() {
		try {
			return getTotalPrice();
		} catch (@SuppressWarnings("unused") NotFiniteException e) {
			return null;
		}
	}
	
	public Supplier<FiniteOfferAmount> getAlreadyPresentAmountSupplier() {
		return () -> (FiniteOfferAmount) getAmount();
	}
	
	public Supplier<Money> getAlreadyPresentMoneySupplier() {
		return () -> getTotalPriceUnsafe();
	}
	
	/*public Supplier<Optional<OfferId>> getOptionalOfferIdSupplier() {
		return () -> Optional.of(getId());
	}*/
	
	@Override
	public String getOneLineDescription() {
		return getOneLineDescriptionTypeIdentifier() + " " + (amount.equals(FiniteOfferAmount.ZERO)?ChatColor.RED:ChatColor.AQUA) + amount.toPascalCaseString() + " " + ChatColor.WHITE + itemDescription.toString() + ChatColor.GRAY + " for " + ChatColor.YELLOW + price.toStringWithPossiblyCurrency("" + ChatColor.WHITE) + ChatColor.WHITE + " each " + ChatColor.DARK_GRAY + id.toHashtagString();
	}
	
	@Override
	public JSONObject toJSON() {
		JSONObject json = super.toJSON();
		json.put(amountDatabaseKey, amount.toDatabaseString());
		return json;
	}
	
	@Override
	public String getBlockShopDisplayItemCustomName() {
		ChatColor priceColor = ChatColor.WHITE;
		@SuppressWarnings("hiding")
		OfferAmount amount = getAmount();
		if (amount instanceof FiniteOfferAmount) {
			FiniteOfferAmount finiteAmount = (FiniteOfferAmount) amount;
			if (finiteAmount.getAmount() == 0) {
				priceColor = ChatColor.RED;
			}
		}
		return priceColor+""+ChatColor.BOLD+price.toString(null);
	}
	
	public String getOneLineDescriptionTypeIdentifier() {
		return type.oneLineDescriptionTypeIdentifier;
	}
	
	@Override
	public String getLowerCaseUseWord() {
		return type.lowerCaseUseWord;
	}
	
	public String getLowerCaseReverseUseWord() {
		return type.lowerCaseReverseUseWord;
	}
	
	@Override
	@Deprecated
	public ChatColor getPreferredChatColor() {
		return type.preferredChatColor;
	}
	
	@Override
	public TextColor getPreferredTextColor() {
		return type.preferredTextColor;
	}
	
	@Override
	public boolean hasRunOut() {
		return amount.equals(FiniteOfferAmount.ZERO);
	}
	
}
