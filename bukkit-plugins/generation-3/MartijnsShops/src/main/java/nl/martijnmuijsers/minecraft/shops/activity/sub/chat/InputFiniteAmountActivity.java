package nl.martijnmuijsers.minecraft.shops.activity.sub.chat;

import java.math.BigInteger;
import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.Player;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.util.math.exception.NegativeValueException;
import nl.martijnmuijsers.util.math.exception.ValueTooHighException;
import nl.martijnmuijsers.util.minecraft.activity.abstr.chat.CancellableChatActivity;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class InputFiniteAmountActivity extends CancellableChatActivity {
	
	private final InputFiniteAmountActivityCaller caller;
	
	private final Supplier<Optional<FiniteOfferAmount>> maxAmountSupplier;
	private final Runnable sendInputMessage;
	
	public InputFiniteAmountActivity(Player player, InputFiniteAmountActivityCaller caller, Supplier<Optional<FiniteOfferAmount>> maxAmountSupplier, Runnable sendInputMessage) {
		super(player, caller);
		this.caller = caller;
		this.maxAmountSupplier = maxAmountSupplier;
		this.sendInputMessage = sendInputMessage;
	}
	
	@Override
	public void start() throws PlayerOfflineException {
		super.start();
		this.sendInputMessage.run();
	}
	
	@Override
	public void onNonCancelChat(String message) {
		String lowerCaseMessage = message.toLowerCase();
		try {
			long number = Long.parseLong(lowerCaseMessage);
			try {
				FiniteOfferAmount amount = FiniteOfferAmount.getThrowExceptions(number);
				Optional<FiniteOfferAmount> maxAmount = maxAmountSupplier.get();
				if (maxAmount.isPresent() && amount.compareTo(maxAmount.get()) > 0) {
					try {
						Locale.sendInputAmountTooHigh(getPlayer().getPlayer(), message, maxAmountSupplier);
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					this.sendInputMessage.run();
				} else {
					end();
					caller.amountInputted(amount);
				}
			} catch (@SuppressWarnings("unused") NegativeValueException e) {
				try {
					Locale.sendInputAmountNegative(getPlayer().getPlayer(), message, maxAmountSupplier);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e1) {}
			} catch (@SuppressWarnings("unused") ValueTooHighException e) {
				try {
					Locale.sendInputAmountTooHigh(getPlayer().getPlayer(), message, maxAmountSupplier);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e1) {}
				this.sendInputMessage.run();
			}
			return;
		} catch (@SuppressWarnings("unused") NumberFormatException e) {}
		try {
			try {
				@SuppressWarnings("unused")
				BigInteger test = new BigInteger(lowerCaseMessage);
				Locale.sendInputAmountCrazyNumber(getPlayer().getPlayer(), message, maxAmountSupplier);
			} catch (@SuppressWarnings("unused") NumberFormatException e) {
				Locale.sendInputAmountNotAnInteger(getPlayer().getPlayer(), message, maxAmountSupplier);
			}
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		this.sendInputMessage.run();
	}
	
}
