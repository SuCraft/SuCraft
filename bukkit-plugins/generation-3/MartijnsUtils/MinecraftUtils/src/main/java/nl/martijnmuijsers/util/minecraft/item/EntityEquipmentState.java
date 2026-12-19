package nl.martijnmuijsers.util.minecraft.item;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Material;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.Getter;
import lombok.Value;
import lombok.With;

@Value
public class EntityEquipmentState {
	
	public EntityEquipmentState(PlayerInventory inventory) {
		this(
				ItemUtils.getFirstNonEmpty(inventory.getHelmet(), inventory.getItem(EquipmentSlot.HEAD)),
				ItemUtils.getFirstNonEmpty(inventory.getChestplate(), inventory.getItem(EquipmentSlot.CHEST)),
				ItemUtils.getFirstNonEmpty(inventory.getLeggings(), inventory.getItem(EquipmentSlot.LEGS)),
				ItemUtils.getFirstNonEmpty(inventory.getBoots(), inventory.getItem(EquipmentSlot.FEET)),
				ItemUtils.getFirstNonEmpty(inventory.getItemInMainHand(), inventory.getItem(EquipmentSlot.HAND)),
				ItemUtils.getFirstNonEmpty(inventory.getItemInOffHand(), inventory.getItem(EquipmentSlot.OFF_HAND))
		);
	} 
	
	public EntityEquipmentState(EntityEquipment equipment) {
		this(
				ItemUtils.getFirstNonEmpty(equipment.getHelmet(), equipment.getItem(EquipmentSlot.HEAD)),
				ItemUtils.getFirstNonEmpty(equipment.getChestplate(), equipment.getItem(EquipmentSlot.CHEST)),
				ItemUtils.getFirstNonEmpty(equipment.getLeggings(), equipment.getItem(EquipmentSlot.LEGS)),
				ItemUtils.getFirstNonEmpty(equipment.getBoots(), equipment.getItem(EquipmentSlot.FEET)),
				ItemUtils.getFirstNonEmpty(equipment.getItemInMainHand(), equipment.getItem(EquipmentSlot.HAND)),
				ItemUtils.getFirstNonEmpty(equipment.getItemInOffHand(), equipment.getItem(EquipmentSlot.OFF_HAND))
		);
	}
	
	public EntityEquipmentState(ItemStack helmet, ItemStack chestplate, ItemStack leggings, ItemStack boots, ItemStack mainHand, ItemStack offHand) {
		this.helmet = helmet == null ? null : helmet.clone();
		this.chestplate = chestplate == null ? null : chestplate.clone();
		this.leggings = leggings == null ? null : leggings.clone();
		this.boots = boots == null ? null : boots.clone();
		this.mainHand = mainHand.clone();
		this.offHand = offHand.clone();
	}
	
	@With@Getter(onMethod=@__({@Nullable}))
	ItemStack helmet, chestplate, leggings, boots;
	
	@With@Getter(onMethod=@__({@NotNull}))
	ItemStack mainHand, offHand;
	
	public @NotNull List<ItemStack> getNonAirNonNullItemStacks() {
		return Arrays.stream(new ItemStack[] {helmet, chestplate, leggings, boots, mainHand, offHand}).filter(itemStack -> itemStack != null && !itemStack.getType().isAir()).collect(Collectors.toList());
	}
	
	public static EntityEquipmentState createEmpty() {
		return new EntityEquipmentState(new ItemStack(Material.AIR, 0), new ItemStack(Material.AIR, 0), new ItemStack(Material.AIR, 0), new ItemStack(Material.AIR, 0), new ItemStack(Material.AIR, 0), new ItemStack(Material.AIR, 0));
	}
	
}