---
title: "L’administrateur range les cours et le visiteur les parcourt"
ticket: "2"
status: built
interactive: false
review: "medium"
baseline_revision: "NO_VCS"
---

# Résultat

Code : `src/main/java/bj/uac/ifri/uv/catalogue/ArborescenceService.java`, `src/main/java/bj/uac/ifri/uv/catalogue/CursusService.java`, `src/main/java/bj/uac/ifri/uv/catalogue/CompositionCursus.java`, `src/main/java/bj/uac/ifri/uv/catalogue/CatalogueService.java`, `src/main/java/bj/uac/ifri/uv/catalogue/CoursPublieService.java`

## Verification & AC Proof

| ID | Implementation | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| EF-04 | `src/main/java/bj/uac/ifri/uv/catalogue/ArborescenceService.java`, `src/main/java/bj/uac/ifri/uv/catalogue/CursusService.java` | CT-16 | CT-16 : réussi |
| EF-06 | `src/main/java/bj/uac/ifri/uv/catalogue/ArborescenceService.java`, `src/main/java/bj/uac/ifri/uv/catalogue/CursusService.java` | CT-16, CT-17 | CT-16 : réussi; CT-17 : réussi |
| EF-07 | `src/main/java/bj/uac/ifri/uv/catalogue/ArborescenceService.java`, `src/main/java/bj/uac/ifri/uv/catalogue/CursusService.java` | CT-18 | CT-18 : réussi |
| RG-03 | `src/main/java/bj/uac/ifri/uv/catalogue/ArborescenceService.java`, `src/main/java/bj/uac/ifri/uv/catalogue/CursusService.java` | CT-16 | CT-16 : réussi |
| RG-29 | `src/main/java/bj/uac/ifri/uv/catalogue/ArborescenceService.java`, `src/main/java/bj/uac/ifri/uv/catalogue/CursusService.java` | CT-18 | CT-18 : réussi |
| RG-39 | `src/main/java/bj/uac/ifri/uv/catalogue/ArborescenceService.java`, `src/main/java/bj/uac/ifri/uv/catalogue/CursusService.java` | CT-19 | CT-19 : réussi |

Détail de chaque essai : `documentation/qualite/table-des-resultats.md`.

## Review

Relecture unique de l’ensemble du code, voir `documentation/qualite/anomalies.md`.
