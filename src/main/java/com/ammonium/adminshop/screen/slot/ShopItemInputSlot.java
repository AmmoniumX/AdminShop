package com.ammonium.adminshop.screen.slot;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

/**
 * Seller input slot. Placement is decided by the handler's {@code isValid}, so the GUI
 * enforces the same rules as hoppers, including a seller's locked recipe.
 */
public class ShopItemInputSlot extends ResourceHandlerSlot {
    public ShopItemInputSlot(ItemStacksResourceHandler itemHandler, int index, int x, int y) {
        super(itemHandler, itemHandler::set, index, x, y);
    }

    @Override
    public boolean mayPickup(Player playerIn) {
        return true;
    }

    @Override
    public int getMaxStackSize(ItemStack pStack) {
        return super.getMaxStackSize(pStack);
    }

}
