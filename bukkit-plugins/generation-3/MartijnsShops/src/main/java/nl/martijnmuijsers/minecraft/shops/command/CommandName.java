package nl.martijnmuijsers.minecraft.shops.command;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum CommandName {
	
	MANAGE_OFFERS("offers"),
	CREATE_SHOP("shop"),
	HELP("martijnsshops"),
	COLLECT_FROM_COLLECTION_BOX("collect"),
	TOGGLE_SNEAK_SHOPS("sneakshops");
	
	public final String name;
	
}
