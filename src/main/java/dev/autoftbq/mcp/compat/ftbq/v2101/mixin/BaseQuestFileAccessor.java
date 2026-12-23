package dev.autoftbq.mcp.compat.ftbq.v2101.mixin;

import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BaseQuestFile.class)
public interface BaseQuestFileAccessor {
    @Invoker("refreshIDMap")
    void callRefreshIDMap();
}
