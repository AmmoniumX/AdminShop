package com.ammonium.adminshop.blocks.interfaces;

import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface ShopMachine extends MenuProvider, IBlockEntityExtension {
    void setTeamId(@Nullable UUID teamId);
    UUID getTeamId();
    void sendUpdates();

    BlockPos getBlockPos();

    default boolean bypassesPermits() {
        return false;
    }

    /**
     * Whether the owning team can release this machine from the GUI, leaving it unclaimed
     * so the next player to use it claims it. Only creative machines allow this.
     */
    default boolean canBeDisowned() {
        return false;
    }
}
