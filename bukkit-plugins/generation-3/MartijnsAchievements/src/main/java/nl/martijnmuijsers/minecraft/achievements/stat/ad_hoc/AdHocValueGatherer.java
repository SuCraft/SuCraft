package nl.martijnmuijsers.minecraft.achievements.stat.ad_hoc;

import java.util.Optional;

import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public interface AdHocValueGatherer {
	
	public AdHocStatKey createKey();
	
	public Optional<Object> getGatheredValueAndClear(PlayerIdentifier playerIdentifier);
	
}
