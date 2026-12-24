---
title: "L’application résiste aux accès interdits et aux attaques"
ticket: "1"
status: built
interactive: false
review: "medium"
baseline_revision: "NO_VCS"
---

# Résultat

Code : `src/main/java/bj/uac/ifri/uv/commun/Securite.java`, `src/main/java/bj/uac/ifri/uv/commun/Erreurs.java`, `src/main/resources/db/migration`

## Verification & AC Proof

| ID | Implementation | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| ENF-02 | `src/main/java/bj/uac/ifri/uv/commun/Securite.java`, `src/main/java/bj/uac/ifri/uv/commun/Erreurs.java` | CT-77, CT-78, CT-79 | CT-77 : réussi; CT-78 : réussi; CT-79 : réussi |
| ENF-03 | `src/main/java/bj/uac/ifri/uv/commun/Securite.java`, `src/main/java/bj/uac/ifri/uv/commun/Erreurs.java` | CT-81, CT-82, CT-83 | CT-81 : réussi; CT-82 : réussi; CT-83 : réussi |
| ENF-06 | `src/main/java/bj/uac/ifri/uv/commun/Securite.java`, `src/main/java/bj/uac/ifri/uv/commun/Erreurs.java` | CT-84 | CT-84 : réussi |
| INV-2 | `src/main/java/bj/uac/ifri/uv/commun/Securite.java`, `src/main/java/bj/uac/ifri/uv/commun/Erreurs.java` | CT-77, CT-78, CT-79 | CT-77 : réussi; CT-78 : réussi; CT-79 : réussi |
| OKR-2 | documentation/qualite/mesures.md | node outils/resultats.mjs | 100 %, 62 sur 62 |
| OKR-4 | documentation/qualite/mesures.md | JaCoCo, node outils/mesures.mjs | 99,5 % des lignes |

Détail de chaque essai : `documentation/qualite/table-des-resultats.md`.

## Review

Relecture unique de l’ensemble du code, voir `documentation/qualite/anomalies.md`.
