package dev.autoftbq.mcp.forge.network;
import dev.autoftbq.mcp.AutoFTBQMcpMod;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;

import net.minecraft.network.FriendlyByteBuf;

public record GameDataResponse(String nonce, String result) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<GameDataResponse> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(AutoFTBQMcpMod.MOD_ID, "game_data_response"));
    public static final StreamCodec<FriendlyByteBuf, GameDataResponse> STREAM_CODEC = StreamCodec.of(GameDataResponse::encode, GameDataResponse::decode);

    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    static void encode(FriendlyByteBuf b, GameDataResponse v) { b.writeUtf(v.nonce, 100); b.writeUtf(v.result, 100000); }
    static GameDataResponse decode(FriendlyByteBuf b) { return new GameDataResponse(b.readUtf(100), b.readUtf(100000)); }
    static void handle(GameDataResponse v, IPayloadContext context) {
        context.enqueueWork(() -> ForgeMcpNetwork.completeData(v));
    }
}
