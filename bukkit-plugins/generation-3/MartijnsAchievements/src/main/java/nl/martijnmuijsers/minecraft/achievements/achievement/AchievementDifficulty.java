package nl.martijnmuijsers.minecraft.achievements.achievement;

import java.awt.Color;
import java.util.Optional;
import java.util.function.Supplier;
import com.fren_gor.ultimateAdvancementAPI.advancement.display.AdvancementFrameType;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.FireworkEffect;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public enum AchievementDifficulty {

	PEASY("Peasy", Material.LIGHT_BLUE_DYE, ChatColor.DARK_AQUA, ChatColor.AQUA, AdvancementFrameType.TASK, new Supplier<AchievementCompletionFireworks[]>() {

		@Override
		public AchievementCompletionFireworks[] get() {
			FireworkEffect whiteTwinkleStar = FireworkEffect.builder()
					.withColor(DyeColor.WHITE.getColor())
					.with(Type.STAR)
					.withFlicker()
					.build();
			FireworkEffect lightBlueTwinkleStar = FireworkEffect.builder()
					.withColor(DyeColor.LIGHT_BLUE.getColor())
					.with(Type.STAR)
					.withFlicker()
					.build();
			FireworkEffect[] peasyEffects = new FireworkEffect[] {
					whiteTwinkleStar, whiteTwinkleStar, whiteTwinkleStar, lightBlueTwinkleStar, lightBlueTwinkleStar, lightBlueTwinkleStar
			};
			return new AchievementCompletionFireworks[] {
					new AchievementCompletionFireworks(1, 0, peasyEffects, 2),
					new AchievementCompletionFireworks(1, 8, peasyEffects, 2)
			};
		}

	}.get()),
	EASY("Easy", Material.LIME_DYE, ChatColor.DARK_GREEN, ChatColor.GREEN, AdvancementFrameType.TASK, new Supplier<AchievementCompletionFireworks[]>() {

		@Override
		public AchievementCompletionFireworks[] get() {
			FireworkEffect whiteTwinkleStar = FireworkEffect.builder()
					.withColor(DyeColor.WHITE.getColor())
					.with(Type.STAR)
					.withFlicker()
					.build();
			FireworkEffect limeTwinkleStar = FireworkEffect.builder()
					.withColor(DyeColor.LIME.getColor())
					.with(Type.STAR)
					.withFlicker()
					.build();
			FireworkEffect greenTwinkleStar = FireworkEffect.builder()
					.withColor(DyeColor.GREEN.getColor())
					.with(Type.STAR)
					.withFlicker()
					.build();
			FireworkEffect[] whiteAndLimeEffects = new FireworkEffect[] {
					whiteTwinkleStar, whiteTwinkleStar, whiteTwinkleStar, limeTwinkleStar, limeTwinkleStar, limeTwinkleStar
			};
			FireworkEffect[] whiteAndGreenEffects = new FireworkEffect[] {
					whiteTwinkleStar, whiteTwinkleStar, whiteTwinkleStar, greenTwinkleStar, greenTwinkleStar, greenTwinkleStar
			};
			FireworkEffect[] limeAndGreenEffects = new FireworkEffect[] {
					limeTwinkleStar, limeTwinkleStar, limeTwinkleStar, greenTwinkleStar, greenTwinkleStar, greenTwinkleStar
			};
			return new AchievementCompletionFireworks[] {
					new AchievementCompletionFireworks(1, 0, whiteAndLimeEffects, 2),
					new AchievementCompletionFireworks(1, 6, whiteAndGreenEffects, 2),
					new AchievementCompletionFireworks(1, 12, limeAndGreenEffects, 2)
			};
		}

	}.get()),
	MEDIUM("Medium", Material.YELLOW_DYE, ChatColor.GOLD, ChatColor.YELLOW, AdvancementFrameType.CHALLENGE, new Supplier<AchievementCompletionFireworks[]>() {

		@Override
		public AchievementCompletionFireworks[] get() {
			FireworkEffect whiteTwinkleStar = FireworkEffect.builder()
					.withColor(DyeColor.WHITE.getColor())
					.with(Type.STAR)
					.withFlicker()
					.build();
			FireworkEffect yellowTwinkleStar = FireworkEffect.builder()
					.withColor(DyeColor.YELLOW.getColor())
					.with(Type.STAR)
					.withFlicker()
					.build();
			FireworkEffect yellowTwinkleLargeBall = FireworkEffect.builder()
					.withColor(DyeColor.YELLOW.getColor())
					.withColor(DyeColor.YELLOW.getColor())
					.withColor(DyeColor.YELLOW.getColor())
					.withColor(DyeColor.YELLOW.getColor())
					.with(Type.BALL_LARGE)
					.withFlicker()
					.build();
			FireworkEffect[] whiteAndYellowStarEffects = new FireworkEffect[] {
					whiteTwinkleStar, whiteTwinkleStar, whiteTwinkleStar, yellowTwinkleStar, yellowTwinkleStar, yellowTwinkleStar
			};
			FireworkEffect[] yellowLargeBallEffects = new FireworkEffect[] {
					yellowTwinkleLargeBall
			};
			return new AchievementCompletionFireworks[] {
					new AchievementCompletionFireworks(1, 0, whiteAndYellowStarEffects, 2),
					new AchievementCompletionFireworks(1, 5, yellowLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 10, whiteAndYellowStarEffects, 2),
					new AchievementCompletionFireworks(1, 15, yellowLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 20, whiteAndYellowStarEffects, 2),
					new AchievementCompletionFireworks(1, 25, yellowLargeBallEffects, 3)
			};
		}

	}.get()),
	HARD("Hard", Material.RED_DYE, ChatColor.DARK_RED, ChatColor.RED, AdvancementFrameType.CHALLENGE, new Supplier<AchievementCompletionFireworks[]>() {

		@Override
		public AchievementCompletionFireworks[] get() {
			FireworkEffect redTwinkleLargeBall = FireworkEffect.builder()
					.withColor(DyeColor.RED.getColor())
					.withColor(DyeColor.RED.getColor())
					.withColor(DyeColor.RED.getColor())
					.withColor(DyeColor.RED.getColor())
					.withColor(DyeColor.RED.getColor())
					.withColor(DyeColor.RED.getColor())
					.with(Type.BALL_LARGE)
					.withFlicker()
					.build();
			FireworkEffect[] redLargeBallEffects = new FireworkEffect[] {
					redTwinkleLargeBall
			};
			return new AchievementCompletionFireworks[] {
					new AchievementCompletionFireworks(1, 0, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 4, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 8, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 12, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 16, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 20, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 30, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 40, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 50, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 60, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 70, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 80, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 90, redLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 100, redLargeBallEffects, 3)
			};
		}

	}.get()),
	MASTER("Master", Material.PURPLE_DYE, ChatColor.DARK_PURPLE, ChatColor.LIGHT_PURPLE, AdvancementFrameType.CHALLENGE, new Supplier<AchievementCompletionFireworks[]>() {

		@Override
		public AchievementCompletionFireworks[] get() {
			FireworkEffect purpleTwinkleLargeBall = FireworkEffect.builder()
					.withColor(DyeColor.PURPLE.getColor())
					.with(Type.BALL_LARGE)
					.withFlicker()
					.build();
			/*FireworkEffect blackTwinkleLargeBall = FireworkEffect.builder()
					.withColor(DyeColor.BLACK.getColor())
					.with(Type.BALL_LARGE)
					.withFlicker()
					.build();
			FireworkEffect purpleBlackTwinkleLargeBall = FireworkEffect.builder()
					.withColor(DyeColor.PURPLE.getColor())
					.withColor(DyeColor.BLACK.getColor())
					.with(Type.BALL_LARGE)
					.withFlicker()
					.build();*/
			FireworkEffect[] purpleBlackLargeBallEffects = new FireworkEffect[] {
					//purpleTwinkleLargeBall, blackTwinkleLargeBall, purpleBlackTwinkleLargeBall
					purpleTwinkleLargeBall, purpleTwinkleLargeBall, purpleTwinkleLargeBall
			};
			FireworkEffect[][] coloredLargeBallEffects = new FireworkEffect[11][];
			for (int i = 0; i < coloredLargeBallEffects.length; i++) {
				int colorRGB = Color.getHSBColor(((float) i)/coloredLargeBallEffects.length, 1F, 0.5F).getRGB() % 0x1000000;
				if (colorRGB < 0) {
					colorRGB += 0x1000000;
				}
				FireworkEffect coloredTwinkleLargeBall = FireworkEffect.builder()
						.withColor(org.bukkit.Color.fromRGB(colorRGB))
						.with(Type.BALL_LARGE)
						.withFlicker()
						.build();
				coloredLargeBallEffects[i] = new FireworkEffect[] {
						coloredTwinkleLargeBall, coloredTwinkleLargeBall, coloredTwinkleLargeBall
				};
			}
			return new AchievementCompletionFireworks[] {
					new AchievementCompletionFireworks(1, 0, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 3, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 6, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 10, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 14, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 19, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 24, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 30, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 37, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 45, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 54, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 64, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 75, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 87, purpleBlackLargeBallEffects, 3),
					new AchievementCompletionFireworks(1, 100, coloredLargeBallEffects[0], 3),
					new AchievementCompletionFireworks(1, 105, coloredLargeBallEffects[1], 3),
					new AchievementCompletionFireworks(1, 110, coloredLargeBallEffects[2], 3),
					new AchievementCompletionFireworks(1, 115, coloredLargeBallEffects[3], 3),
					new AchievementCompletionFireworks(1, 120, coloredLargeBallEffects[4], 3),
					new AchievementCompletionFireworks(1, 125, coloredLargeBallEffects[5], 3),
					new AchievementCompletionFireworks(1, 130, coloredLargeBallEffects[6], 3),
					new AchievementCompletionFireworks(1, 135, coloredLargeBallEffects[7], 3),
					new AchievementCompletionFireworks(1, 140, coloredLargeBallEffects[8], 3),
					new AchievementCompletionFireworks(1, 145, coloredLargeBallEffects[9], 3),
					new AchievementCompletionFireworks(1, 150, coloredLargeBallEffects[10], 3),
			};
		}

	}.get());

	String displayName;
	Material baseMaterial;
	ChatColor darkColor;
	ChatColor lightColor;
    AdvancementFrameType advancementFrameType;
	AchievementCompletionFireworks[] fireworks;

	public void startFireworks(Player player) {
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		startFireworks(() -> {
			try {
				Player onlinePlayer = playerIdentifier.getPlayer();
				Location location = onlinePlayer.getLocation();
				Vector direction = location.getDirection().clone();
				Vector planeDirection = direction.setY(0);
				planeDirection = planeDirection.normalize().setY(0);
				location = location.clone();
				location = location.add(planeDirection.multiply(-0.3));
				return Optional.of(location);
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {
				return Optional.empty();
			}
		});
	}

	public void startFireworks(Supplier<Optional<Location>> location) {
		for (AchievementCompletionFireworks firework : fireworks) {
			firework.schedule(location);
		}
	}

}
