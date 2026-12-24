---
title: "Les emails partent, même après une panne"
ticket: "2"
status: built
interactive: false
review: "medium"
baseline_revision: "NO_VCS"
---

# Résultat

Code : `src/main/java/bj/uac/ifri/uv/notification/Expedition.java`, `src/main/java/bj/uac/ifri/uv/tutorat/RappelService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/Planificateur.java`

## Verification & AC Proof

| ID | Implementation | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| NOTIF-01 | `src/main/java/bj/uac/ifri/uv/notification/Expedition.java`, `src/main/java/bj/uac/ifri/uv/tutorat/RappelService.java` | CT-71, CT-72, CT-73, CT-74, CT-75 | CT-71 : réussi; CT-72 : réussi; CT-73 : réussi; CT-74 : réussi; CT-75 : réussi |
| EQ-06 | `src/main/java/bj/uac/ifri/uv/notification/Expedition.java`, `src/main/java/bj/uac/ifri/uv/tutorat/RappelService.java` | CT-70, CT-76 | CT-70 : réussi; CT-76 : réussi |

Détail de chaque essai : `documentation/qualite/table-des-resultats.md`.

## Review

Relecture unique de l’ensemble du code, voir `documentation/qualite/anomalies.md`.
