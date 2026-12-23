package dev.autoftbq.mcp.forge;

import dev.autoftbq.mcp.AutoFTBQMcpMod;
import dev.autoftbq.mcp.compat.ftbq.v2101.GameDataCatalog;
import dev.autoftbq.mcp.compat.ftbq.v2101.FTBQ2101CaptureSession;
import dev.autoftbq.mcp.mcp.McpRuntime;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

public final class AutoFTBQMcpClient {
    private AutoFTBQMcpClient() {}

    @EventBusSubscriber(modid = AutoFTBQMcpMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(McpRuntime::start);
        }
    }

    @EventBusSubscriber(modid = AutoFTBQMcpMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static final class GameEvents {
        @SubscribeEvent public static void recipesChanged(RecipesUpdatedEvent event) { GameDataCatalog.invalidate(); }
        @SubscribeEvent public static void tagsChanged(TagsUpdatedEvent event) { GameDataCatalog.invalidate(); }
        @SubscribeEvent public static void clientTick(ClientTickEvent.Post event) {
            FTBQ2101CaptureSession.onClientTick();
        }
    }
}
