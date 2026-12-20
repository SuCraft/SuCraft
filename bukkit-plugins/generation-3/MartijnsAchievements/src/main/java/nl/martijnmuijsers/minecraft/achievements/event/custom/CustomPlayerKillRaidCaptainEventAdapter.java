package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.Material;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;

import nl.martijnmuijsers.util.minecraft.player.AdvancementUtils;

public class CustomPlayerKillRaidCaptainEventAdapter extends CustomEventAdapter<CustomPlayerKillEntityEvent, CustomPlayerKillRaidCaptainEvent> {
	
	private static final Advancement voluntaryExileAdvancement = AdvancementUtils.getByKey("adventure/voluntary_exile");
	
	@Override
	public Class<CustomPlayerKillRaidCaptainEvent> getAdaptedEventType() {
		return CustomPlayerKillRaidCaptainEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(CustomPlayerKillEntityEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerKillRaidCaptainEvent> adapt(CustomPlayerKillEntityEvent event) {
		if (event.getEntity().getType() == EntityType.PILLAGER || event.getEntity().getType() == EntityType.VINDICATOR || event.getEntity().getType() == EntityType.RAVAGER || event.getEntity().getType() == EntityType.WITCH || event.getEntity().getType() == EntityType.EVOKER || event.getEntity().getType() == EntityType.ILLUSIONER) {
			for (ItemStack drop : event.getDrops()) {
				if (drop.getType() == Material.WHITE_BANNER) {
					AdvancementUtils.award(voluntaryExileAdvancement, event.getPlayer());
					return Optional.of(new CustomPlayerKillRaidCaptainEvent(event));
				}
			}
		}
		return Optional.empty();
	}
	
}
