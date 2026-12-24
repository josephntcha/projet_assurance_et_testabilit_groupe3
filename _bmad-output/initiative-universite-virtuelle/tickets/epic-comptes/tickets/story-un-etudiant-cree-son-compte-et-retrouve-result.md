---
title: "Un étudiant crée son compte et retrouve son mot de passe"
ticket: "1"
status: built
interactive: false
review: "medium"
baseline_revision: "NO_VCS"
---

# Résultat

Code : `src/main/java/bj/uac/ifri/uv/compte/CompteService.java`, `src/main/java/bj/uac/ifri/uv/compte/ConfirmationService.java`, `src/main/java/bj/uac/ifri/uv/compte/InscriptionEtudiant.java`, `src/main/java/bj/uac/ifri/uv/compte/OubliMotDePasse.java`, `src/main/java/bj/uac/ifri/uv/compte/MotDePasseService.java`, `src/main/java/bj/uac/ifri/uv/compte/LiensCompte.java`, `src/main/java/bj/uac/ifri/uv/commun/Jetons.java`

## Verification & AC Proof

| ID | Implementation | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| EF-01 | `src/main/java/bj/uac/ifri/uv/compte/CompteService.java`, `src/main/java/bj/uac/ifri/uv/compte/ConfirmationService.java` | CT-01, CT-02, CT-03 | CT-01 : réussi; CT-02 : réussi; CT-03 : réussi |
| EF-23 | `src/main/java/bj/uac/ifri/uv/compte/CompteService.java`, `src/main/java/bj/uac/ifri/uv/compte/ConfirmationService.java` | CT-09 | CT-09 : réussi |
| RG-35 | `src/main/java/bj/uac/ifri/uv/compte/CompteService.java`, `src/main/java/bj/uac/ifri/uv/compte/ConfirmationService.java` | CT-09, CT-10, CT-11, CT-12 | CT-09 : réussi; CT-10 : réussi; CT-11 : réussi; CT-12 : réussi |
| ENF-01 | `src/main/java/bj/uac/ifri/uv/compte/CompteService.java`, `src/main/java/bj/uac/ifri/uv/compte/ConfirmationService.java` | CT-04 | CT-04 : réussi |

Détail de chaque essai : `documentation/qualite/table-des-resultats.md`.

## Review

Relecture unique de l’ensemble du code, voir `documentation/qualite/anomalies.md`.
