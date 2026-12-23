package dev.autoftbq.mcp.compat.ftbq.v2101;

import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;

final class FTBQ2101ClientAccess {
    private FTBQ2101ClientAccess() {
    }

    static RegistryAccess registry() {
        var level = Minecraft.getInstance().level;
        return level == null ? RegistryAccess.EMPTY : level.registryAccess();
    }
}
