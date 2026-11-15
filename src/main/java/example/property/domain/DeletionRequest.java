package example.property.domain;

import java.util.List;

public record DeletionRequest(String userId, String keyId, List<String> maintenanceRequests,
                              List<String> tenantDocuments, List<String> inspectionReminders) {
    public DeletionRequest {
        if (userId == null || userId.isBlank() || keyId == null || keyId.isBlank()) {
            throw new IllegalArgumentException("userId and keyId are required");
        }
        maintenanceRequests = List.copyOf(maintenanceRequests);
        tenantDocuments = List.copyOf(tenantDocuments);
        inspectionReminders = List.copyOf(inspectionReminders);
    }
}
