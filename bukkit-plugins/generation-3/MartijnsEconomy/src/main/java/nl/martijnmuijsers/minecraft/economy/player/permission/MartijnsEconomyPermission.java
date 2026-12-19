package nl.martijnmuijsers.minecraft.economy.player.permission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.permission.TypicalPermission;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MartijnsEconomyPermission implements TypicalPermission {
	
	MONEY_SEE("martijnseconomy.money"),
	MONEY_SEE_OTHER("martijnseconomy.money.other"),
	MONEY_SET("martijnseconomy.money.set"),
	MONEY_SET_OTHER("martijnseconomy.money.set.other"),
	MONEY_PAY("martijnseconomy.money.pay"),
	SEE_TRANSACTIONS_LIVE("martijnseconomy.transaction.see.live");
	
	@Getter
	private final String name;
	
}
