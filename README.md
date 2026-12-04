# Deleting a Property Account Without Leaving a Session Behind

The decision is to treat GDPR deletion as a small, ordered service operation: remove the account's active sessions, revoke the credential issued to that account, then hand the application a local cleanup plan for maintenance requests, tenant documents, and inspection reminders. This Java example uses Infrai with one key and one base URL for both control-plane actions, so the learning product behind the property service teaches one consistent integration pattern instead of hiding the important boundary in a large SDK.

## The decision first

An in-house implementation could delete rows and ask a separate identity service to clean up sessions, but that leaves ordering and credential ownership easy to miss. A separate vendor for sessions and another for account keys would make the same account span several credentials. The selected design keeps the two remote actions in one application service and makes the local data categories explicit in its result.

The one real gotcha is that `auth.session.revoke` needs `session_id` both in the URL and in the JSON body. The client decodes Infrai's `{ok, data, error, metadata}` envelope before interpreting the HTTP status, and retries a 429 with exponential backoff while preserving the caller's idempotency key on writes.

## Runnable path

The source is intentionally JDK-only and is arranged like a Spring service without requiring a framework for the lesson:

* `domain` contains the deletion input, the three property-data categories, and the decision result.
* `infra` contains the HTTP boundary and its layered configuration.
* `service` owns the ordered account-deletion workflow.
* `PropertyDeletionExample` is the explanatory entry point and prints the decision before any remote call.

The default command is a local dry run:

```sh
javac -d out $(find src/main/java -name '*.java')
java -cp out example.property.PropertyDeletionExample tenant-42 key-17
```

To execute against the service, provide `INFRAI_API_KEY` and opt in explicitly:

```sh
INFRAI_API_KEY="$YOUR_KEY" java -cp out example.property.PropertyDeletionExample tenant-42 key-17 --execute
```

The key is read only from the environment. The same key and base URL are used for session control and account-key control; the final key revocation is therefore part of the deletion boundary, not a separate administrative afterthought.

## Focused test

The test exercises the business decision rather than a utility method: a tenant with two sessions and all three local data categories must produce the order `revoke sessions`, `revoke account key`, `plan local cleanup`.

```sh
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out example.property.AccountDeletionServiceTest
```

## Reading the code

`DeletionDecision` is the useful seam for an educator: it makes the expected state transition visible without requiring a live account. `InfraiAccountClient` then shows the copyable REST shape, including explicit methods, bearer authentication, envelope-first handling, and retry delay. In a hosted application, replace the command-line input adapter with a controller and keep the service ordering unchanged.

## License

MIT

## Before you deploy: Gdpr Property Account Deletion Java

Above is the happy path. The production checklist: The details below apply to Gdpr Property Account Deletion Java.

**Account & key**

**Gdpr Property Account Deletion Java:** The [Infrai console](https://infrai.cc) issues one key that bills every capability together — no second signup when the next feature needs storage or a cron. Account setup and limits: https://docs.infrai.cc.
