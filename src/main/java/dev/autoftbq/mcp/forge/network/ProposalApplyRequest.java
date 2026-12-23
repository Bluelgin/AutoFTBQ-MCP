package dev.autoftbq.mcp.forge.network;
import dev.autoftbq.mcp.AutoFTBQMcpMod;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;

import com.google.gson.Gson;
import dev.autoftbq.mcp.compat.ftbq.v2101.FTBQ2101ProposalExecutor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;


public record ProposalApplyRequest(String requestId, String proposalId, String expectedBookRevision,
                                   String operationsJson) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ProposalApplyRequest> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(AutoFTBQMcpMod.MOD_ID, "proposal_apply_request"));
    public static final StreamCodec<FriendlyByteBuf, ProposalApplyRequest> STREAM_CODEC = StreamCodec.of(ProposalApplyRequest::encode, ProposalApplyRequest::decode);

    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    private static final Gson GSON = new Gson();

    static void encode(FriendlyByteBuf buffer, ProposalApplyRequest value) {
        buffer.writeUtf(value.requestId, 100);
        buffer.writeUtf(value.proposalId, 100);
        buffer.writeUtf(value.expectedBookRevision, 128);
        buffer.writeUtf(value.operationsJson, 262_144);
    }

    static ProposalApplyRequest decode(FriendlyByteBuf buffer) {
        return new ProposalApplyRequest(
                buffer.readUtf(100), buffer.readUtf(100), buffer.readUtf(128),
                buffer.readUtf(262_144)
        );
    }

    static void handle(ProposalApplyRequest value, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            var result = FTBQ2101ProposalExecutor.apply(
                    player, value.proposalId, value.expectedBookRevision, value.operationsJson);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new ProposalApplyResponse(
                            value.requestId, value.proposalId, result.success(), result.status(), result.message(),
                            result.bookRevision(), GSON.toJson(result.temporaryIds()))
            );
        });
    }
}
