package com.ammonium.adminshop.network;

import com.ammonium.adminshop.AdminShop;
import com.ammonium.adminshop.blocks.interfaces.ShopMachine;
import com.ammonium.adminshop.money.MoneyHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Releases a creative machine from its owning team so the next player to use it claims it.
 * Allowed for members of the owning team and for creative-mode players.
 */
public class PacketDisownMachine {
    // Same reach vanilla allows for using a container.
    private static final double MAX_DISTANCE_SQR = 8.0 * 8.0;

    private final BlockPos pos;

    public PacketDisownMachine(BlockPos pos) {
        this.pos = pos;
    }

    public PacketDisownMachine(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.pos);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }
            ServerLevel level = player.serverLevel();
            if (player.distanceToSqr(Vec3.atCenterOf(this.pos)) > MAX_DISTANCE_SQR) {
                AdminShop.LOGGER.error("Player is too far away to disown machine at {}", this.pos);
                return;
            }
            BlockEntity blockEntity = level.getBlockEntity(this.pos);
            if (!(blockEntity instanceof ShopMachine machine) || !machine.canBeDisowned()) {
                AdminShop.LOGGER.error("BlockEntity at {} cannot be disowned", this.pos);
                return;
            }
            UUID teamId = machine.getTeamId();
            if (teamId == null) {
                return;
            }
            if (!player.isCreative() && !MoneyHelper.get(level).isMemberOfTeam(teamId, player)) {
                player.sendSystemMessage(Component.translatable("message.adminshop.no_access"));
                return;
            }
            AdminShop.LOGGER.debug("Disowning machine at {} from team {}", this.pos, teamId);
            machine.setTeamId(null);
            player.sendSystemMessage(Component.translatable("message.adminshop.disowned_machine"));
        });
        return true;
    }
}
