package example.property;

import example.property.domain.DeletionDecision;
import example.property.domain.DeletionRequest;
import example.property.infra.InfraiAccountClient;
import example.property.infra.InfraiConfig;
import example.property.service.AccountDeletionService;
import java.util.List;

public final class PropertyDeletionExample {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) throw new IllegalArgumentException("usage: PropertyDeletionExample USER_ID KEY_ID [--execute]");
        boolean execute = args.length == 3 && "--execute".equals(args[2]);
        DeletionRequest request = new DeletionRequest(args[0], args[1], List.of("maintenance-18"), List.of("lease-4", "id-9"), List.of("inspection-7"));
        AccountDeletionService service = execute
                ? new AccountDeletionService(new InfraiAccountClient(InfraiConfig.fromEnvironment()))
                : new AccountDeletionService(null);
        DeletionDecision decision = service.plan(request, execute);
        System.out.println("account=" + decision.userId() + " localRecordsPlanned=" + decision.localRecordsPlanned());
        decision.orderedActions().forEach(action -> System.out.println("- " + action));
    }
}
