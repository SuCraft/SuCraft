package nl.martijnmuijsers.minecraft.chat.packet;

import com.comphenix.packetwrapper.wrappers.play.clientbound.WrapperPlayServerChat;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedChatComponent;

import nl.martijnmuijsers.minecraft.chat.main.MartijnsChatPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class ChatDisabledInClientPacketListener extends PacketAdapter {

	private static ChatDisabledInClientPacketListener instance;
	public static ChatDisabledInClientPacketListener instance() {
		if (instance == null) {
			instance = new ChatDisabledInClientPacketListener();
		}
		return instance;
	}

	public static final String[] containsTexts = {"Chat", "disabled", "in", "client", "options"};

	public static Logger logger;

	private ChatDisabledInClientPacketListener() {
		super(MartijnsChatPlugin.instance(), PacketType.Play.Server.CHAT);
		logger = new Logger(MartijnsChatPlugin.instance(), "Chat disabled in client packet listener");
		logger.info(Logger.initializingText);
		logger.info("Registering as listener with ProtocolLib...");
		MartijnsChatPlugin.instance().getProtocolManager().addPacketListener(this);
	}

	@Override
	public void onPacketSending(PacketEvent event) {
		try {
			if (!event.isCancelled()) {
				if (event.getPacketType() == PacketType.Play.Server.CHAT) {
					WrapperPlayServerChat packetWrapper = new WrapperPlayServerChat(event.getPacket());
					WrappedChatComponent wrappedChatComponent = packetWrapper.getUnsignedContent();
					String lowerCaseMessageJSONString = wrappedChatComponent.getJson().toLowerCase();
					for (String containsText : containsTexts) {
						if (!lowerCaseMessageJSONString.contains(containsText)) {
							return;
						}
					}
					logger.warning("Just sent a message \"\n" + lowerCaseMessageJSONString + "\n\" to " + event.getPlayer().getName());
				}
			}
		} catch (@SuppressWarnings("unused") Exception e) {}
	}

}
