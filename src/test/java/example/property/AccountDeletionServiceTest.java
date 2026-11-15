package example.property;

import example.property.domain.DeletionDecision;
import example.property.domain.DeletionRequest;
import example.property.service.AccountDeletionService;
import java.util.List;

public final class AccountDeletionServiceTest {
    public static void main(String[] args) throws Exception {
        DeletionRequest request = new DeletionRequest("tenant-42", "key-17", List.of("m1"), List.of("d1", "d2"), List.of("r1"));
        DeletionDecision result = new AccountDeletionService(null).plan(request, false);
        if (result.localRecordsPlanned() != 4) throw new AssertionError("all property data categories must be planned");
        if (!result.orderedActions().get(0).startsWith("revoke session")) throw new AssertionError("sessions come first");
        if (!result.orderedActions().get(2).startsWith("revoke account key")) throw new AssertionError("account key follows sessions");
        if (!result.orderedActions().get(3).startsWith("plan local cleanup")) throw new AssertionError("local cleanup is explicit");
        System.out.println("AccountDeletionServiceTest passed");
    }
}
