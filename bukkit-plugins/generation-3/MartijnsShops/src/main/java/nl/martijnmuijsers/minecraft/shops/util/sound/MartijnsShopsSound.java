package nl.martijnmuijsers.minecraft.shops.util.sound;

import java.util.Collections;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MartijnsShopsSound {
	
	CREATE_OFFER_WITH_LINKED_SHOP(Sound.BLOCK_NOTE_BLOCK_BELL),
	CREATE_OFFER_REMOTELY(Sound.BLOCK_NOTE_BLOCK_BELL),
	LINK,//TODO choose sounds
	UNLINK(Sound.BLOCK_LANTERN_BREAK),
	UNLINK_ALL_VIA_LINKED_SHOP(Sound.BLOCK_LANTERN_BREAK),
	UNLINK_ALL_REMOTELY(Sound.BLOCK_LANTERN_BREAK),
	REMOVE_VIA_LINKED_SHOP(Sound.BLOCK_BONE_BLOCK_PLACE),
	REMOVE_REMOTELY(Sound.BLOCK_BONE_BLOCK_PLACE),
	UPDATE_VIA_LINKED_SHOP,//TODO choose sounds
	UPDATE_REMOTELY,//TODO choose sounds
	// Not implemented because not deemed needed
	//OFFER_MANAGE_CHANGE_AMOUNT(Sound.BLOCK_NOTE_BLOCK_HAT),
	// Not implemented because not deemed needed
	//OFFER_MANAGE_CHANGE_PRICE,
	OPEN_COLLECTION_BOX(Sound.BLOCK_CHEST_OPEN),
	// Not implemented because not deemed needed
	//CLOSE_COLLECTION_BOX,
	COLLECT_MONEY(Sound.BLOCK_CHAIN_PLACE),
	COLLECT_ITEMS(Sound.BLOCK_SNOW_PLACE),
	OPEN_USE_LINKED_SHOP,//TODO choose sounds
	CLOSE_USE_LINKED_SHOP,//TODO choose sounds
	OPEN_MANAGE_LINKED_SHOP,//TODO choose sounds
	// Not implemented because not deemed needed
	//CLOSE_MANAGE_LINKED_SHOP,
	USE_BUY_ONE(Sound.BLOCK_GILDED_BLACKSTONE_PLACE),
	USE_BUY_MULTIPLE(List.of(new SoundPlayDefinition(Sound.BLOCK_GILDED_BLACKSTONE_PLACE), new SoundPlayDefinition(Sound.BLOCK_GILDED_BLACKSTONE_PLACE, 3))),
	USE_SELL_ONE(Sound.BLOCK_NOTE_BLOCK_XYLOPHONE),
	USE_SELL_MULTIPLE(List.of(new SoundPlayDefinition(Sound.BLOCK_NOTE_BLOCK_XYLOPHONE), new SoundPlayDefinition(Sound.BLOCK_NOTE_BLOCK_XYLOPHONE, 3)));
	
	private MartijnsShopsSound() {
		this(Collections.emptyList());
	}
	
	private MartijnsShopsSound(Sound sound) {
		this(List.of(new SoundPlayDefinition(sound)));
	}
	
	private MartijnsShopsSound(Sound sound, SoundCategory soundCategory) {
		this(List.of(new SoundPlayDefinition(sound, soundCategory)));
	}
	
	@Getter
	private final List<SoundPlayDefinition> soundPlayDefinitions;
	
	public void play(Player player, Block block) {
		soundPlayDefinitions.forEach(definition -> definition.playAfterDelay(player, block));
	}
	
	public void play(Player player, Location location) {
		soundPlayDefinitions.forEach(definition -> definition.playAfterDelay(player, location));
	}
	
	public void play(Player player) {
		soundPlayDefinitions.forEach(definition -> definition.playAfterDelay(player));
	}
	
}
