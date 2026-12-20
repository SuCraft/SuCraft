package nl.martijnmuijsers.minecraft.protectnonblockthings.locale;

import org.bukkit.ChatColor;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.LeashHitch;
import org.bukkit.entity.Painting;
import org.bukkit.entity.Player;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.minecraft.protectnonblockthings.player.permission.MartijnsProtectNonBlockThingsPermission;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

@UtilityClass
public final class Locale {
	
	public String getEntityDescription(Entity entity) {
		return entity.getType().name().replace('_', ' ').toLowerCase();
	}
	
	public void sendBreakEntityWithoutOwner(Player player, Entity entity) {
		if (
				(entity instanceof Painting && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_BREAK_OWNERLESS_PAINTINGS.has(player))
				|| (entity instanceof ItemFrame && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_BREAK_OWNERLESS_ITEM_FRAMES.has(player))
				|| (entity instanceof LeashHitch && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_BREAK_OWNERLESS_LEASH_HITCHES.has(player))
				|| (entity instanceof ArmorStand && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_BREAK_OWNERLESS_ARMOR_STANDS.has(player))
		) {
			player.sendMessage(ChatColor.RED + "Warning: that " + getEntityDescription(entity) + " had no owner.");
		}
	}
	
	public void sendBreakOwnEntity(@SuppressWarnings("unused") Player player, @SuppressWarnings("unused") Entity entity) {
		// No message
	}
	
	public void sendBreakEntityOfOtherPlayer(Player player, Entity entity, PlayerIdentifier owner) {
		if (
				(entity instanceof Painting && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_BREAK_OTHER_PLAYER_PAINTINGS.has(player))
				|| (entity instanceof ItemFrame && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_BREAK_OTHER_PLAYER_ITEM_FRAMES.has(player))
				|| (entity instanceof LeashHitch && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_BREAK_OTHER_PLAYER_LEASH_HITCHES.has(player))
				|| (entity instanceof ArmorStand && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_BREAK_OTHER_PLAYER_ARMOR_STANDS.has(player))
		) {
			player.sendMessage(ChatColor.RED + "Warning: that " + getEntityDescription(entity) + " belonged to " + ChatColor.WHITE + owner.getNameOrUUIDString(false) + ChatColor.RED + ".");
		}
	}
	
	public void sendAttemptBreakEntityOfOtherPlayer(Player player, Entity entity, @SuppressWarnings("unused") PlayerIdentifier owner) {
		player.sendMessage(ChatColor.GRAY + "That " + getEntityDescription(entity) + /*" was placed by *//*" is protected for */" belongs to someone else. You can ask the person to give you permission with " + ChatColor.WHITE + "/trust " + player.getName() + ChatColor.GRAY + ".");
	}
	
	public void sendDamageEntityWithoutOwner(Player player, Entity entity) {
		if (
				(entity instanceof Painting && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_CHANGE_OWNERLESS_PAINTINGS.has(player))
				|| (entity instanceof ItemFrame && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_CHANGE_OWNERLESS_ITEM_FRAMES.has(player))
				|| (entity instanceof LeashHitch && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_CHANGE_OWNERLESS_LEASH_HITCHES.has(player))
				|| (entity instanceof ArmorStand && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_CHANGE_OWNERLESS_ARMOR_STANDS.has(player))
		) {
			player.sendMessage(ChatColor.RED + "Warning: that " + getEntityDescription(entity) + " has no owner.");
		}
	}
	
	public void sendDamageOwnEntity(@SuppressWarnings("unused") Player player, @SuppressWarnings("unused") Entity entity) {
		// No message
	}
	
	public void sendDamageEntityOfOtherPlayer(Player player, Entity entity, PlayerIdentifier owner) {
		if (
				(entity instanceof Painting && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_CHANGE_OTHER_PLAYER_PAINTINGS.has(player))
				|| (entity instanceof ItemFrame && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_CHANGE_OTHER_PLAYER_ITEM_FRAMES.has(player))
				|| (entity instanceof LeashHitch && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_CHANGE_OTHER_PLAYER_LEASH_HITCHES.has(player))
				|| (entity instanceof ArmorStand && MartijnsProtectNonBlockThingsPermission.WARN_WHEN_CHANGE_OTHER_PLAYER_ARMOR_STANDS.has(player))
		) {
			player.sendMessage(ChatColor.RED + "Warning: that " + getEntityDescription(entity) + " belongs to " + ChatColor.WHITE + owner.getNameOrUUIDString(false) + ChatColor.RED + ".");
		}
	}
	
	public void sendAttemptDamageEntityOfOtherPlayer(Player player, Entity entity, PlayerIdentifier owner) {
		sendAttemptBreakEntityOfOtherPlayer(player, entity, owner);
	}
	
	public void sendInteractEntityWithoutOwner(Player player, Entity entity) {
		sendDamageEntityWithoutOwner(player, entity);
	}
	
	public void sendInteractOwnEntity(Player player, Entity entity) {
		sendDamageOwnEntity(player, entity);
	}
	
	public void sendInteractEntityOfOtherPlayer(Player player, Entity entity, PlayerIdentifier owner) {
		sendDamageEntityOfOtherPlayer(player, entity, owner);
	}
	
	public void sendAttemptInteractEntityOfOtherPlayer(Player player, Entity entity, PlayerIdentifier owner) {
		sendAttemptDamageEntityOfOtherPlayer(player, entity, owner);
	}
	
	public void sendPlaceEntity(Player player, Entity entity) {
		//player.sendMessage(ChatColor.GREEN + "Successfully created " + getEntityDescription(hanging) + " protection.");
		//player.sendMessage(ChatColor.GRAY + "Your " + getEntityDescription(hanging) + " cannot be removed by other players.");
		
		// In MC 1.19.2: removed this message - should later make an option to see these always, only once per login, or never
//		player.sendMessage(ChatColor.GRAY + "Created private " + getEntityDescription(entity) + ".");
	}
	
}
