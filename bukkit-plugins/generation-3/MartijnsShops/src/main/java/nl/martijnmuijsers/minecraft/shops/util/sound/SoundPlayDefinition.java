package nl.martijnmuijsers.minecraft.shops.util.sound;

import java.util.Optional;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import nl.martijnmuijsers.minecraft.shops.util.bukkit.MartijnsShopsSchedulerUtils;

@Value
@RequiredArgsConstructor
public class SoundPlayDefinition {
	
	private static final boolean isSoundOn = false;
	
	private static final Optional<SoundCategory> defaultSoundCategory = Optional.empty();
	private static final float defaultVolume = 3;
	private static final float defaultPitch = 1;
	private static final long defaultTickDelay = 0;
	
	public SoundPlayDefinition(Sound sound, SoundCategory soundCategory) {
		this(sound, soundCategory, defaultVolume, defaultPitch);
	}
	
	public SoundPlayDefinition(Sound sound) {
		this(sound, defaultVolume, defaultPitch);
	}
	
	public SoundPlayDefinition(Sound sound, SoundCategory soundCategory, long tickDelay) {
		this(sound, soundCategory, defaultVolume, defaultPitch, tickDelay);
	}
	
	public SoundPlayDefinition(Sound sound, long tickDelay) {
		this(sound, defaultVolume, defaultPitch, tickDelay);
	}
	
	public SoundPlayDefinition(Sound sound, SoundCategory soundCategory, float volume, float pitch) {
		this(sound, soundCategory, volume, pitch, defaultTickDelay);
	}
	
	public SoundPlayDefinition(Sound sound, float volume, float pitch) {
		this(sound, volume, pitch, defaultTickDelay);
	}
	
	public SoundPlayDefinition(Sound sound, SoundCategory soundCategory, float volume, float pitch, long tickDelay) {
		this(sound, Optional.of(soundCategory), volume, pitch, tickDelay);
	}
	
	public SoundPlayDefinition(Sound sound, float volume, float pitch, long tickDelay) {
		this(sound, defaultSoundCategory, volume, pitch, tickDelay);
	}
	
	private final Sound sound;
	private final Optional<SoundCategory> soundCategory;
	private final float volume;
	private final float pitch;
	private final long tickDelay;
	
	public void playAfterDelay(Player player) {
		playAfterDelay(player, player.getLocation());
	}
	
	public void playAfterDelay(Player player, Block block) {
		playAfterDelay(player, block.getLocation().add(0.5, 0.5, 0.5));
	}
	
	public void playAfterDelay(Player player, Location location) {
		if (!isSoundOn) {
			return;
		}
		if (tickDelay == 0) {
			playNow(player, location);
			return;
		}
		MartijnsShopsSchedulerUtils.runLaterForPlayerIfStillOnline(player, onlinePlayer -> {
			playNow(onlinePlayer, location);
		}, tickDelay);
	}
	
	public void playNow(Player player, Location location) {
		if (!isSoundOn) {
			return;
		}
		if (soundCategory.isPresent()) {
			player.playSound(location, sound, soundCategory.get(), volume, pitch);
		} else {
			player.playSound(location, sound, volume, pitch);
		}
	}
	
}
