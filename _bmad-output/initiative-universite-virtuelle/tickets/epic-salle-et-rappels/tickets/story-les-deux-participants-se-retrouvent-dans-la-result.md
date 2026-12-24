---
title: "Les deux participants se retrouvent dans la salle"
ticket: "1"
status: built
interactive: false
review: "medium"
baseline_revision: "NO_VCS"
---

# Résultat

Code : `src/main/java/bj/uac/ifri/uv/tutorat/SalleService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/PorteSalle.java`, `src/main/java/bj/uac/ifri/uv/video/FournisseurVideo.java`, `src/main/java/bj/uac/ifri/uv/video/VideoJaas.java`, `src/main/java/bj/uac/ifri/uv/video/VideoSimulee.java`

## Verification & AC Proof

| ID | Implementation | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| EF-22 | `src/main/java/bj/uac/ifri/uv/tutorat/SalleService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/PorteSalle.java` | CT-69 | CT-69 : NOT VERIFIED avec JaaS ; salle simulée : réussi sous Chrome et Firefox |
| RG-26 | `src/main/java/bj/uac/ifri/uv/tutorat/SalleService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/PorteSalle.java` | CT-68 | CT-68 : réussi |
| RG-27 | `src/main/java/bj/uac/ifri/uv/tutorat/SalleService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/PorteSalle.java` | CT-67 | CT-67 : réussi |
| INV-2 | `src/main/java/bj/uac/ifri/uv/tutorat/SalleService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/PorteSalle.java` | CT-68 | CT-68 : réussi |
| INV-4 | `src/main/java/bj/uac/ifri/uv/tutorat/SalleService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/PorteSalle.java` | CT-67 | CT-67 : réussi |
| INV-5 | `src/main/java/bj/uac/ifri/uv/tutorat/SalleService.java`, `src/main/java/bj/uac/ifri/uv/tutorat/PorteSalle.java` | CT-69 | Relecture : seul le module video importe le fournisseur. NOT VERIFIED avec JaaS |

Détail de chaque essai : `documentation/qualite/table-des-resultats.md`.

## Review

Relecture unique de l’ensemble du code, voir `documentation/qualite/anomalies.md`.
