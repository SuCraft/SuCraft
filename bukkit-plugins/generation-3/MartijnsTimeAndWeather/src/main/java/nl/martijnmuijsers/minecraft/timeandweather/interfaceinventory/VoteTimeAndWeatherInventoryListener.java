package nl.martijnmuijsers.minecraft.timeandweather.interfaceinventory;

import nl.martijnmuijsers.minecraft.timeandweather.general.EnvironmentChoiceType;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.InterfaceWithExitButtonListener;

public interface VoteTimeAndWeatherInventoryListener extends InterfaceWithExitButtonListener {
	
	public void onClickVote(EnvironmentChoiceType type);
	
}
