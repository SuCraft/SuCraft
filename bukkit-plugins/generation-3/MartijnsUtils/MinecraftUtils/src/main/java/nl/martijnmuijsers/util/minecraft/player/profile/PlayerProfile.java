package nl.martijnmuijsers.util.minecraft.player.profile;

import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

@RequiredArgsConstructor
public abstract class PlayerProfile {
	
	@Getter
	private final PlayerIdentifier playerIdentifier;
	
	public Optional<Player> getPlayer() {
		return playerIdentifier.getOptionalPlayer();
	}
	
}
