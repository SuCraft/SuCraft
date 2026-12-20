package nl.martijnmuijsers.minecraft.timeandweather.activity;

import org.bukkit.entity.Player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.minecraft.timeandweather.general.EnvironmentChoiceType;
import nl.martijnmuijsers.minecraft.timeandweather.interfaceinventory.VoteInventory;
import nl.martijnmuijsers.minecraft.timeandweather.interfaceinventory.VoteTimeAndWeatherInventoryListener;
import nl.martijnmuijsers.minecraft.timeandweather.time.TimeManager;
import nl.martijnmuijsers.minecraft.timeandweather.weather.WeatherManager;
import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class VoteActivity extends InventoryWithExitButtonActivity implements VoteTimeAndWeatherInventoryListener, FinishableActivity {
	
	@Value@RequiredArgsConstructor
	public static class VoteActivityCaller implements InventoryWithExitButtonActivityCaller {
		
		@NonFinal@Setter
		VoteActivity activity;
		PlayerIdentifier playerIdentifier;
		
		@Override
		public void escapeKeyPressed() {
			try {
				activity.end();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
		
		@Override
		public void exitButtonClicked() {
			escapeKeyPressed();
		}
		
	}
	
	public VoteActivity(Player player) {
		this(player, new VoteActivityCaller(PlayerIdentifier.getByPlayer(player)));
	}
	
	private VoteActivity(Player player, VoteActivityCaller caller) {
		super(player, caller, ExitButton.MINIMIZE);
		caller.setActivity(this);
	}
	
	@Override
	public void onClickVote(EnvironmentChoiceType type) {
		try {
			type.getVoteKeeper().setPlayerSettingToNextOption(getPlayer().getPlayer());
			getInventory().update();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	@Override
	protected InterfaceInventory getInventory() throws PlayerOfflineException {
		return new VoteInventory(getPlayer().getPlayer(), getExitButton(), this);
	}
	
	@Override
	public void start() {
		try {
			super.start();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	@Override
	public void end() throws PlayerOfflineException {
		TimeManager.instance().getVoteKeeper().updateVoteFromPlayerSettings(getPlayer().getPlayer());
		WeatherManager.instance().getVoteKeeper().updateVoteFromPlayerSettings(getPlayer().getPlayer());
		super.end();
	}
	
	@Override
	public void forceEnd() throws PlayerOfflineException {}
	
	public void playerClose() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
}
