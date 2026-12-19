package nl.martijnmuijsers.minecraft.healing.entity;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import nl.martijnmuijsers.minecraft.healing.main.MartijnsHealingPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class ProximityListener implements Listener {

	private static ProximityListener instance;
	public static ProximityListener instance() {
		if (instance == null) {
			instance = new ProximityListener();
		}
		return instance;
	}

    public static final String person1Permission = "martijnshealing.person1";
    public static final String person2Permission = "martijnshealing.person2";

	public static Logger logger;

	private ProximityListener() {
		logger = new Logger(MartijnsHealingPlugin.instance(), "Proximity listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.schedulingTasksText);
		startTaskIfNotStarted();
		logger.info(Logger.registeringEventsText);
		MartijnsHealingPlugin.instance().registerEvents(this);
	}

	private int healingTicks = 0;
	private BukkitTask task = null;

	private void startTaskIfNotStarted() {
		if (task == null) {
			task = Bukkit.getScheduler().runTaskTimer(MartijnsHealingPlugin.instance(), () -> {
				Player person1 = null, person2 = null;
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.hasPermission(person1Permission)) {
                        person1 = player;
                    } else if (player.hasPermission(person2Permission)) {
                        person2 = player;
                    }
                }
				if (person1 == null || person2 == null) {
					stopTaskIfStarted();
					healingTicks = 0;
					return;
				}
				if (person1.getWorld().equals(person2.getWorld())) {
					double distance = person1.getLocation().distance(person2.getLocation());
					if (distance < 0.8) {
						double person1EyeHeight = person1.getEyeHeight(false);
						double person2EyeHeight = person2.getEyeHeight(false);
						if ((person1.isSneaking() || person1EyeHeight < 1.5) && (person2.isSneaking() || person2EyeHeight < 1.5)) {
							Vector person1EyeDirection = person1.getEyeLocation().getDirection().clone();
							Vector person2EyeDirection = person2.getEyeLocation().getDirection().clone();
							Vector person1ToPerson2 = person2.getLocation().toVector().clone().subtract(person1.getLocation().toVector().clone());
							Vector person2ToPerson1 = person1ToPerson2.clone().multiply(-1);
							if (cosineSimilarity(person1EyeDirection, person1ToPerson2) > 0.55) {
								if (cosineSimilarity(person2EyeDirection, person2ToPerson1) > 0.55) {
									healingTicks = 2;
								}
							}
						}
					}
				}
				if (healingTicks > 0) {
					heal(person1);
					heal(person2);
					if (person1.getWorld().equals(person2.getWorld())) {
						Location person1Location = person1.getLocation();
						Location person2Location = person2.getLocation();
						double distance = person1Location.distance(person2Location);
						if (distance < 2) {
							for (int i = 0; i < 2; i++) {
								for (Player player : new Player[] {person1, person2}) {
									Location heartLocation = null;
									Player otherPlayer = player == person1 ? person2 : person1;
									Vector direction = otherPlayer.getLocation().clone().toVector().subtract(player.getLocation().clone().toVector());
									direction = direction.setY(0).normalize();
									double otherPlayerAngle = Math.atan2(direction.getZ(), direction.getX());
									while (true) {
										double angle = Math.random()*Math.PI*2;
										double dx = Math.cos(angle)*0.4;
										double dz = Math.sin(angle)*0.4;
										heartLocation = player.getEyeLocation().clone().add(dx, 0, dz);
										double angleDifference = angle-otherPlayerAngle;
										while (angleDifference > Math.PI) {
											angleDifference -= Math.PI*2;
										}
										while (angleDifference < -Math.PI) {
											angleDifference += Math.PI*2;
										}
										if (Math.abs(angleDifference) < Math.PI*0.5) {
											continue;
										}
										break;
									}
									person1.getWorld().spawnParticle(Particle.HEART, heartLocation, 1, 0, 0, 0);
								}
							}
						}
					}
					healingTicks--;
				}
			}, 8, 8);
		}
	}

	private static void heal(LivingEntity entity) {
		double maxHealth = entity.getAttribute(Attribute.MAX_HEALTH).getValue();
		if (entity.getHealth() < maxHealth) {
			entity.setHealth(Math.min(entity.getHealth() + 1, maxHealth));
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
        if (player.hasPermission(person1Permission) || player.hasPermission(person2Permission)) {
            startTaskIfNotStarted();
        }
	}

	private void stopTaskIfStarted() {
		task.cancel();
		task = null;
	}

	private static double cosineSimilarity(Vector v1, Vector v2) {
		return v1.dot(v2)/(v1.length()*v2.length());
	}

}
