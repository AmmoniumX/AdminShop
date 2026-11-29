package com.ammonium.adminshop.blocks.interfaces;

import com.ammonium.adminshop.recipes.BuyFluidRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

import java.util.Optional;

public interface FluidBuyerMachine extends ShopMachine {
    void setRecipe(Identifier recipeId);
    void forceSetRecipe(Identifier recipeId);
    boolean isLockedRecipe();
    Optional<BuyFluidRecipe> getRecipe(Level level);
    int getProgress();
}
