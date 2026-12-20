package nl.martijnmuijsers.minecraft.votes.vote;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)@RequiredArgsConstructor
public enum VoteWebsite {
	
	UNKNOWN(null, 1000L*3600*24*365*100 /* 100 years (enough to never happen but still fit comfortably within long computation) */, null, "<unknown>"),
	TOPG(playerName -> "https://topg.org/Minecraft/in-622108" + (playerName == null ? "" : "-" + playerName), 1000L*3600*24 /* 1 day as default (actual value unknown) */, "TopG.org", "TopG"),
	MINECRAFT_MULTIPLAYER(playerName -> "https://minecraft-mp.com/server/277053/vote/" + (playerName == null ? "" : "?username=" + playerName), 1000L*3600*24 /* 1 day as default (actual value unknown) */, "Minecraft-MP.com", "Minecraft Multiplayer"),
	MINECRAFT_SERVER_NET(playerName -> "https://minecraft-server.net/vote/Infima/", 1000L*3600*24 /* 1 day as default (actual value unknown) */, "Minecraft-Server.net", "Minecraft-Server.net"),
	MINECRAFT_SERVER_LIST_COM(playerName -> "https://minecraft-server-list.com/server/476848/vote/", 1000L*3600*24 /* 1 day as default (actual value unknown) */, "MCSL", "MCSL"),
	TOP_MINECRAFT_SERVERS(playerName -> "https://topminecraftservers.org/vote/15225", 1000L*3600*24 /* 1 day as default (actual value unknown) */, "TopMinecraftServers", "Top Minecraft Servers"),
	MINECRAFT_SERVERS_ORG(playerName -> "https://minecraftservers.org/vote/603400", 1000L*3600*24 /* 1 day as default (actual value unknown) */, "MinecraftServers.org", "MinecraftServers.org"),
	MINECRAFT_SERVERLIST(playerName -> "https://www.minecraft-serverlist.net/vote/23988", 1000L*3600*24 /* 1 day as default (actual value unknown) */, "minecraft-serverlist.net", "Minecraft-Serverlist"),
	SERVERPACT(playerName -> "https://serverpact.nl/vote-30827" + (playerName == null ? "" : "&username=" + playerName), 1000L*3600*24 /* 1 day as default (actual value unknown) */, "SERVERPACT.NL", "ServerPact"),
	MINECRAFT_KRANT(playerName -> "https://www.minecraftkrant.nl/serverlijst/sucraft", 1000L*3600*12 /* 12 hours, says on website */, "minecraftkrant.nl", "Minecraft Krant");
	
	@Getter(AccessLevel.NONE)
	@Nullable Function<@Nullable String, @NotNull String> urlFromPlayerName;
	long voteTimeoutInMillis;
	@Nullable String votifierServiceName;
	@NotNull String displayName;
	
	public @Nullable String getURL(@Nullable String playerName) {
		return urlFromPlayerName == null ? null : urlFromPlayerName.apply(playerName);
	}
	
	private final static Map<String, VoteWebsite> websitesByVotifierServiceName = new HashMap<>();
	static {
		for (VoteWebsite website : VoteWebsite.values()) {
			if (website.getVotifierServiceName() != null) {
				websitesByVotifierServiceName.put(website.getVotifierServiceName(), website);
			}
		}
	}
	
	/**
	 * @return UNKNOWN if no website with the given service name was found
	 */
	public static @NotNull VoteWebsite getByVotifierServiceName(String serviceName) {
		return Optional.ofNullable(websitesByVotifierServiceName.get(serviceName)).orElse(UNKNOWN);
	}
	
}
