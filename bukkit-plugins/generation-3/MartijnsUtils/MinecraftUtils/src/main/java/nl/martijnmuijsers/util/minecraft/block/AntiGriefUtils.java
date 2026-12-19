package nl.martijnmuijsers.util.minecraft.block;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.experimental.UtilityClass;
import net.coreprotect.CoreProtect;
import net.coreprotect.CoreProtectAPI;
import net.coreprotect.CoreProtectAPI.ParseResult;
import nl.martijnmuijsers.util.minecraft.plugin.dependent.BasePluginDependent;

@UtilityClass
public class AntiGriefUtils {
	
	public @NotNull Optional<CoreProtectAPI> getCoreProtectAPIIfEnabled() {
		@Nullable Plugin coreProtectPlugin = Bukkit.getPluginManager().getPlugin("CoreProtect");
		if (coreProtectPlugin == null || !(coreProtectPlugin instanceof CoreProtect)) {
			return Optional.empty();
        }
		@NotNull CoreProtectAPI coreProtectAPI = ((CoreProtect) coreProtectPlugin).getAPI();
        if (coreProtectAPI.isEnabled() == false) {
        	return Optional.empty();
        }
        if (coreProtectAPI.APIVersion() < 7) {
            return Optional.empty();
        }
        return Optional.of(coreProtectAPI);
	}
	
	/**
	 * Searches approximately 20 years back by default
	 * Warning: is not very accurate: just checks if there is any non-# (like #bamboo) action at that block ever (including maybe, a kill action, etc.)
	 */
	public void hasEverBeenEditedByPlayerBefore(@NotNull BlockCoordinates block, @NotNull Consumer<@NotNull Optional<Boolean>> resultConsumer) {
		hasEverBeenEditedByPlayerBefore(block, 20 * 366 * 24 * 3600, resultConsumer);
	}
	
	/**
	 * Warning: is not very accurate: just checks if there is any non-# (like #bamboo) action at that block ever (including maybe, a kill action, etc.)
	 */
	public void hasEverBeenEditedByPlayerBefore(@NotNull BlockCoordinates block, int secondsToSearchBack, @NotNull Consumer<@NotNull Optional<Boolean>> resultConsumer) {
		@NotNull Optional<CoreProtectAPI> optionalCoreProtectAPI = getCoreProtectAPIIfEnabled();
		if (optionalCoreProtectAPI.isEmpty()) {
			resultConsumer.accept(Optional.empty());
			return;
		}
		@NotNull CoreProtectAPI coreProtectAPI = optionalCoreProtectAPI.get();
		try {
			Bukkit.getScheduler().runTaskAsynchronously(BasePluginDependent.getUtilsWrapperPlugin(), () -> {
				List<String[]> lookupResultRows = coreProtectAPI.performLookup(secondsToSearchBack, null, null, null, null, null, 2, block.getLocation().get());
				//System.out.println("Lookup is: " + lookupResultRows);
				if (lookupResultRows == null) {
					resultConsumer.accept(Optional.empty());
					return;
				}
				for (String lookupResultRow[] : lookupResultRows) {
					ParseResult parseResult = coreProtectAPI.parseResult(lookupResultRow);
					if (parseResult.getX() == block.x && parseResult.getY() == block.y && parseResult.getZ() == block.z) {
						if (parseResult.getPlayer() != null) {
							if (!parseResult.getPlayer().startsWith("#")) {
								if (!parseResult.isRolledBack()) {
									resultConsumer.accept(Optional.of(true));
									return;
								}
							}
						}
					}
				}
				resultConsumer.accept(Optional.of(false));
			});
		} catch (@SuppressWarnings("unused") Exception e) {
			resultConsumer.accept(Optional.empty());
		}
	}
	
}
