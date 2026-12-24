---
title: "Un étudiant réserve et annule une séance"
ticket: "2"
status: built
interactive: false
review: "medium"
baseline_revision: "NO_VCS"
---

# Résultat

Code : `src/main/java/bj/uac/ifri/uv/tutorat/ReservationService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AnnulationService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/DroitReserver.java`, `src/main/java/bj/uac/ifri/uv/tutorat/PreparationReservation.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AvisSeance.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AgendaService.java`, `src/main/resources/db/migration`

## Verification & AC Proof

| ID | Implementation | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| EF-17 | `src/main/java/bj/uac/ifri/uv/tutorat/ReservationService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AnnulationService.java` | CT-47, CT-48 | CT-47 : réussi; CT-48 : réussi |
| EF-18 | `src/main/java/bj/uac/ifri/uv/tutorat/ReservationService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AnnulationService.java` | CT-52, CT-53 | CT-52 : réussi; CT-53 : réussi |
| RG-18 | `src/main/java/bj/uac/ifri/uv/tutorat/ReservationService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AnnulationService.java` | CT-49 | CT-49 : réussi |
| RG-19 | `src/main/java/bj/uac/ifri/uv/tutorat/ReservationService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AnnulationService.java` | CT-50, CT-51 | CT-50 : réussi; CT-51 : réussi |
| RG-20 | `src/main/java/bj/uac/ifri/uv/tutorat/ReservationService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AnnulationService.java` | CT-52 | CT-52 : réussi |
| RG-38 | `src/main/java/bj/uac/ifri/uv/tutorat/ReservationService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AnnulationService.java` | CT-56 | CT-56 : réussi |
| ENF-05 | `src/main/java/bj/uac/ifri/uv/tutorat/ReservationService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AnnulationService.java` | CT-49 | CT-49 : réussi |
| INV-1 | `src/main/java/bj/uac/ifri/uv/tutorat/ReservationService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AnnulationService.java` | CT-49 | CT-49 : réussi |
| OKR-1 | documentation/qualite/mesures.md | CT-49, à chaque ./mvnw verify | 0 (CT-49) |

Détail de chaque essai : `documentation/qualite/table-des-resultats.md`.

## Review

Relecture unique de l’ensemble du code, voir `documentation/qualite/anomalies.md`.
