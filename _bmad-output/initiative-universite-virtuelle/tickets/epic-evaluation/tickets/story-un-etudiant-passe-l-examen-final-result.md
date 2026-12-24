---
title: "Un étudiant passe l’examen final"
ticket: "1"
status: built
interactive: false
review: "medium"
baseline_revision: "NO_VCS"
---

# Résultat

Code : `src/main/java/bj/uac/ifri/uv/evaluation/ExamenService.java`, `src/main/java/bj/uac/ifri/uv/evaluation/TentativeService.java`, `src/main/java/bj/uac/ifri/uv/evaluation/EtatExamen.java`, `src/main/java/bj/uac/ifri/uv/evaluation/QuestionService.java`

## Verification & AC Proof

| ID | Implementation | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| EF-14 | `src/main/java/bj/uac/ifri/uv/evaluation/ExamenService.java`, `src/main/java/bj/uac/ifri/uv/evaluation/TentativeService.java` | CT-28, CT-29 | CT-28 : réussi; CT-29 : réussi |
| EF-15 | `src/main/java/bj/uac/ifri/uv/evaluation/ExamenService.java`, `src/main/java/bj/uac/ifri/uv/evaluation/TentativeService.java` | CT-28, CT-30 | CT-28 : réussi; CT-30 : réussi |
| RG-15 | `src/main/java/bj/uac/ifri/uv/evaluation/ExamenService.java`, `src/main/java/bj/uac/ifri/uv/evaluation/TentativeService.java` | CT-27 | CT-27 : réussi |
| RG-16 | `src/main/java/bj/uac/ifri/uv/evaluation/ExamenService.java`, `src/main/java/bj/uac/ifri/uv/evaluation/TentativeService.java` | CT-31, CT-36 | CT-31 : réussi; CT-36 : réussi |
| RG-17 | `src/main/java/bj/uac/ifri/uv/evaluation/ExamenService.java`, `src/main/java/bj/uac/ifri/uv/evaluation/TentativeService.java` | CT-32, CT-38 | CT-32 : réussi; CT-38 : réussi |
| RG-33 | `src/main/java/bj/uac/ifri/uv/evaluation/ExamenService.java`, `src/main/java/bj/uac/ifri/uv/evaluation/TentativeService.java` | CT-32, CT-33 | CT-32 : réussi; CT-33 : réussi |
| RG-36 | `src/main/java/bj/uac/ifri/uv/evaluation/ExamenService.java`, `src/main/java/bj/uac/ifri/uv/evaluation/TentativeService.java` | CT-34, CT-35, CT-36, CT-37 | CT-34 : réussi; CT-35 : réussi; CT-36 : réussi; CT-37 : réussi |
| INV-3 | `src/main/java/bj/uac/ifri/uv/evaluation/ExamenService.java`, `src/main/java/bj/uac/ifri/uv/evaluation/TentativeService.java` | CT-28, CT-30 | CT-28 : réussi; CT-30 : réussi |
| INV-4 | `src/main/java/bj/uac/ifri/uv/evaluation/ExamenService.java`, `src/main/java/bj/uac/ifri/uv/evaluation/TentativeService.java` | CT-31, CT-36 | CT-31 : réussi; CT-36 : réussi |

Détail de chaque essai : `documentation/qualite/table-des-resultats.md`.

## Review

Relecture unique de l’ensemble du code, voir `documentation/qualite/anomalies.md`.
