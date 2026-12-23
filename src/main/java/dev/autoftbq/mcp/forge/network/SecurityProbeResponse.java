package dev.autoftbq.mcp.forge.network;
import dev.autoftbq.mcp.AutoFTBQMcpMod;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;

import net.minecraft.network.FriendlyByteBuf;


public record SecurityProbeResponse(String nonce, boolean canEdit, String bookRevision) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SecurityProbeResponse> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(AutoFTBQMcpMod.MOD_ID, "security_probe_response"));
    public static final StreamCodec<FriendlyByteBuf, SecurityProbeResponse> STREAM_CODEC = StreamCodec.of(SecurityProbeResponse::encode, SecurityProbeResponse::decode);

    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    static void encode(FriendlyByteBuf buffer, SecurityProbeResponse value) {
        buffer.writeUtf(value.nonce, 100);
        buffer.writeBoolean(value.canEdit);
        buffer.writeUtf(value.bookRevision, 128);
    }

    static SecurityProbeResponse decode(FriendlyByteBuf buffer) {
        return new SecurityProbeResponse(
                buffer.readUtf(100), buffer.readBoolean(), buffer.readUtf(128)
        );
    }

    static void handle(SecurityProbeResponse value, IPayloadContext context) {
        context.enqueueWork(() -> ForgeMcpNetwork.completeProbe(value));
    }
}
