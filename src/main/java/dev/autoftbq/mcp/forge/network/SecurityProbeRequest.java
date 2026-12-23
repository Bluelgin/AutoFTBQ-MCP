package dev.autoftbq.mcp.forge.network;
import dev.autoftbq.mcp.AutoFTBQMcpMod;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;

import dev.autoftbq.mcp.compat.ftbq.v2101.FTBQ2101ServerSecurity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;


public record SecurityProbeRequest(String nonce) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SecurityProbeRequest> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(AutoFTBQMcpMod.MOD_ID, "security_probe_request"));
    public static final StreamCodec<FriendlyByteBuf, SecurityProbeRequest> STREAM_CODEC = StreamCodec.of(SecurityProbeRequest::encode, SecurityProbeRequest::decode);

    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    static void encode(FriendlyByteBuf buffer, SecurityProbeRequest value) {
        buffer.writeUtf(value.nonce, 100);
    }

    static SecurityProbeRequest decode(FriendlyByteBuf buffer) {
        return new SecurityProbeRequest(buffer.readUtf(100));
    }

    static void handle(SecurityProbeRequest value, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            var snapshot = FTBQ2101ServerSecurity.snapshot(player);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new SecurityProbeResponse(
                            value.nonce, snapshot.canEdit(), snapshot.bookRevision())
            );
        });
    }
}
