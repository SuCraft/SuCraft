package nl.martijnmuijsers.util.minecraft.player.profile;

import lombok.Getter;
import lombok.experimental.Accessors;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public abstract class SaveableToDatabasePlayerProfile extends PlayerProfile {
	
	public SaveableToDatabasePlayerProfile(PlayerIdentifier playerIdentifier) {
		super(playerIdentifier);
	}
	
	@Getter@Accessors(fluent = true)
	private boolean wasChangedSinceLastSaveToDatabase = false;
	
	public abstract void saveToDatabaseWithoutUpdatingWasChangedFlag();
	
	public void saveToDatabase() {
		saveToDatabaseWithoutUpdatingWasChangedFlag();
		wasChangedSinceLastSaveToDatabase = false;
	}
	
	/**
	 * @return whether saving to the database was actually performed
	 */
	public boolean saveToDatabaseIfChangedSinceLastSaveToDatabase() {
		if (wasChangedSinceLastSaveToDatabase) {
			saveToDatabase();
			return true;
		}
		return false;
	}
	
	public void wasChanged(boolean saveToDatabaseInstantly) {
		if (saveToDatabaseInstantly) {
			saveToDatabase();
		} else {
			wasChangedSinceLastSaveToDatabase = true;
		}
	}
	
}
