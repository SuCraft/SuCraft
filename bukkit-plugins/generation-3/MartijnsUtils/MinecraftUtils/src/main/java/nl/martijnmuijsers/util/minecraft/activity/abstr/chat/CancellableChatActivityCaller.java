package nl.martijnmuijsers.util.minecraft.activity.abstr.chat;

public interface CancellableChatActivityCaller extends ChatActivityCaller {
	
	public void cancelled();
	
}
