package example.property.service;

import example.property.domain.DeletionDecision;
import example.property.domain.DeletionRequest;
import example.property.infra.InfraiAccountClient;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class AccountDeletionService {
    private final InfraiAccountClient client;

    public AccountDeletionService(InfraiAccountClient client) { this.client = client; }

    public DeletionDecision plan(DeletionRequest request, boolean execute) throws IOException, InterruptedException {
        List<String> actions = new ArrayList<>();
        List<String> sessions = execute ? client.listSessions(request.userId()) : List.of("session-preview-1", "session-preview-2");
        for (String session : sessions) {
            if (execute) client.revokeSession(session, "delete-" + request.userId());
            actions.add("revoke session " + session);
        }
        if (execute) client.revokeAccountKey(request.keyId());
        actions.add("revoke account key " + request.keyId());
        int records = request.maintenanceRequests().size() + request.tenantDocuments().size() + request.inspectionReminders().size();
        actions.add("plan local cleanup for maintenance requests, tenant documents, and inspection reminders");
        return new DeletionDecision(request.userId(), actions, records);
    }
}
