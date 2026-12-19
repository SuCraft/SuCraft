package nl.martijnmuijsers.minecraft.rewardtokens.locale;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Locale {
	
	public final String tokenCurrencyString = "SuCraft Token";
	public final String tokenShortCurrencyString = "ST";
	
	public String getTokenCurrencyString(double tokens) {
		return (tokens==1)?tokenCurrencyString:tokenCurrencyString+"s";
	}
	
}
