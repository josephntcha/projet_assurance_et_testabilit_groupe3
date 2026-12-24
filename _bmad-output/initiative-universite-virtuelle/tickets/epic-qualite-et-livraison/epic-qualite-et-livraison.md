---
type: epic
title: "Le groupe évaluateur installe et contrôle tout"
parent: "initiative-universite-virtuelle"
covers: ["CAP-7"]
okrs: ["OKR-2", "OKR-3", "OKR-4"]
invariants: ["INV-2", "INV-4"]
sources: ["docs/Cahier des charges - Universite virtuelle.pdf", "docs/Fiche technique - Universite virtuelle.pdf"]
companions: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: ["epic-salle-et-rappels"]
status: in-progress
refined: true
risk: medium
---

# Le groupe évaluateur installe et contrôle tout

## Description

L’application démarre avec Docker, et chaque exigence a une preuve. Cette épopée réalise la capacité CAP-7 de l’initiative.

## Outcome

L’application démarre avec Docker, et chaque exigence a une preuve.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-2 | Exigences EF et RG avec un test réussi (EQ-01) | 0 % | 100 % | 100 % | 100 % | node outils/resultats.mjs | S1 |
| OKR-3 | Temps de réponse de 95 % des requêtes, 50 utilisateurs (EQ-11) | - | 2 s | 1 s | 0,5 s | npm run charge | S3 |
| OKR-4 | Couverture des services métier (EQ-16) | 0 % | 80 % | 90 % | 95 % | JaCoCo, node outils/mesures.mjs | S1 |

## Invariants

- **INV-2 — Droit vérifié par le serveur :** Le serveur doit vérifier le rôle et le propriétaire à chaque requête.
- **INV-4 — Horloge unique :** Chaque délai doit se calculer avec l’horloge du serveur, au fuseau du Bénin.

## Requirements

- **ENF-02 (OKR-2) (OKR-4) — Droits :** SI une personne appelle une adresse sans en avoir le droit, ALORS le serveur doit refuser.
- **ENF-03 — Attaques web :** Le système doit bloquer les injections SQL, le XSS et le CSRF.
- **ENF-06 — Journal :** QUAND une action sensible a lieu, le système doit garder son auteur et sa date.
- **ENF-07 — Interface :** L’interface doit être en français et s’adapter de 390 à 1280 pixels.
- **ENF-08 — Refus expliqués :** QUAND le système refuse, il doit donner la cause et l’action possible.
- **ENF-09 — Heure du Bénin :** Le système doit afficher les heures au fuseau du Bénin.
- **ENF-10 (OKR-3) — Docker :** Une commande doit démarrer l’application, une autre doit charger la démonstration.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **S1** | L’application résiste aux accès interdits et aux attaques | ENF-02, ENF-03, ENF-06 | INV-2 | OKR-2, OKR-4 |
| **S2** | L’interface convient à tous les écrans | ENF-07, ENF-08, ENF-09 | INV-4 | - |
| **S3** | Le groupe évaluateur installe l’application | ENF-10 | - | OKR-3 |

## Done when

- Chaque exigence ci-dessus a au moins un test réussi dans documentation/qualite/table-des-resultats.md.
- La vérification de chaque story passe sur l’application démarrée avec Docker et les données de démonstration.
- Les services de l’épopée ne dépassent aucun seuil « élevé » du chapitre 5.2 du cahier des charges.

## Boundaries

- Non-goal: toute règle absente de la liste « Requirements ».

## References

- parent — _bmad-output/initiative-universite-virtuelle/initiative-universite-virtuelle.md, section Capabilities
- requirements — docs/Cahier des charges - Universite virtuelle.pdf, chapitre 3
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
