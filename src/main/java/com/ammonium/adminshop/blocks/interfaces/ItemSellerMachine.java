package com.ammonium.adminshop.blocks.interfaces;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import org.jetbrains.annotations.Nullable;

public interface ItemSellerMachine extends Container, ShopMachine {
    int getProgress();

    /** The only sell recipe this machine may use, or null if it may use any. */
    default @Nullable ResourceLocation getLockedRecipeId() {
        return null;
    }
}
