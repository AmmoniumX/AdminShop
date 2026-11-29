package com.ammonium.adminshop.network;

import com.ammonium.adminshop.AdminShop;
import com.ammonium.adminshop.blocks.interfaces.ShopMachine;
import com.ammonium.adminshop.money.MoneyHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

/**
 * Releases a creative machine from its owning team so the next player to use it claims it.
 * Allowed for members of the owning team and for creative-mode players.
 */
public class PacketDisownMachine implements CustomPacketPayload {

    public static final Type<PacketDisownMachine> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(AdminShop.MODID, "disown_machine"));
    public static final StreamCodec<FriendlyByteBuf, PacketDisownMachine> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> buf.writeBlockPos(pkt.pos),
            buf -> new PacketDisownMachine(buf.readBlockPos())
    );

    private final BlockPos pos;

    public PacketDisownMachine(BlockPos pos) {
        this.pos = pos;
    }

    public static void handle(PacketDisownMachine packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            ServerLevel level = player.serverLevel();
            if (!player.canInteractWithBlock(packet.pos, 1.0)) {
                AdminShop.LOGGER.error("Player is too far away to disown machine at {}", packet.pos);
                return;
            }
            BlockEntity blockEntity = level.getBlockEntity(packet.pos);
            if (!(blockEntity instanceof ShopMachine machine) || !machine.canBeDisowned()) {
                AdminShop.LOGGER.error("BlockEntity at {} cannot be disowned", packet.pos);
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
            AdminShop.LOGGER.debug("Disowning machine at {} from team {}", packet.pos, teamId);
            machine.setTeamId(null);
            player.sendSystemMessage(Component.translatable("message.adminshop.disowned_machine"));
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
