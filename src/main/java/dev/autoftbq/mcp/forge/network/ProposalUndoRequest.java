package dev.autoftbq.mcp.forge.network;
import dev.autoftbq.mcp.AutoFTBQMcpMod;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;

import dev.autoftbq.mcp.compat.ftbq.v2101.FTBQ2101ProposalExecutor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;


public record ProposalUndoRequest(String requestId, String proposalId, String expectedBookRevision) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ProposalUndoRequest> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(AutoFTBQMcpMod.MOD_ID, "proposal_undo_request"));
    public static final StreamCodec<FriendlyByteBuf, ProposalUndoRequest> STREAM_CODEC = StreamCodec.of(ProposalUndoRequest::encode, ProposalUndoRequest::decode);

    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    static void encode(FriendlyByteBuf buffer, ProposalUndoRequest value) {
        buffer.writeUtf(value.requestId, 100);
        buffer.writeUtf(value.proposalId, 100);
        buffer.writeUtf(value.expectedBookRevision, 128);
    }

    static ProposalUndoRequest decode(FriendlyByteBuf buffer) {
        return new ProposalUndoRequest(buffer.readUtf(100), buffer.readUtf(100), buffer.readUtf(128));
    }

    static void handle(ProposalUndoRequest value, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            var result = FTBQ2101ProposalExecutor.undo(
                    player, value.proposalId, value.expectedBookRevision);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new ProposalUndoResponse(
                            value.requestId, value.proposalId, result.success(), result.status(),
                            result.message(), result.bookRevision())
            );
        });
    }
}
