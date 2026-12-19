package nl.martijnmuijsers.minecraft.homes.locale;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import lombok.experimental.UtilityClass;
import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.minecraft.homes.command.CommandName;
import nl.martijnmuijsers.minecraft.homes.home.HomeSlot;
import nl.martijnmuijsers.minecraft.homes.home.HomesManager;
import nl.martijnmuijsers.minecraft.homes.home.PlayerHomesList;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

@UtilityClass
public class Locale {
	
	public void sendYouDontHaveHome(Player player) {
		player.sendMessage(ChatColor.WHITE + "Your home is not set. (Try " + ChatColor.GRAY + "/" + CommandName.SET_HOME.name + ChatColor.WHITE + " first!)");
	}
	
	public void sendYouDontHaveHome(Player player, String givenText) {
		try {
			int number = Integer.parseInt(givenText.trim());
			if (number > HomesManager.instance().getHomesList(PlayerIdentifier.getByPlayer(player)).getNumberOfSlots()) {
				player.sendMessage(ChatColor.WHITE + "You don't own " + number + " home" + (number==1?"":"s") + ". Buy more with " + ChatColor.GRAY + "/rewards" + ChatColor.WHITE + "!");
				return;
			}
		} catch (@SuppressWarnings("unused") Exception e) {}
		player.sendMessage(ChatColor.GRAY + "You don't have a home called " + ChatColor.WHITE + givenText + ChatColor.GRAY + ".");
	}
	
	public void sendPlayerDoesntHaveHome(CommandSender sender, PlayerIdentifier homeOwner) {
		sender.sendMessage(ChatColor.WHITE + homeOwner.getNameOrUUIDString(false) + ChatColor.GRAY + " has not set a home.");
	}
	
	public void sendPlayerDoesntHaveHome(Player player, PlayerIdentifier homeOwner, String givenText) {
		player.sendMessage(ChatColor.WHITE + homeOwner.getNameOrUUIDString(false) + ChatColor.GRAY + " has not set home " + ChatColor.WHITE + givenText + ChatColor.GRAY + ".");
	}
	
	public void sendYouDontHaveHomeToSet(Player player) {
		sendYouDontHaveHomeToSet(player, "1");
	}
	
	public void sendYouDontHaveHomeToSet(Player player, String givenText) {
		sendYouDontHaveHome(player, givenText);
	}
	
	public void sendPlayerDoesntHaveHomeToSet(Player player, PlayerIdentifier homeOwner) {
		player.sendMessage(ChatColor.WHITE + homeOwner.getNameOrUUIDString(false) + ChatColor.GRAY + " doesn't have a home slot.");
	}
	
	public void sendPlayerDoesntHaveHomeToSet(Player player, PlayerIdentifier homeOwner, String givenText) {
		player.sendMessage(ChatColor.WHITE + homeOwner.getNameOrUUIDString(false) + ChatColor.GRAY + " doesn't have a home slot " + ChatColor.WHITE + givenText + ChatColor.GRAY + ".");
	}
	
	public String getHomesListString(PlayerHomesList homesList) {
		StringBuilder stringBuilder = new StringBuilder("");
		boolean first = true;
		for (HomeSlot homeSlot : homesList.getSlots()) {
			if (homeSlot.isSet() || homesList.getNumberOfSlots() <= 75) {
				if (first) {
					first = false;
				} else {
					stringBuilder.append(ChatColor.GRAY + ", ");
				}
				stringBuilder.append(homeSlot.getColoredName());
			}
		}
		return stringBuilder.toString();
	}
	
	public void sendOwnHomesList(Player player, PlayerHomesList homesList) {
		if (!homesList.hasSetHomes()) {
			sendYouDontHaveHome(player);
			return;
		}
		player.sendMessage(getHomesListString(homesList));
	}
	
	public void sendOtherHomesList(CommandSender sender, PlayerHomesList homesList) {
		if (!homesList.hasSetHomes()) {
			sendPlayerDoesntHaveHome(sender, homesList.getPlayerIdentifier());
			return;
		}
		sender.sendMessage(ChatColor.GRAY + "Homes of " + homesList.getPlayerIdentifier().getNameOrUUIDString(false) + ChatColor.DARK_GRAY + ": " + getHomesListString(homesList));
	}
	
	// Replaced by SuCraft-HomeQuotes
//	@RequiredArgsConstructor
//	public static class HomeQuote {
//		
//		public HomeQuote(String text) {
//			this(text, null);
//		}
//		
//		public final String text, author;
//		
//		public String toColoredString() {
//			if (author == null) {
//				return ChatColor.GRAY + text;
//			}
//			return ChatColor.GRAY + "\"" + text + "\"" + ChatColor.DARK_GRAY + " ~" + ChatColor.WHITE + author;
//		}
//		
//	}
//	
//	public static final HomeQuote[] homeQuotes = {
//			new HomeQuote("Home sweet home!"),
//			new HomeQuote("Welcome home."),
//			new HomeQuote("Home is a shelter from storms - all sorts of storms.", "William J. Bennett"),
//			new HomeQuote("There's no place like home..."),
//			new HomeQuote("East west, home best.", "Dutch proverb"),
//			new HomeQuote("Home is not where you live but where they understand you.", "Christian Morgenstern"),
//			new HomeQuote("Peace - that was the other name for home.", "Kathleen Norris"),
//			new HomeQuote("It takes hands to build a house, but only hearts can build a home.", "Unknown"),
//			new HomeQuote("I had rather be on my farm than be emperor of the world.", "George Washington"),
//			new HomeQuote("Home is the nicest word there is.", "Laura Ingalls Wilder"),
//			new HomeQuote("The ornament of a house is the friends who frequent it.", "Ralph Waldo Emerson"),
//			new HomeQuote("Home is everything you can walk to.", "Jerry Spinelli"),
//			new HomeQuote("Home is anywhere that you know all your friends and all your enemies.", "Orson Scott Card"),
//			new HomeQuote("Nature is not a place to visit. It is home.", "Gary Snyder"),
//			new HomeQuote("Home is people. Not a place.", "Robin Hobb"),
//			new HomeQuote("A man travels the world over in search of what he needs and returns home to find it.", "George Augustus Moore"),
//			new HomeQuote("Perhaps home is not a place but simply an irrevocable condition.", "James Baldwin"),
//			new HomeQuote("Home is where somebody notices when you are no longer there.", "Aleksandar Hemon"),
//			new HomeQuote("Home is where my habits have a habitat", "Fiona Apple"),
//			new HomeQuote("Home is where, when you have to go there, they have to take you in.", "Lois McMaster Bujold"),
//			new HomeQuote("Be grateful for the home you have, knowing that at this moment, all you have is all you need.", "Sarah Ban Breathnach"),
//			new HomeQuote("An empty house is like a body from which life has departed.", "Samuel Butler"),
//			new HomeQuote("You are a king by your own fireside, as much as any monarch in his throne.", "Miguel De Cervantes"),
//			new HomeQuote("A man's home is his wife's castle.", "Alexander Chase"),
//			new HomeQuote("Home - that blessed word, which opens to the human heart the most perfect glimpse of heaven.", "Lydia M. Child"),
//			new HomeQuote("There is no place more delightful than one's own fireplace.", "Marcus Tullius Cicero"),
//			new HomeQuote("Going home must be like going to render an account.", "Joseph Conrad"),
//			new HomeQuote("A house is a machine for living in.", "Le Corbusier"),
//			new HomeQuote("Where thou art, that is home.", "Emily Dickinson"),
//			new HomeQuote("Many a man who thinks to found a home discovers that he has merely opened a tavern for his friends.", "Norman Douglas"),
//			new HomeQuote("There is no sanctuary of virtue like home.", "Edward Everett"),
//			new HomeQuote("He is the happiest, be he king or peasant, who finds peace in his home.", "Johann Wolfgang Von Goethe"),
//			new HomeQuote("One never reaches home, but wherever friendly paths intersect the whole world looks like home for a time.", "Hermann Hesse"),
//			new HomeQuote("The worst feeling in the world is the homesickness that comes over a man occasionally when he is at home.", "Edgar Watson Howe"),
//			new HomeQuote("One returns to the place one came from.", "Jean De La Fontaine"),
//			new HomeQuote("A man's home may seem to be his castle on the outside; inside, it is more often his nursery.", "Clare Boothe Luce"),
//			new HomeQuote("Home, the spot of earth supremely blest, A dearer, sweeter spot than all the rest.", "Robert Montgomery"),
//			new HomeQuote("The ordinary acts we practice every day at home are of more importance to the soul than their simplicity might suggest.", "Thomas Moore"),
//			new HomeQuote("Have nothing in your house that you do not know to be useful, or believe to be beautiful.", "William Morris"),
//			new HomeQuote("Home interprets heaven. Home is heaven for beginners.", "Charles H. Parkhurst"),
//			new HomeQuote("Home is where the heart is.", "Pliny The Elder"),
//			new HomeQuote("Home is the most popular, and will be the most enduring of all earthly establishments.", "Channing Pollock"),
//			new HomeQuote("Home is any four walls that enclose the right person.", "Helen Rowland"),
//			new HomeQuote("There is room in the smallest cottage for a happy loving pair.", "Johann Friedrich Von Schiller"),
//			new HomeQuote("People usually are the happiest at home.", "William Shakespeare"),
//			new HomeQuote("Home is where there's one to love us.", "Charles Swain"),
//			new HomeQuote("The farther away, the closer the home becomes.", "Dejan Stojanovic"),
//			new HomeQuote("No matter where on the map you dwell, as long as you are loved, you will always have a home.", "Daniella Kessler"),
//			new HomeQuote("Home is where the wifi connects automatically.", "The Internet"),
//			new HomeQuote("Whether it's a dirt hut or a diamond mansion, when the furnace touches the crafting table, it's home.", "Trpi Cloud"),
//			new HomeQuote("The magic thing about home is that it feels good to leave, and it feels even better to come back.", "Wendy Wunder"),
//			new HomeQuote("Home is not a place... it's a feeling.", "Cecelia Ahern"),
//			new HomeQuote("A house is made with walls and beams; a home is built with love and dreams.", "Ralph Waldo Emerson"),
//			new HomeQuote("What I love most about my home is who I share it with.", "Tad Carpenter"),
//			new HomeQuote("Home is a place you grow up wanting to leave, and grow old wanting to get back to.", "John Ed Pearce"),
//			new HomeQuote("May your home always be too small to hold all of your friends.", "Irish proverb"),
//			new HomeQuote("Home is where one starts from.", "T.S. Eliot"),
//			new HomeQuote("The best journey takes you home."),
//			new HomeQuote("Life takes you unexpected places, love brings you home.", "Melissa McClone"),
//			new HomeQuote("Chase your dreams but always know the road that will lead you home again.", "Ziad K. Abdelnour"),
//			new HomeQuote("To know the road ahead, ask those coming back.", "Chinese proverb"),
//			new HomeQuote("No one realizes how beautiful it is to travel until he comes home and rests his head on his old, familiar pillow.", "Lin Yutang"),
//			new HomeQuote("\u91D1\u7AA9\uFF0C\u9280\u7AA9\uFF0C\u4E0D\u5982\u81EA\u5BB6\u7684\u72D7\u7AA9", "Chinese proverb")
//	};
//	
//	public void sendHomeQuote(Player player) {
//		player.sendMessage(CollectionUtils.pickRandom(homeQuotes).toColoredString());
//	}
	
}
