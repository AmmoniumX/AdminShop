package com.ammonium.adminshop.blocks.interfaces;

import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

public interface ItemSellerMachine extends ShopMachine {
    int getProgress();
    IItemHandler getItemHandler();

    /** The only sell recipe this machine may use, or null if it may use any. */
    default @Nullable Identifier getLockedRecipeId() {
        return null;
    }
}
