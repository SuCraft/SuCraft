package nl.martijnmuijsers.minecraft.rewardtokens.player.permission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.permission.TypicalPermission;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MartijnsRewardTokensPermission implements TypicalPermission {
	
	SEE_OTHER_TOKENS("martijnsrewardtokens.seeothertokens"),
	STONE_DONATOR_TOKEN_BONUS("martijnsrewardtokens.donatortokenbonus.stone"),
	IRON_DONATOR_TOKEN_BONUS("martijnsrewardtokens.donatortokenbonus.iron"),
	GOLD_DONATOR_TOKEN_BONUS("martijnsrewardtokens.donatortokenbonus.gold"),
	DIAMOND_DONATOR_TOKEN_BONUS("martijnsrewardtokens.donatortokenbonus.diamond");
	
	@Getter
	private final String name;
	
}
