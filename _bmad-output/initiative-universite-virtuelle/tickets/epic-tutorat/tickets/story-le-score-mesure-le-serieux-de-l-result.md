---
title: "Le score mesure le sérieux de l’étudiant"
ticket: "4"
status: built
interactive: false
review: "medium"
baseline_revision: "NO_VCS"
---

# Résultat

Code : `src/main/java/bj/uac/ifri/uv/tutorat/ScoreService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/DisciplineService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/AbsenceService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/SeancesEnseignant.java`

## Verification & AC Proof

| ID | Implementation | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| EF-20 | `src/main/java/bj/uac/ifri/uv/tutorat/ScoreService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/DisciplineService.java` | CT-66 | CT-66 : réussi |
| EF-21 | `src/main/java/bj/uac/ifri/uv/tutorat/ScoreService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/DisciplineService.java` | CT-58, CT-59 | CT-58 : réussi; CT-59 : réussi |
| RG-22 | `src/main/java/bj/uac/ifri/uv/tutorat/ScoreService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/DisciplineService.java` | CT-57 | CT-57 : réussi |
| RG-23 | `src/main/java/bj/uac/ifri/uv/tutorat/ScoreService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/DisciplineService.java` | CT-58 | CT-58 : réussi |
| RG-24 | `src/main/java/bj/uac/ifri/uv/tutorat/ScoreService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/DisciplineService.java` | CT-62, CT-63 | CT-62 : réussi; CT-63 : réussi |
| RG-25 | `src/main/java/bj/uac/ifri/uv/tutorat/ScoreService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/DisciplineService.java` | CT-64 | CT-64 : réussi |
| RG-34 | `src/main/java/bj/uac/ifri/uv/tutorat/ScoreService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/DisciplineService.java` | CT-65 | CT-65 : réussi |
| RG-37 | `src/main/java/bj/uac/ifri/uv/tutorat/ScoreService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/DisciplineService.java` | CT-60, CT-61 | CT-60 : réussi; CT-61 : réussi |
| INV-4 | `src/main/java/bj/uac/ifri/uv/tutorat/ScoreService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/DisciplineService.java` | CT-57, CT-64 | CT-57 : réussi; CT-64 : réussi |

Détail de chaque essai : `documentation/qualite/table-des-resultats.md`.

## Review

Relecture unique de l’ensemble du code, voir `documentation/qualite/anomalies.md`.
