package dev.autoftbq.mcp.compat.ftbq.v2101;

import dev.autoftbq.mcp.compat.ftbq.FtbqAdapterProvider;
import dev.autoftbq.mcp.compat.ftbq.FtbqClientAdapter;

public final class FTBQ2101AdapterProvider implements FtbqAdapterProvider {
    @Override public String generation() { return "2101"; }

    @Override
    public boolean supports(String ftbqVersion) {
        return ftbqVersion != null && ftbqVersion.startsWith("2101.");
    }

    @Override
    public FtbqClientAdapter adapter() {
        return FTBQ2101Adapter.INSTANCE;
    }
}
