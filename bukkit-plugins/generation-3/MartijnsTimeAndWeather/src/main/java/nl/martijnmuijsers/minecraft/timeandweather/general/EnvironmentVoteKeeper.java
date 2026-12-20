package nl.martijnmuijsers.minecraft.timeandweather.general;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.minecraft.player.settings.Setting;

@RequiredArgsConstructor
public class EnvironmentVoteKeeper<O extends EnvironmentOption<O>> {
	
	private final EnvironmentChoiceType choiceType;
	private final Class<O> optionClass;
	private final @NotNull Map<PlayerIdentifier, O> votesPerPlayer = new HashMap<>();
	
	private void clearOfflinePlayersFromVotes() {
		List<PlayerIdentifier> toRemove = new ArrayList<>();
		for (PlayerIdentifier playerIdentifier : votesPerPlayer.keySet()) {
			if (!playerIdentifier.isOnline()) {
				toRemove.add(playerIdentifier);
			}
		}
		for (PlayerIdentifier playerIdentifier : toRemove) {
			votesPerPlayer.remove(playerIdentifier);
		}
	}
	
	public void updateVoteFromPlayerSettings(Player player) {
		votesPerPlayer.put(PlayerIdentifier.getByPlayer(player), getPlayerSetting(player).get());
	}
	
	public void updateVoteFromPlayerSettingsIfNotKnown(Player player) {
		if (!votesPerPlayer.containsKey(PlayerIdentifier.getByPlayer(player))) {
			updateVoteFromPlayerSettings(player);
		}
	}
	
	public O getVoteForPlayer(Player player) {
		updateVoteFromPlayerSettingsIfNotKnown(player);
		return votesPerPlayer.get(PlayerIdentifier.getByPlayer(player));
	}
	
	public Map<O, Integer> getVotesPerOptionExceptPlayer(@Nullable Player player) {
		clearOfflinePlayersFromVotes();
		Map<O, Integer> votesPerOption = new HashMap<>();
		for (O option : getOptionValues()) {
			votesPerOption.put(option, 0);
		}
		for (Entry<PlayerIdentifier, O> entry : votesPerPlayer.entrySet()) {
			if (player == null || !entry.getKey().represents(player)) {
				votesPerOption.put(entry.getValue(), votesPerOption.get(entry.getValue()) + 1);
			}
		}
		return votesPerOption;
	}
	
	public Map<O, Integer> getVotesPerOption() {
		return getVotesPerOptionExceptPlayer(null);
	}
	
	/**
	 * Will only contain a votes per option map for worlds that are an overworld
	 */
	public Map<String, Map<O, Integer>> getVotesPerOptionPerWorldName() {
		clearOfflinePlayersFromVotes();
		Map<String, Map<O, Integer>> votesPerOptionPerWorldName = new HashMap<>();
		for (World world : Bukkit.getWorlds()) {
			if (world.getEnvironment() == Environment.NORMAL) {
				Map<O, Integer> votesPerOption = new HashMap<>();
				votesPerOptionPerWorldName.put(world.getName(), votesPerOption);
				for (O option : getOptionValues()) {
					votesPerOption.put(option, 0);
				}
			}
		}
		for (Entry<PlayerIdentifier, O> entry : votesPerPlayer.entrySet()) {
			try {
				World world = entry.getKey().getPlayer().getWorld();
				if (world.getEnvironment() == Environment.NORMAL) {
					Map<O, Integer> votesPerOption = votesPerOptionPerWorldName.get(world.getName());
					votesPerOption.put(entry.getValue(), votesPerOption.get(entry.getValue()) + 1);
				}
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
		return votesPerOptionPerWorldName;
	}
	
	public void setPlayerSettingToNextOption(Player player) {
		Setting<O> choice = getPlayerSetting(player);
		choice.set(choice.get().getNext());
	}
	
	public Setting<O> getPlayerSetting(Player player) {
		return choiceType.getPlayerSetting(player, optionClass);
	}
	
	public O[] getOptionValues() {
		return choiceType.getOptionValues(optionClass);
	}
	
}
