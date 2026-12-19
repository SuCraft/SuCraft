package nl.martijnmuijsers.minecraft.chat.command;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum CommandName {
	
	TOGGLE_MODERATOR_ICON("togglem"),
	SHOW_MODERATOR_ICON("showm"),
	HIDE_MODERATOR_ICON("hidem"),
	TOGGLE_DONATOR_ICON("toggled"),
	SHOW_DONATOR_ICON("showd"),
	HIDE_DONATOR_ICON("hided"),
	TOGGLE_CREATOR_ICON("togglec"),
	SHOW_CREATOR_ICON("showc"),
	HIDE_CREATOR_ICON("hidec"),
	ME("me"),
	TELL("tell"),
	REPLY("reply"),
	MODERATOR_BROADCAST("broadcast"),
	SAY("say"),
	LIST("list"),
	JOIN_MESSAGE("join"),
	LEAVE_MESSAGE("leave"),
	MUTE("mute"),
	UNMUTE("unmute"),
	IS_MUTED("ismuted");
	
	public final String name;
	
}
