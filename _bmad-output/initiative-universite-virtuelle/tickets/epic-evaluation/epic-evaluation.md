---
type: epic
title: "Les acquis se mesurent"
parent: "initiative-universite-virtuelle"
covers: ["CAP-3"]
okrs: []
invariants: ["INV-3", "INV-4"]
sources: ["docs/Cahier des charges - Universite virtuelle.pdf", "docs/Fiche technique - Universite virtuelle.pdf"]
companions: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: ["epic-catalogue"]
status: in-progress
refined: true
risk: medium
---

# Les acquis se mesurent

## Description

L’étudiant passe un examen corrigé tout de suite, et un QCM l’aide à choisir ses cours. Cette épopée réalise la capacité CAP-3 de l’initiative.

## Outcome

L’étudiant passe un examen corrigé tout de suite, et un QCM l’aide à choisir ses cours.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |


## Invariants

- **INV-3 — Correction côté serveur :** La page de l’examen doit ne jamais contenir les bonnes réponses.
- **INV-4 — Horloge unique :** Chaque délai doit se calculer avec l’horloge du serveur, au fuseau du Bénin.

## Requirements

- **EF-14 — Écrire l’examen :** L’enseignant doit pouvoir écrire un examen en QCM et donner des points à chaque question.
- **EF-15 — Passer l’examen :** QUAND l’étudiant rend l’examen, le système doit le corriger et afficher la note aussitôt.
- **RG-15 — Seuil de 50 % :** Un cours doit être validé à partir de 50 % des points.
- **RG-16 — Trois tentatives :** SI les trois tentatives d’une série échouent, ALORS le système doit fermer l’examen pendant 48 heures.
- **RG-17 — Meilleure note :** Le système doit garder la meilleure note.
- **RG-33 — Après une réussite :** QUAND la série est épuisée après une réussite, le système doit fermer l’examen.
- **RG-36 — Tentative commencée :** Une tentative doit compter dès qu’elle commence. Seule la dernière peut être rendue.
- **EF-11 — Questions d’orientation :** L’enseignant doit pouvoir écrire trois questions d’orientation par cours.
- **EF-12 — QCM d’un domaine :** Le système doit assembler le QCM à partir des cours publiés du domaine.
- **EF-13 — Cours proposés :** QUAND le QCM est rendu, le système doit proposer les cours non acquis.
- **RG-12 — Cours acquis :** Un cours doit être jugé acquis à partir de 2 bonnes réponses sur 3.
- **RG-13 — Cours sans question :** SI un cours n’a pas de question d’orientation, ALORS le système doit toujours le proposer.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **S1** | Un étudiant passe l’examen final | EF-14, EF-15, RG-15, RG-16, RG-17, RG-33, RG-36 | INV-3, INV-4 | - |
| **S2** | Un étudiant hésitant passe le QCM d’orientation | EF-11, EF-12, EF-13, RG-12, RG-13 | - | - |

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
