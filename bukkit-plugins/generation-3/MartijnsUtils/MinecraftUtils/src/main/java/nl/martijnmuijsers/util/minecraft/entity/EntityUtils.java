package nl.martijnmuijsers.util.minecraft.entity;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.sucraft.common.entity.EntityDescriptionExtensionsKt;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.item.ItemUtils;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;
import nl.martijnmuijsers.util.minecraft.world.WorldUtils;

@UtilityClass
public class EntityUtils {
	
	public static final double maxDistanceToTNTToBeSeenAsPotentialSource = 30;
	
	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	public @NotNull Optional<Player> getClosestPlayer(@NotNull Entity entity) {
		return WorldUtils.getClosestPlayer(entity.getLocation());
	}
	
	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	public @NotNull Optional<Player> getClosestPlayer(@NotNull Entity entity, @Nullable Predicate<Player> predicate) {
		return WorldUtils.getClosestPlayer(entity.getLocation(), predicate);
	}
	
	/**
	 * @return the most likely source of the TNT (if any) and whether that source is certain
	 */
	public @NotNull Optional<Pair<Entity, Boolean>> getMostLikelyTNTSource(TNTPrimed tnt) {
		Entity directSource = tnt.getSource();
		if (directSource != null) {
			return Optional.of(new Pair<>(directSource, true));
		}
		Optional<Player> optionalClosestPlayer = getClosestPlayer(tnt);
		if (optionalClosestPlayer.isPresent()) {
			Player closestPlayer = optionalClosestPlayer.get();
			if (closestPlayer.getLocation().distance(tnt.getLocation()) <= maxDistanceToTNTToBeSeenAsPotentialSource) {
				return Optional.of(new Pair<>(closestPlayer, false));
			}
		}
		return Optional.empty();
	}
	
	public String getPrintableItemEntityDescription(Item item) {
		StringBuilder builder = new StringBuilder("");
		builder.append("Entity{");
		builder.append(item.getType().name());
		builder.append(' ');
		if (!item.isValid()) {
			builder.append("(NOT VALID!)");
			builder.append(' ');
		}
		builder.append("{" + item.getUniqueId() + "}");
		builder.append(' ');
		builder.append("at " + LocationCoordinates.getByLocation(item.getLocation()));
		builder.append(' ');
		builder.append("(item: " + ItemUtils.getAmountAndTypeAndFullNBTString(item.getItemStack()) + ")");
		String throwerString = "<unknown>";
		@Nullable UUID throwerUUID = item.getThrower();
		if (throwerUUID != null) {
			Optional<PlayerIdentifier> optionalPlayerIdentifier = PlayerIdentifier.getByUUID(throwerUUID, true);
			if (optionalPlayerIdentifier.isPresent()) {
				throwerString = "player " + optionalPlayerIdentifier.get().getNameOrUUIDString(false);
			} else {
				@Nullable Entity entity = Bukkit.getEntity(throwerUUID);
				if (entity != null) {
					throwerString = "entity " + EntityUtils.getPrintableEntityDescription(entity, true);
				} else {
					throwerString = "some entity with UUID '" + throwerUUID + "'";
				}
			}
		}
		builder.append(' ');
		builder.append("(dropped by " + throwerString + ")");
		builder.append('}');
		return builder.toString(); 
	}
	
	public String getShortPrintableEntityDescription(Entity entity) {
		/**
		 * Deferred to new code
		 */
		return EntityDescriptionExtensionsKt.getShortDescription(entity);
//		StringBuilder builder = new StringBuilder("");
//		if (entity instanceof Player) {
//			builder.append("Player{");
//			builder.append(((Player) entity).getName());
//		} else {
//			builder.append("Entity{");
//			builder.append(entity.getType().name());
//		}
//		builder.append(' ');
//		if (!entity.isValid()) {
//			builder.append("(NOT VALID!)");
//			builder.append(' ');
//		}
//		builder.append("{" + entity.getUniqueId() + "}");
//		builder.append(' ');
//		builder.append("at " + LocationCoordinates.getByLocation(entity.getLocation()));
//		builder.append('}');
//		return builder.toString(); 
	}
	
	public String getPrintableEntityDescription(Entity entity) {
		return getPrintableEntityDescription(entity, false);
	}
	
	public String getPrintableEntityDescription(Entity entity, boolean doNotPrintOtherEntities) {
		/**
		 * Deferred to new code
		 */
		return EntityDescriptionExtensionsKt.getLongDescription(entity, doNotPrintOtherEntities);
//		StringBuilder builder = new StringBuilder("");
//		if (entity instanceof Player) {
//			builder.append("Player{");
//			builder.append(((Player) entity).getName());
//		} else {
//			builder.append("Entity{");
//			builder.append(entity.getType().name());
//		}
//		builder.append(' ');
//		if (!entity.isValid()) {
//			builder.append("(NOT VALID!)");
//			builder.append(' ');
//		}
//		if (entity.isDead()) {
//			builder.append("(DEAD!)");
//			builder.append(' ');
//		}
//		builder.append("{" + entity.getUniqueId() + "}");
//		builder.append(' ');
//		builder.append("at " + LocationCoordinates.getByLocation(entity.getLocation()));
//		builder.append(' ');
//		if (entity.isInvulnerable()) {
//			builder.append("(INVULNERABLE)");
//			builder.append(' ');
//		}
//		if (!(entity instanceof Player)) {
//			if (entity.getCustomName() != null) {
//				builder.append("(custom name: '" + entity.getCustomName() + "')");
//				builder.append(' ');
//			}/* else {
//				builder.append("(no custom name)");
//			}*/
//		}
//		if (entity instanceof ArmorStand) {
//			ArmorStand armorStand = (ArmorStand) entity;
//			builder.append("(equipment: " + Optional.ofNullable(armorStand.getEquipment()).map(Object::toString).orElse("<no equipment>") + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof AbstractArrow) {
//			AbstractArrow arrow = (AbstractArrow) entity;
//			builder.append("(item: " + ItemUtils.getAmountAndTypeAndFullNBTString(arrow.getItemStack()) + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Boat) {
//			Boat boat = (Boat) entity;
//			builder.append("(wood type: " + boat.getWoodType() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Cat) {
//			Cat cat = (Cat) entity;
//			builder.append("(type: " + cat.getCatType() + ", collar color: " + cat.getCollarColor() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Creeper) {
//			Creeper creeper = (Creeper) entity;
//			builder.append("(powered: " + creeper.isPowered() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Fox) {
//			Fox fox = (Fox) entity;
//			builder.append("(type: " + fox.getFoxType() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Horse) {
//			Horse horse = (Horse) entity;
//			builder.append("(color: " + horse.getColor() + ", style: " + horse.getStyle() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Item) {
//			Item item = (Item) entity;
//			builder.append("(item: " + ItemUtils.getAmountAndTypeAndFullNBTString(item.getItemStack()) + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof ItemFrame) {
//			ItemFrame itemFrame = (ItemFrame) entity;
//			builder.append("(item: " + ItemUtils.getAmountAndTypeAndFullNBTString(itemFrame.getItem()) + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Llama) {
//			Llama llama = (Llama) entity;
//			builder.append("(color: " + llama.getColor() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof MushroomCow) {
//			MushroomCow mooshroom = (MushroomCow) entity;
//			builder.append("(variant: " + mooshroom.getVariant() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Ocelot) {
//			Ocelot ocelot = (Ocelot) entity;
//			builder.append("(type: " + ocelot.getCatType() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Panda) {
//			Panda panda = (Panda) entity;
//			builder.append("(main gene: " + panda.getMainGene() + ", hidden gene: " + panda.getHiddenGene() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Parrot) {
//			Parrot parrot = (Parrot) entity;
//			builder.append("(variant: " + parrot.getVariant() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Projectile) {
//			Projectile projectile = (Projectile) entity;
//			builder.append("(shooter: " + Optional.ofNullable(projectile.getShooter()).map(shooter -> {
//				if (shooter instanceof Entity) {
//					Entity shooterEntity = (Entity) shooter;
//					return doNotPrintOtherEntities ? getShortPrintableEntityDescription(shooterEntity) : getPrintableEntityDescription(shooterEntity, true);
//				} else if (shooter instanceof BlockProjectileSource) {
//					BlockProjectileSource shooterBlock = (BlockProjectileSource) shooter;
//					return "block of type " + shooterBlock.getBlock().getType();
//				}
//				return "<shooter that is not an entity or block>";
//			}).orElse("<no shooter>") + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Rabbit) {
//			Rabbit rabbit = (Rabbit) entity;
//			builder.append("(type: " + rabbit.getType() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Sheep) {
//			Sheep sheep = (Sheep) entity;
//			builder.append("(color: " + Optional.ofNullable(sheep.getColor()).map(Object::toString).orElse("<no color>") + ", sheared: " + sheep.isSheared() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Slime) {
//			Slime slime = (Slime) entity;
//			builder.append("(size: " + slime.getSize() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Steerable) {
//			Steerable steerable = (Steerable) entity;
//			builder.append("(saddled: " + steerable.hasSaddle() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof ThrownPotion) {
//			ThrownPotion thrownPotion = (ThrownPotion) entity;
//			builder.append("(item: " + ItemUtils.getAmountAndTypeAndFullNBTString(thrownPotion.getItem()) + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof TNTPrimed) {
//			TNTPrimed tnt = (TNTPrimed) entity;
//			builder.append("(source: " + Optional.ofNullable(tnt.getSource()).map(source -> doNotPrintOtherEntities ? getShortPrintableEntityDescription(source) : getPrintableEntityDescription(source, true)).orElse("<no source>") + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof TropicalFish) {
//			TropicalFish tropicalFish = (TropicalFish) entity;
//			builder.append("(body color: " + tropicalFish.getPatternColor() + ", pattern: " + tropicalFish.getPattern() + ", pattern color: " + tropicalFish.getBodyColor() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Villager) {
//			Villager villager = (Villager) entity;
//			builder.append("(profession: " + villager.getProfession() + ", type: " + villager.getVillagerType() + ", level: " + villager.getVillagerLevel() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof Wolf) {
//			Wolf wolf = (Wolf) entity;
//			builder.append("(angry: " + wolf.isAngry() + ", collar color: " + wolf.getCollarColor() + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof ZombieVillager) {
//			ZombieVillager zombieVillager = (ZombieVillager) entity;
//			builder.append("(profession: " + zombieVillager.getVillagerProfession() + ", type: " + zombieVillager.getVillagerType() + ")");
//			builder.append(' ');
//		}
//		if (entity.isInsideVehicle()) {
//			builder.append("(vehicle: " + entity.getVehicle().getType() + " {" + entity.getVehicle().getUniqueId() + "})");
//			builder.append(' ');
//		}
//		if (!entity.getPassengers().isEmpty()) {
//			builder.append("(passengers: " + entity.getPassengers().stream().map(passenger -> doNotPrintOtherEntities ? getShortPrintableEntityDescription(passenger) : getPrintableEntityDescription(passenger, true)).collect(Collectors.toList()) + ")");
//			builder.append(' ');
//		}
//		if (entity instanceof LivingEntity) {
//			LivingEntity livingEntity = (LivingEntity) entity;
//			if (livingEntity.isLeashed()) {
//				builder.append("(leash holder: " + (doNotPrintOtherEntities ? getShortPrintableEntityDescription(livingEntity.getLeashHolder()) : getPrintableEntityDescription(livingEntity.getLeashHolder(), true)) + ")");
//				builder.append(' ');
//			}
//		}
//		Optional<PlayerIdentifier> nonBlockThingOwner = StoredInformationManager.instance().getGeneralOwner(entity);
//		if (nonBlockThingOwner.isPresent()) {
//			builder.append("(non-block thing owner: " + nonBlockThingOwner.get().getNameOrUUIDString(false) + ")");
//			builder.append(' ');
//		}
//		if (builder.charAt(builder.length()-1) == ' ') {
//			builder.setCharAt(builder.length()-1, '}');
//		} else {
//			builder.append('}');
//		}
//		return builder.toString(); 
	}
	
	public void resetAge(Entity entity) {
		entity.setTicksLived(1);
	}
	
}
