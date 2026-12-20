package nl.martijnmuijsers.minecraft.shops.activity.sub.chat;

import java.math.BigDecimal;

import org.bukkit.entity.Player;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.util.math.exception.NegativeValueException;
import nl.martijnmuijsers.util.math.exception.ValueTooHighException;
import nl.martijnmuijsers.util.math.exception.ValueTooPreciseException;
import nl.martijnmuijsers.util.minecraft.activity.abstr.chat.CancellableChatActivity;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class InputPriceActivity extends CancellableChatActivity {
	
	private final InputPriceActivityCaller caller;
	
	public InputPriceActivity(Player player, InputPriceActivityCaller caller) {
		super(player, caller);
		this.caller = caller;
	}
	
	@Override
	public void start() throws PlayerOfflineException {
		super.start();
		Locale.sendInputPrice(getPlayer().getPlayer());
	}
	
	@Override
	public void onNonCancelChat(String message) {
		String lowerCaseMessage = message.toLowerCase();
		if (lowerCaseMessage.contains(",")) {
			try {
				Locale.sendInputPriceContainsComma(getPlayer().getPlayer(), message);
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			return;
		}
		try {
			double number = Double.parseDouble(lowerCaseMessage);
			try {
				Money price = Money.getOfferPrice(number);
				end();
				caller.priceInputted(price);
			} catch (@SuppressWarnings("unused") NegativeValueException e) {
				try {
					Locale.sendInputPriceNegative(getPlayer().getPlayer(), message);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e1) {}
			} catch (@SuppressWarnings("unused") ValueTooHighException e) {
				try {
					Locale.sendInputPriceTooHigh(getPlayer().getPlayer(), message);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e1) {}
			} catch (@SuppressWarnings("unused") ValueTooPreciseException e) {
				try {
					Locale.sendInputPriceTooPrecise(getPlayer().getPlayer(), message);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e1) {}
			}
			return;
		} catch (@SuppressWarnings("unused") NumberFormatException e) {}
		try {
			try {
				@SuppressWarnings("unused")
				BigDecimal test = new BigDecimal(lowerCaseMessage);
				Locale.sendInputPriceCrazyNumber(getPlayer().getPlayer(), message);
			} catch (@SuppressWarnings("unused") NumberFormatException e) {
				Locale.sendInputPriceNotANumber(getPlayer().getPlayer(), message);
			}
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
}
