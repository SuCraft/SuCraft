package nl.martijnmuijsers.minecraft.shops.grandexchangeconversion;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;

@UtilityClass
public class GEConversion {
	
	private final String offersFilePath = "C:/Users/Martijn/Documents/server8 part1/offers 07-06-2013.dat";
	
	public void run() {
		readOffers();
	}
	
	private int highestOfferId;
	
	// Based on me.muizers.GrandExchange.OfferManager.load
	private void readOffers() {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(offersFilePath)))) {
			
			boolean readHighestOfferId = false;
			
			String line;
			while ((line = reader.readLine()) != null) {
				if (!(line.isEmpty() || line == "" || line.startsWith("#"))) {
					if (!readHighestOfferId) {
						highestOfferId = Integer.parseInt(line);
						readHighestOfferId = true;
					} else {
						Offer offer = Offer.parse(line);
						// TODO below here
						if (offer.getUid() >= 0) {
							offers.add(offer);
							if (offer.hasSituations()) {
								ArrayList<OfferSituation> situations = offer.getSituations();
								for (int i = 0; i < situations.size(); i++) {
									OfferSituation situation = situations.get(i);
									if (situation instanceof BlockOfferSituation) {
										BlockOfferSituation blockOfferSituation = (BlockOfferSituation) situation;
										addLinkedBlock(blockOfferSituation.getWorldName(), blockOfferSituation.getX(), blockOfferSituation.getY(), blockOfferSituation.getZ(), offer.getUid());
									}
									//TODO other types
								}
							}
						}
					}
				}
			}
		} catch (Throwable e) {
			e.printStackTrace();
			System.exit(1);
		}
	}
	
}
