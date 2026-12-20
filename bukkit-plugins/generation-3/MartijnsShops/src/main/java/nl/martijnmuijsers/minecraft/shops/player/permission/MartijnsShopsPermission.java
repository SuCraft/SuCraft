package nl.martijnmuijsers.minecraft.shops.player.permission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.permission.TypicalPermission;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MartijnsShopsPermission implements TypicalPermission {
	
	UNLINK_OTHERS("martijnsshops.unlink_others"),
	LINK_OTHERS("martijnsshops.link_others"),
	SEE_OWN_OFFER_IDS("martijnsshops.see_own_offer_ids"),
	SEE_OTHERS_OFFER_IDS("martijnsshops.see_others_offer_ids"),
	MANAGE_OTHERS("martijnsshops.manage_others");
	
	@Getter
	private final String name;
	
}
