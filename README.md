# PayGuard Event Schemas

Versioned Avro contracts for events crossing the Kafka boundary. Producers and consumers compile against the published Java artifact and must pass backward-compatibility checks before merging a schema change.

## Subject naming

Each Kafka topic maps to one Schema Registry subject using Confluent's default strategy:

| Topic | Subject | Record |
|---|---|---|
| `payment.created` | `payment.created-value` | `PaymentCreated` |
| `payment.completed` | `payment.completed-value` | `PaymentCompleted` |
| `payment.failed` | `payment.failed-value` | `PaymentFailed` |
| `payment.held` | `payment.held-value` | `PaymentHeld` |
| `fraud.alert.high` | `fraud.alert.high-value` | `FraudAlert` |
| `fraud.alert.medium` | `fraud.alert.medium-value` | `FraudAlert` |
| `reconciliation.completed` | `reconciliation.completed-value` | `ReconciliationCompleted` |

Compatibility mode is **BACKWARD** on every subject: a consumer upgraded to the latest schema can still read payloads written with the previous version. Only additive changes (new optional fields with defaults) are allowed within a major version.

Golden schemas under `src/test/resources/golden/` represent the last released version. CI fails if a field is removed or Avro reports the change as incompatible.

## Build

```bash
mvn verify
```

Generated classes land in `target/generated-sources/avro` and are packaged as `com.payguard:event-schemas:<version>`.

## Dependency

After installing locally (`mvn install`) or resolving from GitHub Packages:

```xml
<dependency>
  <groupId>com.payguard</groupId>
  <artifactId>event-schemas</artifactId>
  <version>0.1.0</version>
</dependency>
```

Partition keys must always be `merchant_id` for tenant isolation.

## Release

Tag with `v*` (for example `v0.1.0`). The release workflow publishes the jar to GitHub Packages. Bump golden schemas in the same release PR when the contract changes.
