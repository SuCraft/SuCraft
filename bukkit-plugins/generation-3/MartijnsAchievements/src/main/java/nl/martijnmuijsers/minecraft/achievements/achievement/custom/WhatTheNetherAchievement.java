package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.Set;
import java.util.StringTokenizer;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomSyncPlayerChatEvent;

public class WhatTheNetherAchievement extends CustomAchievement {
	
	public static final String[] curseWords = {
			"ass",
			"asses",
			"asshole",
			"assholes",
			"bastard",
			"bitch",
			"bitches",
			"bullcrap",
			"bullshit",
			"crap",
			"cunt",
			"damn",
			"dick",
			"fack",
			"fak",
			"fek",
			"fuc",
			"fuck",
			"fucked",
			"fucker",
			"fuckin",
			"fucking",
			"fuk",
			"goddamn",
			"hell",
			//"idiot",
			//"idiots",
			"kut",
			//"loser",
			//"losers",
			//"moron",
			//"morons",
			"motherfuck",
			"motherfucker",
			"motherfuckin",
			"motherfucking",
			"pussy",
			"shat",
			"shit",
			"shits",
			"shitting",
			"shitty",
			"slut",
			"suck",
			"whore",
	};
	public static final Set<String> curseWordSet = Set.of(curseWords);
	
	@Override
	public String getAchievementId() {
		return "prex_cursed";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomSyncPlayerChat(CustomSyncPlayerChatEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			String lowerCaseMessage = event.getMessage().toLowerCase();
			StringTokenizer stringTokenizer = new StringTokenizer(lowerCaseMessage);
			while (stringTokenizer.hasMoreTokens()) {
				if (curseWordSet.contains(stringTokenizer.nextToken())) {
					markAsCompleted(player);
					return;
				}
			}
		}
	}
	
}
