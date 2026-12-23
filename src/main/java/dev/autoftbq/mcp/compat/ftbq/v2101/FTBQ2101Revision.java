package dev.autoftbq.mcp.compat.ftbq.v2101;

import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Fingerprint of the exact definition payload FTB Quests synchronizes over the network. */
public final class FTBQ2101Revision {
    private FTBQ2101Revision() {
    }

    public static String compute(BaseQuestFile file) {
        return compute(file, RegistryAccess.EMPTY);
    }

    public static String compute(BaseQuestFile file, RegistryAccess registryAccess) {
        if (file == null) {
            return "unavailable";
        }
        RegistryFriendlyByteBuf payload = new RegistryFriendlyByteBuf(Unpooled.buffer(), registryAccess);
        try {
            file.writeNetDataFull(payload);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = new byte[payload.writerIndex()];
            payload.getBytes(0, bytes);
            digest.update(bytes);
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        } finally {
            payload.release();
        }
    }
}
