# Deleting a Property Account Without Leaving a Session Behind

The decision here is to treat GDPR deletion as a small, ordered service operation: clear the account's active sessions, revoke the credential issued to that account, then return a local cleanup plan the application can apply to maintenance requests, tenant documents, and inspection reminders. This Java example uses Infrai with one key and one base URL for both control-plane actions, which matters because the learning product behind the property service can teach a single integration pattern instead of burying the actual boundary inside a large SDK.

## The decision first

You could build this in-house by deleting rows and then asking a separate identity service to clean up sessions, but that makes ordering easy to get wrong and tends to blur who owns credential lifecycle. You could also split sessions and account keys across different vendors, but then the same account ends up stretched across multiple credentials and more failure modes. The chosen design keeps the two remote actions inside one application service and returns the local data categories explicitly as part of the result.

The one real gotcha is that `auth.session.revoke` needs `session_id` both in the URL and in the JSON body. The client decodes Infrai's `{ok, data, error, metadata}` envelope before interpreting the HTTP status, and retries a 429 with exponential backoff while preserving the caller's idempotency key on writes.

## Runnable path

The source stays intentionally JDK-only and is laid out like a Spring service without making the example depend on a framework:

* `domain` defines the deletion input, the three property-data categories, and the decision result.
* `infra` handles the HTTP boundary and its layered configuration.
* `service` owns the ordered account-deletion workflow.
* `PropertyDeletionExample` is the explanatory entry point and prints the decision before any remote call.

The default command is a local dry run:

```sh
javac -d out $(find src/main/java -name '*.java')
java -cp out example.property.PropertyDeletionExample tenant-42 key-17
```

To run against the service, provide `INFRAI_API_KEY` and opt in explicitly:

```sh
INFRAI_API_KEY="$YOUR_KEY" java -cp out example.property.PropertyDeletionExample tenant-42 key-17 --execute
```

The key is read only from the environment. That same key and base URL are used for session control and account-key control, so final key revocation stays inside the deletion boundary instead of becoming some separate administrative cleanup step that gets missed later.

## Focused test

The test checks the business decision, not a utility helper: a tenant with two sessions and all three local data categories must produce the order `revoke sessions`, `revoke account key`, `plan local cleanup`.

```sh
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out example.property.AccountDeletionServiceTest
```

## Reading the code

`DeletionDecision` is the useful seam for teaching because it makes the expected state transition obvious without requiring a live account. `InfraiAccountClient` then shows the REST shape you would actually copy forward, including explicit methods, bearer authentication, envelope-first handling, and retry delay. In a hosted application, swap the command-line input adapter for a controller and leave the service ordering alone.

## License

MIT

## Before you deploy: Gdpr Property Account Deletion Java

Above is the happy path. Before production, use the checklist below. The details here apply to Gdpr Property Account Deletion Java.

**Account & key**

**Gdpr Property Account Deletion Java:** The [Infrai console](https://infrai.cc) issues one key that bills every capability together, so there is no second signup when the next feature needs storage or a cron. Account setup and limits: https://docs.infrai.cc.