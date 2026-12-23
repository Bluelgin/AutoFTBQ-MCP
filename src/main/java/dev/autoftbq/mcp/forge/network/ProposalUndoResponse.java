package dev.autoftbq.mcp.forge.network;
import dev.autoftbq.mcp.AutoFTBQMcpMod;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;

import net.minecraft.network.FriendlyByteBuf;


public record ProposalUndoResponse(String requestId, String proposalId, boolean success, String status,
                                   String message, String bookRevision) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ProposalUndoResponse> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(AutoFTBQMcpMod.MOD_ID, "proposal_undo_response"));
    public static final StreamCodec<FriendlyByteBuf, ProposalUndoResponse> STREAM_CODEC = StreamCodec.of(ProposalUndoResponse::encode, ProposalUndoResponse::decode);

    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    static void encode(FriendlyByteBuf buffer, ProposalUndoResponse value) {
        buffer.writeUtf(value.requestId, 100);
        buffer.writeUtf(value.proposalId, 100);
        buffer.writeBoolean(value.success);
        buffer.writeUtf(value.status, 40);
        buffer.writeUtf(value.message, 2000);
        buffer.writeUtf(value.bookRevision, 128);
    }

    static ProposalUndoResponse decode(FriendlyByteBuf buffer) {
        return new ProposalUndoResponse(
                buffer.readUtf(100), buffer.readUtf(100), buffer.readBoolean(), buffer.readUtf(40),
                buffer.readUtf(2000), buffer.readUtf(128)
        );
    }

    static void handle(ProposalUndoResponse value, IPayloadContext context) {
        context.enqueueWork(() -> ForgeMcpNetwork.completeUndo(value));
    }
}
