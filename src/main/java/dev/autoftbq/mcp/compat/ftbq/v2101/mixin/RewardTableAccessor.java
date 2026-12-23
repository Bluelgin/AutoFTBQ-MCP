package dev.autoftbq.mcp.compat.ftbq.v2101.mixin;

import dev.ftb.mods.ftbquests.quest.loot.RewardTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RewardTable.class)
public interface RewardTableAccessor {
    @Accessor("filename")
    String getFilenameField();
}
