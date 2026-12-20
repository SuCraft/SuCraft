package nl.martijnmuijsers.minecraft.shops.activity.sub.chat;

import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.util.minecraft.activity.abstr.chat.CancellableChatActivityCaller;

public interface InputFiniteAmountActivityCaller extends CancellableChatActivityCaller {
	
	public void amountInputted(FiniteOfferAmount amount);
	
}
