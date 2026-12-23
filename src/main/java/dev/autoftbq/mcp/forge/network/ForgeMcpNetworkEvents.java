package dev.autoftbq.mcp.forge.network;

import dev.autoftbq.mcp.AutoFTBQMcpMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = AutoFTBQMcpMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ForgeMcpNetworkEvents {
    private ForgeMcpNetworkEvents() {}

    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        ForgeMcpNetwork.register(event);
    }
}
