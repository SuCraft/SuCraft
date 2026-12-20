package nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer;

import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.InterfaceWithExitButtonListener;

public interface ManageOptionalOfferInventoryListener extends InterfaceWithExitButtonListener {
	
	/**
	 * When called, the intention behind this inventory interface (the offer being managed) no longer exists
	 */
	public void onOfferRemovedWhileInterfaceOpen();
	
	public void onClickUnlinkButton(OfferManagementSettings settings);
	
	public void onClickUnlinkAllButton(OfferManagementSettings settings);
	
	public void onClickRemoveButton(OfferManagementSettings settings);
	
}
