# screening - PreCheck migration (Phase 1)

This module now hosts the **PreCheck compatibility APIs** in a DDD-oriented structure.

## Scope in this phase

- Keep legacy REST contracts under `/api/v1/prechecks/*/compat`
- Keep legacy SOAP passthrough behavior to NIA services
- Introduce DDD layering (application ports/use-case + infrastructure adapter)
- Kafka is intentionally deferred to phase 2

## Detailed guide

- Chinese architecture guide: [`SCREENING_DETAILED_GUIDE_ZH.md`](./SCREENING_DETAILED_GUIDE_ZH.md)
- Kafka test console page: `/kafka-test.html`

## Package layout

- `com.mitac.screening.precheck.application.port.in` - use-case interfaces
- `com.mitac.screening.precheck.application.port.out` - outbound port interfaces
- `com.mitac.screening.precheck.application.service` - application service implementation
- `com.mitac.screening.precheck.infrastructure.legacyws` - Axis-based adapter
- `com.mitac.screening.precheck.interfaces.rest` - REST controller + exception handler
- `com.mitac.PreCheck.*` - migrated compatibility DTO/config/core SOAP services

## Endpoints

- `POST /api/v1/prechecks/entry-check/compat`
- `POST /api/v1/prechecks/exit-check/compat`
- `POST /api/v1/prechecks/accurate-match/compat`
- `POST /api/v1/prechecks/acc-match-out/compat`
- `POST /api/v1/prechecks/fz-match-out/compat`
- `POST /api/v1/prechecks/fuzzy-match/compat`
- `POST /api/v1/prechecks/txn-nia-check/compat`
- `POST /api/v1/prechecks/pre-check/compat`
- `POST /api/v1/prechecks/pre-fuzzy-match/compat`

## Build and test

```powershell
cd C:\wei_eclipse202309_workspace2\re-kafka\screening
.\mvnw.cmd -DskipTests compile
.\mvnw.cmd test
```

## Notes

- Java 25 is required (`pom.xml` uses `java.version=25`).
- Legacy Axis stubs are included for compatibility; `APPOutSenderCallable.java` is excluded from compile.
- Kafka entry flow now also mirrors OnewayServEDI's `AppMultiCitizen` insert when `accurateMatchResponse.multiCitizens()` is present.
- Kafka blacklist/whitelist hits now also mirror OnewayServEDI's `AppPassengerPermitRecord` insert.
- Kafka entry/exit flows now update `AppPersonInOutRecord` with `txn`, `DocNumber`, and `UpdateDate` once gate `txn` is available.
