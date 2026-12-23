package dev.autoftbq.mcp.forge;

import dev.autoftbq.mcp.platform.ModEnvironment;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

public final class ForgeModEnvironment implements ModEnvironment {
    @Override
    public String loaderId() {
        return "neoforge";
    }

    @Override
    public String modVersion(String modId) {
        return ModList.get().getModContainerById(modId)
                .map(container -> container.getModInfo().getVersion().toString())
                .orElse("unavailable");
    }

    @Override
    public Path configDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }
}
