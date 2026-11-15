package example.property.domain;

import java.util.List;

public record DeletionDecision(String userId, List<String> orderedActions, int localRecordsPlanned) {
    public DeletionDecision {
        orderedActions = List.copyOf(orderedActions);
    }
}
