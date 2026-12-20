package nl.martijnmuijsers.minecraft.shops.activity.sub.chat;

import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.util.minecraft.activity.abstr.chat.CancellableChatActivityCaller;

public interface InputPriceActivityCaller extends CancellableChatActivityCaller {
	
	public void priceInputted(Money price);
	
}
