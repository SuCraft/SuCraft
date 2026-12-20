package nl.martijnmuijsers.minecraft.achievements.main.runnable;

public interface ResourcePackInformation {
	
	public static ResourcePackInformation instance() {
		return ConcreteResourcePackInformation.instance();
	}
	
	public Integer getCustomModelDataForDescriptor(String descriptor);
	
	public int getDifficultyButtonCustomModelData();
	
	public VisualType getIncompleteVisualType();
	
}
