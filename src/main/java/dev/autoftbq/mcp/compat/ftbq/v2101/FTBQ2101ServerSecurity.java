package dev.autoftbq.mcp.compat.ftbq.v2101;

import dev.ftb.mods.ftbquests.integration.PermissionsHelper;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import net.minecraft.server.level.ServerPlayer;

/** Server-authoritative FTBQ permission and definition revision snapshot. */
public final class FTBQ2101ServerSecurity {
    private FTBQ2101ServerSecurity() {
    }

    public static Snapshot snapshot(ServerPlayer player) {
        ServerQuestFile file = ServerQuestFile.INSTANCE;
        boolean canEdit = file != null && PermissionsHelper.hasEditorPermission(player);
        return new Snapshot(canEdit, FTBQ2101Revision.compute(file, player.level().registryAccess()));
    }

    public record Snapshot(boolean canEdit, String bookRevision) {
    }
}
