package nl.martijnmuijsers.minecraft.chat.player.permission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.permission.TypicalPermission;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MartijnsChatPermission implements TypicalPermission {
	
	SAY("martijnschat.say"),
	USE_COLOR_CODES("martijnschat.use_color_codes"),
	ME("martijnschat.me"),
	LIST("martijnschat.list"),
	JOIN_MESSAGE("martijnschat.join"),
	LEAVE_MESSAGE("martijnschat.leave"),
	MODERATOR_ICON("martijnschat.moderator_icon"),
	DONATOR_ICON("martijnschat.donator_icon"),
	DONATOR_ICON_STONE("martijnschat.donator_icon_stone"),
	DONATOR_ICON_IRON("martijnschat.donator_icon_iron"),
	DONATOR_ICON_GOLD("martijnschat.donator_icon_gold"),
	DONATOR_ICON_DIAMOND("martijnschat.donator_icon_diamond"),
	CREATOR_ICON("martijnschat.creator_icon"),
	TELL("martijnschat.tell"),
	SNOOP("martijnschat.snoop"),
	MODERATOR_BROADCAST("martijnschat.broadcast"),
	MUTE("martijnschat.mute");
	
	@Getter
	private final String name;
	
}
