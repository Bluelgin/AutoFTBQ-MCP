package dev.autoftbq.mcp.compat.ftbq.v2101;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.autoftbq.mcp.compat.ftbq.FtbqClientAdapter;

public enum FTBQ2101Adapter implements FtbqClientAdapter {
    INSTANCE;

    @Override public String generation() { return "2101"; }

    @Override public JsonObject capabilities() {
        JsonObject result = new JsonObject();
        result.addProperty("status", "ok");
        result.addProperty("generation", generation());
        JsonArray features = new JsonArray();
        for (String feature : new String[]{
                "quest_read", "selection_context", "runtime_task_types", "runtime_reward_types",
                "runtime_type_defaults", "registry_evidence", "recipes", "server_resources",
                "revision_guard", "atomic_batches", "rollback", "undo", "idempotent_proposals"
        }) features.add(feature);
        result.add("features", features);
        return result;
    }

    @Override public JsonObject context() { return FTBQ2101ReadService.context(); }
    @Override public JsonObject book() { return FTBQ2101ReadService.book(); }
    @Override public JsonObject chapter(String id) { return FTBQ2101ReadService.chapter(id); }
    @Override public JsonObject quest(String id) { return FTBQ2101ReadService.quest(id); }
    @Override public JsonObject object(String id) { return FTBQ2101ReadService.object(id); }
    @Override public JsonObject query(String name, JsonObject arguments) { return FTBQ2101QueryExecutor.execute(name, arguments); }
    @Override public JsonObject listTypes(String kind) { return FTBQ2101TypeCatalog.list(kind); }
    @Override public JsonObject typeSchema(String kind, String typeId) { return FTBQ2101TypeCatalog.schema(kind, typeId); }
}
