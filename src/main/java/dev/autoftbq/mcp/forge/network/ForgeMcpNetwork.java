package dev.autoftbq.mcp.forge.network;

import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import dev.autoftbq.mcp.platform.ServerSecurityState;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public final class ForgeMcpNetwork {
    private static final String VERSION = "3";
    private static final Map<String, CompletableFuture<String>> DATA = new ConcurrentHashMap<>();
    private static final Map<String, CompletableFuture<ServerSecurityState>> PROBES =
            new ConcurrentHashMap<>();
    private static final Map<String, CompletableFuture<ProposalApplyResponse>> APPLICATIONS =
            new ConcurrentHashMap<>();
    private static final Map<String, CompletableFuture<ProposalUndoResponse>> UNDOS =
            new ConcurrentHashMap<>();
    

    private ForgeMcpNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(VERSION);
        registrar.playToServer(GameDataRequest.TYPE, GameDataRequest.STREAM_CODEC, GameDataRequest::handle);
        registrar.playToClient(GameDataResponse.TYPE, GameDataResponse.STREAM_CODEC, GameDataResponse::handle);
        registrar.playToServer(SecurityProbeRequest.TYPE, SecurityProbeRequest.STREAM_CODEC, SecurityProbeRequest::handle);
        registrar.playToClient(SecurityProbeResponse.TYPE, SecurityProbeResponse.STREAM_CODEC, SecurityProbeResponse::handle);
        registrar.playToServer(ProposalApplyRequest.TYPE, ProposalApplyRequest.STREAM_CODEC, ProposalApplyRequest::handle);
        registrar.playToClient(ProposalApplyResponse.TYPE, ProposalApplyResponse.STREAM_CODEC, ProposalApplyResponse::handle);
        registrar.playToServer(ProposalUndoRequest.TYPE, ProposalUndoRequest.STREAM_CODEC, ProposalUndoRequest::handle);
        registrar.playToClient(ProposalUndoResponse.TYPE, ProposalUndoResponse.STREAM_CODEC, ProposalUndoResponse::handle);
    }

    public static CompletableFuture<ServerSecurityState> probeServer() {
        String nonce = UUID.randomUUID().toString();
        CompletableFuture<ServerSecurityState> future = new CompletableFuture<>();
        PROBES.put(nonce, future);
        PacketDistributor.sendToServer(new SecurityProbeRequest(nonce));
        return future.orTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
                .whenComplete((ignored, error) -> PROBES.remove(nonce));
    }

    public static CompletableFuture<String> queryData(String arguments) {
        String nonce = UUID.randomUUID().toString();
        var future = new CompletableFuture<String>();
        DATA.put(nonce, future);
        PacketDistributor.sendToServer(new GameDataRequest(nonce, arguments));
        return future.orTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
                .whenComplete((ignored, error) -> DATA.remove(nonce));
    }

    static void completeData(GameDataResponse response) {
        var future = DATA.get(response.nonce());
        if (future != null) future.complete(response.result());
    }

    static void completeProbe(SecurityProbeResponse response) {
        CompletableFuture<ServerSecurityState> future = PROBES.get(response.nonce());
        if (future != null) {
            future.complete(new ServerSecurityState(
                    response.canEdit(), response.bookRevision()
            ));
        }
    }

    public static CompletableFuture<ProposalApplyResponse> applyProposal(
            String proposalId, String expectedRevision, String operationsJson) {
        String requestId = UUID.randomUUID().toString();
        CompletableFuture<ProposalApplyResponse> future = new CompletableFuture<>();
        APPLICATIONS.put(requestId, future);
        PacketDistributor.sendToServer(new ProposalApplyRequest(
                requestId, proposalId, expectedRevision, operationsJson));
        return future.orTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .whenComplete((ignored, error) -> APPLICATIONS.remove(requestId));
    }

    static void completeApply(ProposalApplyResponse response) {
        CompletableFuture<ProposalApplyResponse> future = APPLICATIONS.get(response.requestId());
        if (future != null) future.complete(response);
    }

    public static CompletableFuture<ProposalUndoResponse> undoProposal(
            String proposalId, String expectedRevision) {
        String requestId = UUID.randomUUID().toString();
        CompletableFuture<ProposalUndoResponse> future = new CompletableFuture<>();
        UNDOS.put(requestId, future);
        PacketDistributor.sendToServer(new ProposalUndoRequest(requestId, proposalId, expectedRevision));
        return future.orTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .whenComplete((ignored, error) -> UNDOS.remove(requestId));
    }

    static void completeUndo(ProposalUndoResponse response) {
        CompletableFuture<ProposalUndoResponse> future = UNDOS.get(response.requestId());
        if (future != null) future.complete(response);
    }
}
