---
title: "Un enseignant dépose sa demande et l’administrateur décide"
ticket: "2"
status: built
interactive: false
review: "medium"
baseline_revision: "NO_VCS"
---

# Résultat

Code : `src/main/java/bj/uac/ifri/uv/compte/DemandeService.java`, `src/main/java/bj/uac/ifri/uv/compte/DepotDiplomes.java`, `src/main/java/bj/uac/ifri/uv/compte/DecisionService.java`, `src/main/java/bj/uac/ifri/uv/compte/DiplomeService.java`, `src/main/java/bj/uac/ifri/uv/compte/DroitPublier.java`

## Verification & AC Proof

| ID | Implementation | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| EF-02 | `src/main/java/bj/uac/ifri/uv/compte/DemandeService.java`, `src/main/java/bj/uac/ifri/uv/compte/DecisionService.java` | CT-05 | CT-05 : réussi |
| EF-03 | `src/main/java/bj/uac/ifri/uv/compte/DemandeService.java`, `src/main/java/bj/uac/ifri/uv/compte/DecisionService.java` | CT-06 | CT-06 : réussi |
| RG-01 | `src/main/java/bj/uac/ifri/uv/compte/DemandeService.java`, `src/main/java/bj/uac/ifri/uv/compte/DecisionService.java` | CT-05 | CT-05 : réussi |
| RG-02 | `src/main/java/bj/uac/ifri/uv/compte/DemandeService.java`, `src/main/java/bj/uac/ifri/uv/compte/DecisionService.java` | CT-07, CT-08 | CT-07 : réussi; CT-08 : réussi |
| ENF-04 | `src/main/java/bj/uac/ifri/uv/compte/DemandeService.java`, `src/main/java/bj/uac/ifri/uv/compte/DecisionService.java` | CT-80 | CT-80 : réussi |
| INV-2 | `src/main/java/bj/uac/ifri/uv/compte/DemandeService.java`, `src/main/java/bj/uac/ifri/uv/compte/DecisionService.java` | CT-80 | CT-80 : réussi |

Détail de chaque essai : `documentation/qualite/table-des-resultats.md`.

## Review

Relecture unique de l’ensemble du code, voir `documentation/qualite/anomalies.md`.
