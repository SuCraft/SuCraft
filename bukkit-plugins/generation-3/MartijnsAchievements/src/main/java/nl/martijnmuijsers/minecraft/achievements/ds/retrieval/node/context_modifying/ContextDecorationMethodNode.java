package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.StringTokenizer;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Server;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.generator.structure.Structure;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.Accessors;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEntityTargetPlayerEventAdapter;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEventManager;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerPickupItemEventAdapter;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerPlaceVehicleEventAdapter;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerPostLeashEntityEventAdapter;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLMap;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.minecraft.item.EntityEquipmentState;

@Value@NonFinal
@EqualsAndHashCode(callSuper = false)
public abstract class ContextDecorationMethodNode extends ContextModifyingSingleEncapsulatingRetrievalNode {
	
	@Value
	@RequiredArgsConstructor
	public static class ContextDecorationMethodNodeParameters {
		
		public static final ContextDecorationMethodNodeParameters
		
		STRING_SPLIT_BY_SPACES = new ContextDecorationMethodNodeParameters("splitBySpaces", Optional.of(String.class), Optional.of(List.class), (player, context) -> {
			String contextString = (String) context;
			List<String> splitContext = new ArrayList<>();
			StringTokenizer stringTokenizer = new StringTokenizer(contextString);
			while (stringTokenizer.hasMoreTokens()) {
				splitContext.add(stringTokenizer.nextToken());
			}
			return splitContext;
		}),
		
		STRING_SPLIT_ALPHABETIC_PARTS = new ContextDecorationMethodNodeParameters("splitAlphabeticParts", Optional.of(String.class), Optional.of(List.class), (player, context) -> {
			String contextString = (String) context;
			List<String> splitContext = new ArrayList<>();
			boolean isInAlphabet = false;
			StringBuilder currentStringBuilder = null;
			for (char c : contextString.toCharArray()) {
				boolean isAlphabetChar = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
				if (isInAlphabet) {
					if (isAlphabetChar) {
						currentStringBuilder.append(c);
					} else {
						splitContext.add(currentStringBuilder.toString());
						isInAlphabet = false;
					}
				} else {
					if (isAlphabetChar) {
						currentStringBuilder = new StringBuilder(""+c);
						isInAlphabet = true;
					}
				}
			}
			if (isInAlphabet) {
				splitContext.add(currentStringBuilder.toString());
			}
			return splitContext;
		}),
		
		KEYED_IS_VANILLA = new ContextDecorationMethodNodeParameters("isVanilla", Optional.of(Keyed.class), Optional.of(Boolean.class), (player, context) -> {
			Keyed contextKeyed = (Keyed) context;
			return contextKeyed.getKey().getNamespace().equals(NamespacedKey.MINECRAFT);
		}),
		
		ITEMSTACK_GET_TYPE_OR_AIR = new ContextDecorationMethodNodeParameters("getTypeOrAir", Optional.of(ItemStack.class), Optional.of(Material.class), (player, context) -> {
			ItemStack contextItemStack = (ItemStack) context;
			Material type = (context == null) ? Material.AIR : contextItemStack.getType();
			return type;
		}, Optional.of(true)),
		
		ENTITY_GET_CLOSEST_PLAYER = new ContextDecorationMethodNodeParameters("getClosestPlayer", Optional.of(Entity.class), Optional.of(Player.class), (player, context) -> {
			Entity contextEntity = (Entity) context;
			Player closestPlayer = null;
			double closestPlayerDistance = 0;
			for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
				if (onlinePlayer.getWorld().equals(contextEntity.getWorld())) {
					double distance = onlinePlayer.getLocation().distanceSquared(contextEntity.getLocation());
					if (closestPlayer == null || distance < closestPlayerDistance) {
						closestPlayer = onlinePlayer;
						closestPlayerDistance = distance;
					}
				}
			}
			return closestPlayer;
		}),
		
		LOCATION_GET_DISTANCE_TO_PLAYER = new ContextDecorationMethodNodeParameters("getDistanceToMe", Optional.of(Location.class), Optional.of(Double.class), (player, context) -> {
			if (player == null) {
				return null;
			}
			Location contextLocation = (Location) context;
			if (!contextLocation.getWorld().equals(player.getWorld())) {
				return null;
			}
			//System.out.println("Returning distance to " + player.getName() + " of " + contextLocation.distance(player.getLocation()));
			return contextLocation.distance(player.getLocation());
		}),
		
		SERVER_GET_ADVANCEMENTS = new ContextDecorationMethodNodeParameters("getAdvancements", Optional.of(Server.class), Optional.of(List.class), (player, context) -> {
			//System.out.println("SERVER_GET_ADVANCEMENTS");
			Server contextServer = (Server) context;
			List<Advancement> advancements = new ArrayList<>();
			Iterator<Advancement> advancementIterator = contextServer.advancementIterator();
			while (advancementIterator.hasNext()) {
				advancements.add(advancementIterator.next());
				//System.out.println("Found advancement " + advancements.size() + ": " + advancements.get(advancements.size()-1).getKey());
			}
			return advancements;
		}),
		
		SERVER_GET_VANILLA_ADVANCEMENTS = new ContextDecorationMethodNodeParameters("getVanillaAdvancements", Optional.of(Server.class), Optional.of(List.class), (player, context) -> {
			//System.out.println("SERVER_GET_VANILLA_ADVANCEMENTS");
			Server contextServer = (Server) context;
			@SuppressWarnings("unchecked")
			List<Advancement> advancements = (List<Advancement>) SERVER_GET_ADVANCEMENTS.getSimpleDecorationMethod().apply(player, contextServer);
			Predicate<Advancement> isAdvancementVanilla = advancement -> (boolean) KEYED_IS_VANILLA.getSimpleDecorationMethod().apply(player, advancement);
			return advancements.stream().filter(isAdvancementVanilla).collect(Collectors.toList());
		}),
		
		PLAYER_GET_ADVANCEMENT_PROGRESSES = new ContextDecorationMethodNodeParameters("getAdvancementProgresses", Optional.of(Player.class), Optional.of(List.class), (player, context) -> {
			Player contextPlayer = (Player) context;
			@SuppressWarnings("unchecked")
			List<Advancement> advancements = (List<Advancement>) SERVER_GET_ADVANCEMENTS.getSimpleDecorationMethod().apply(player, contextPlayer.getServer());
			return advancements.stream().map(contextPlayer::getAdvancementProgress).collect(Collectors.toList());
		}),
		
		PLAYER_GET_DONE_ADVANCEMENTS = new ContextDecorationMethodNodeParameters("getDoneAdvancements", Optional.of(Player.class), Optional.of(List.class), (player, context) -> {
			Player contextPlayer = (Player) context;
			@SuppressWarnings("unchecked")
			List<AdvancementProgress> advancementProgresses = (List<AdvancementProgress>) PLAYER_GET_ADVANCEMENT_PROGRESSES.getSimpleDecorationMethod().apply(player, contextPlayer);
			return advancementProgresses.stream().filter(AdvancementProgress::isDone).map(AdvancementProgress::getAdvancement).collect(Collectors.toList());
		}),
		
		PLAYER_GET_DONE_VANILLA_ADVANCEMENTS = new ContextDecorationMethodNodeParameters("getDoneVanillaAdvancements", Optional.of(Player.class), Optional.of(List.class), (player, context) -> {
			Player contextPlayer = (Player) context;
			@SuppressWarnings("unchecked")
			List<Advancement> doneAdvancements = (List<Advancement>) PLAYER_GET_DONE_ADVANCEMENTS.getSimpleDecorationMethod().apply(player, contextPlayer);
			Predicate<Advancement> isAdvancementVanilla = advancement -> (boolean) KEYED_IS_VANILLA.getSimpleDecorationMethod().apply(player, advancement);
			return doneAdvancements.stream().filter(isAdvancementVanilla).collect(Collectors.toList());
		}),
		
		PLAYER_GET_TARGETING_ENTITIES = new ContextDecorationMethodNodeParameters("getTargetingEntities", Optional.of(Player.class), Optional.of(List.class), (player, context) -> {
			Player contextPlayer = (Player) context;
			return CustomEventManager.instance().getGenerator(CustomEntityTargetPlayerEventAdapter.class).getTargetingEntities(contextPlayer);
		}),
		
		PLAYER_GET_LEASHED_ENTITIES = new ContextDecorationMethodNodeParameters("getLeashedEntities", Optional.of(Player.class), Optional.of(List.class), (player, context) -> {
			Player contextPlayer = (Player) context;
			return CustomEventManager.instance().getGenerator(CustomPlayerPostLeashEntityEventAdapter.class).getLeashedEntities(contextPlayer);
		}),
		
		UUID_GET_PLAYER = new ContextDecorationMethodNodeParameters("getPlayer", Optional.of(UUID.class), Optional.of(Player.class), (player, context) -> {
			UUID contextUUID = (UUID) context;
			return Bukkit.getPlayer(contextUUID);
		}),
		
		UUID_GET_ENTITY = new ContextDecorationMethodNodeParameters("getEntity", Optional.of(UUID.class), Optional.of(Entity.class), (player, context) -> {
			UUID contextUUID = (UUID) context;
			return Bukkit.getEntity(contextUUID);
		}),
		
		LIVING_ENTITY_GET_LEASH_HOLDER_OR_NULL = new ContextDecorationMethodNodeParameters("getLeashHolderOrNull", Optional.of(LivingEntity.class), Optional.of(Entity.class), (player, context) -> {
			LivingEntity contextEntity = (LivingEntity) context;
			try {
				return contextEntity.getLeashHolder();
			} catch (@SuppressWarnings("unused") IllegalStateException e) {
				return null;
			}
		}),
		
		OBJECT_IS_NULL = new ContextDecorationMethodNodeParameters("isNull", Optional.of(Object.class), Optional.of(Boolean.class), (player, context) -> {
			return context == null;
		}),
		
		OPTIONAL_OR_ELSE_NULL = new ContextDecorationMethodNodeParameters("isNull", Optional.of(Optional.class), Optional.of(Object.class), (player, context) -> {
			Optional<?> contextOptional = (Optional<?>) context;
			return contextOptional.orElse(null);
		}),
		
		VEHICLE_GET_PLACER = new ContextDecorationMethodNodeParameters("getPlacer", Optional.of(Entity.class), Optional.of(Player.class), (player, context) -> {
			Entity contextEntity = (Entity) context;
			return CustomEventManager.instance().getGenerator(CustomPlayerPlaceVehicleEventAdapter.class).getVehiclePlacer(contextEntity);
		}),
		
		LIVING_ENTITY_GET_LAST_PICKED_UP_ITEM = new ContextDecorationMethodNodeParameters("getLastPickedUpItem", Optional.of(LivingEntity.class), Optional.of(ItemStack.class), (player, context) -> {
			LivingEntity contextEntity = (LivingEntity) context;
			return CustomEventManager.instance().getGenerator(CustomPlayerPickupItemEventAdapter.class).getLivingEntityLastPickedUpItem(contextEntity);
		}),
		
		BLOCK_GET_ORTHOGONAL_NEIGHBORS = new ContextDecorationMethodNodeParameters("getOrthogonalNeighbors", Optional.of(Block.class), Optional.of(List.class), (player, context) -> {
			Block contextBlock = (Block) context;
			return Arrays.stream(new BlockFace[] {BlockFace.UP, BlockFace.DOWN, BlockFace.EAST, BlockFace.NORTH, BlockFace.WEST, BlockFace.SOUTH}).map(contextBlock::getRelative).collect(Collectors.toList());
		}),
		
		ENTITY_EQUIPMENT_GET_STATE = new ContextDecorationMethodNodeParameters("getState", Optional.of(EntityEquipment.class), Optional.of(EntityEquipmentState.class), (player, context) -> {
			EntityEquipment entityEquipmentContext = (EntityEquipment) context;
			return new EntityEquipmentState(entityEquipmentContext);
		}),
		
		PLAYER_INVENTORY_GET_EQUIPMENT_STATE = new ContextDecorationMethodNodeParameters("getEquipmentState", Optional.of(PlayerInventory.class), Optional.of(EntityEquipmentState.class), (player, context) -> {
			PlayerInventory playerInventoryContext = (PlayerInventory) context;
			return new EntityEquipmentState(playerInventoryContext);
		}),
		
		STRUCTURE_GET_NAME = new ContextDecorationMethodNodeParameters("getName", Optional.of(Structure.class), Optional.of(String.class), (player, context) -> {
			return ((Structure) context).getKey().getKey();
		});
		
		public ContextDecorationMethodNodeParameters(String name, Optional<Class<?>> expectedType, Optional<Class<?>> knownOutputType, BiFunction<Player, Object, Object> simpleDecorationMethod) {
			this(name, expectedType, knownOutputType, simpleDecorationMethod, Optional.empty());
		}
		
		private String name;
		private Optional<Class<?>> expectedType;
		private Optional<Class<?>> knownOutputType;
		private BiFunction<Player, Object, Object> simpleDecorationMethod;
		@Accessors(fluent = true)
		private Optional<Boolean> allowNull;
		
		private static ContextDecorationMethodNodeParameters[] values = null;
		public static ContextDecorationMethodNodeParameters[] values() {
			if (ContextDecorationMethodNodeParameters.values == null) {
				List<ContextDecorationMethodNodeParameters> valueList = new ArrayList<>();
				try {
					for (Field field : ContextDecorationMethodNodeParameters.class.getDeclaredFields()) {
						field.setAccessible(true);
						if (Modifier.isStatic(field.getModifiers())) {
							Object value = field.get(null);
							if (value instanceof ContextDecorationMethodNodeParameters) {
								valueList.add((ContextDecorationMethodNodeParameters) value);
							}
					    }
					}
				} catch (Exception e) {
					throw new IllegalStateException("Failed to read values of ContextDecorationMethodNodeParameters", e);
				}
				ContextDecorationMethodNodeParameters.values = valueList.toArray(ContextDecorationMethodNodeParameters[]::new);
			}
			return values;
		}
		
	}
	
	public ContextDecorationMethodNode(RetrievalNode innerNode, Optional<Class<?>> expectedType) {
		super(innerNode);
		this.expectedType = expectedType;
	}
	
	Optional<Class<?>> expectedType;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		//System.out.println("Applying decoration with expected '" + expectedType + "' to '" + context + "' (" + (context != null ? context.getClass().getName() : "null") + ")");
		if (expectedType.isPresent()) {
			if (!expectedType.get().isInstance(context)) {
				if (!allowNull() || (context != null)) {
					return Optional.empty();
				}
			}
		}
		/*if (getSetOfPotentiallyRelevantPlayers) {
			return Optional.of(Collections.emptySet());
		}*/
		Object newContext = applyDecorationMethodToContext(player, context, getSetOfPotentiallyRelevantPlayers);
		return innerNode.get(player, newContext, getSetOfPotentiallyRelevantPlayers);
	}
	
	public abstract Object applyDecorationMethodToContext(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers);
	
	public boolean allowNull() {
		return false;
	}
	
	public static ContextDecorationMethodNode parse(YAMLMap outerYAMLMap, Optional<Class<?>> knownContextType, ContextDecorationMethodNodeParameters parameters) throws ParseException {
		YAMLNode innerYAMLNode = outerYAMLMap.getFirstEntryValue();
		RetrievalParser.warnIfMismatchingContextType(parameters.getName(), knownContextType, parameters.getExpectedType(), outerYAMLMap);
		RetrievalNode innerNode = RetrievalParser.instance().parse(innerYAMLNode, parameters.getKnownOutputType());
		return new ContextDecorationMethodNode(innerNode, parameters.getExpectedType()) {
			
			@Override
			public Object applyDecorationMethodToContext(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
				return parameters.getSimpleDecorationMethod().apply(player, context);
			}
			
			@Override
			public String getFormattedStringName() {
				return ".'" + parameters.getName() + "'";
			}
			
			@Override
			public boolean allowNull() {
				if (parameters.allowNull().isPresent()) {
					return parameters.allowNull().get();
				}
				return super.allowNull();
			}
			
		};
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
