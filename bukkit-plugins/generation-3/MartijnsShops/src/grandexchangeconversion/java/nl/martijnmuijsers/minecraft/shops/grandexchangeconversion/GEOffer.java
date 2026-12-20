package nl.martijnmuijsers.minecraft.shops.grandexchangeconversion;

import java.text.DateFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import lombok.Value;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

@Value
public class GEOffer {
	
	public static int OLD_INFINITY_AMOUNT = (-1);
	
	int id;
	@NotNull OfferType offerType;
	int amount;
	long priceInCents;
	@NotNull PlayerIdentifier owner;
	@NotNull ItemStack singleItemStack;
	@NotNull List<@NotNull BlockCoordinates> links = new ArrayList<>();
	
	public static @NotNull Optional<GEOffer> parse(String line) {
		@NotNull String @NotNull [] offerData = line.split(GEDelimiter.offerDataString);
		int version = Integer.parseInt(offerData[0]);
		if (version != 1) {
			throw new IllegalStateException("Wrong version: " + version);
		}
		int id = Integer.parseInt(offerData[1]);
		@NotNull OfferType type = OfferType.valueOf(offerData[2]);
		int amount = Integer.parseInt(offerData[3]);
		if (amount == OLD_INFINITY_AMOUNT) {
			throw new IllegalStateException("Infinite shop");
		}
		double doublePrice = Double.parseDouble(offerData[4]);
		if (doublePrice < 0 || doublePrice >= 10000000) {
			throw new IllegalStateException("Price out of reasonable bounds");
		}
		long priceInCents = Math.round(doublePrice * 100);
		if (priceInCents < 0) {
			throw new IllegalStateException("Negative price in cents");
		}
		@NotNull PlayerIdentifier owner = PlayerIdentifier.getByCaseInsensitiveName(offerData[5], true).get();
		@NotNull ItemStack singleItemStack = GEItemStack.parseSingle(offerData[7]);
		@NotNull GEOffer offer = new GEOffer(id, type, amount, priceInCents, owner, singleItemStack);
		if (!offerData[8].equalsIgnoreCase(GEDelimiter.none)) {
			@NotNull String @NotNull [] linksData = offerData[9].split(GEDelimiter.situations);
			for (@NotNull String linkData : linksData) {
				@NotNull BlockCoordinates coordinates = BlockCoordinates.getByCoordinates(worldName, x, y, z);
				// Test if the world exists
				coordinates.getWorld().get();
				offer.links.add(coordinates);
				
			}
			for (int i = 0; i < ss1.length; i++) {
				OfferSituation situation = parseSituation(ss1[i]);
				if (situation != null) {
					result.add(situation);
				}
			}
		}
						this.price = price;
						this.owner = ss1[5];
						try {
							this.date = DateFormat.getDateInstance().parse(ss1[6]);
						} catch (ParseException e) {
							this.date = DateManager.getCurrentDate();
						}
						this.item = new OfferedItem(ss1[7], itemFactory);
						this.situations = parseSituations(ss1[8]);
						return;
					}
				}
			}
		}
		this.uid = (-1);
		this.offerType = OfferType.BUY;
		this.amount = 0;
		this.price = 0.01;
		this.owner = "*Server*";
		this.date = DateManager.getCurrentDate();
		this.item = new OfferedItem(0, 0);
	}
	
	/** static **/
	// get a data string from an arraylist of situations
	static String getSituationsString(ArrayList<OfferSituation> situations) {
		if (situations.size() == 0) {
			return Delimiter.none;
		}
		String result = "";
		boolean first = true;
		for (int i = 0; i < situations.size(); i++) {
			if (first) {
				first = false;
			} else {
				result += Delimiter.situations;
			}
			result += getSituationString(situations.get(i));
		}
		return result;
	}
	// get a data string from a situation
	static String getSituationString(OfferSituation situation) {
		String result = "";
		if (situation instanceof BlockOfferSituation) {
			result += "BLOCK";
			result += Delimiter.situation;
			BlockOfferSituation blockOfferSituation = (BlockOfferSituation) situation;
			result += blockOfferSituation.getWorldName();
			result += Delimiter.situation;
			result += blockOfferSituation.getX();
			result += Delimiter.situation;
			result += blockOfferSituation.getY();
			result += Delimiter.situation;
			result += blockOfferSituation.getZ();
			return result;
		} else if (situation instanceof SignOfferSituation) {
			// TODO add sign offer data
			result = Delimiter.none; // TODO TEMP
			return result;
		} else if (situation instanceof ItemFrameOfferSituation) {
			// TODO add item frame offer data
			result = Delimiter.none; // TODO TEMP
			return result;
		} else if (situation instanceof ChestOfferSituation) {
			result += "CHEST";
			result += Delimiter.situation;
			ChestOfferSituation chestOfferSituation = (ChestOfferSituation) situation;
			result += chestOfferSituation.getWorldName();
			result += Delimiter.situation;
			result += chestOfferSituation.getX();
			result += Delimiter.situation;
			result += chestOfferSituation.getY();
			result += Delimiter.situation;
			result += chestOfferSituation.getZ();
			return result;
		}
		result = Delimiter.none;
		return result;
	}
	// parse an arraylist of situations from a string
	static ArrayList<OfferSituation> parseSituations(String s) {
		if (s.equalsIgnoreCase(Delimiter.none)) {
			return new ArrayList<OfferSituation>();
		}
		ArrayList<OfferSituation> result = new ArrayList<OfferSituation>();
		String[] ss1 = s.split(Delimiter.situations);
		for (int i = 0; i < ss1.length; i++) {
			OfferSituation situation = parseSituation(ss1[i]);
			if (situation != null) {
				result.add(situation);
			}
		}
		return result;
	}
	// parse a situation from a string
	static OfferSituation parseSituation(String s) {
		if (s.equalsIgnoreCase(Delimiter.none)) {
			return null;
		}
		String[] ss = s.split(Delimiter.situation);
		if (ss.length > 0) {
			if (ss[0].equalsIgnoreCase("BLOCK")) {
				BlockOfferSituation situation = null;
				try { situation = new BlockOfferSituation(OfferSituationType.BLOCK, ss[1], Integer.parseInt(ss[2]), Integer.parseInt(ss[3]), Integer.parseInt(ss[4])); } catch (Exception e) {}
				return situation;
			} else if (ss[0].equalsIgnoreCase("CHEST")) {
				ChestOfferSituation situation = null;
				try { situation = new ChestOfferSituation(OfferSituationType.CHEST, ss[1], Integer.parseInt(ss[2]), Integer.parseInt(ss[3]), Integer.parseInt(ss[4])); } catch (Exception e) {}
				return situation;
			}
			// TODO other types
		}
		return null;
	}
	
}
