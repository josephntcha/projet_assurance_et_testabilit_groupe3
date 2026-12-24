---
type: epic
title: "L’étudiant suit son chemin"
parent: "initiative-universite-virtuelle"
covers: ["CAP-4"]
okrs: []
invariants: []
sources: ["docs/Cahier des charges - Universite virtuelle.pdf", "docs/Fiche technique - Universite virtuelle.pdf"]
companions: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: ["epic-evaluation"]
status: in-progress
refined: true
risk: medium
---

# L’étudiant suit son chemin

## Description

Un cursus ou un parcours choisi montre une progression exacte. Cette épopée réalise la capacité CAP-4 de l’initiative.

## Outcome

Un cursus ou un parcours choisi montre une progression exacte.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |


## Invariants

Aucun en propre.

## Requirements

- **EF-08 — Suivre un cursus :** QUAND l’étudiant commence un cursus, le système doit l’y inscrire immédiatement.
- **EF-10 — Progression :** Le système doit afficher le nombre de cours validés sur le total du cursus.
- **RG-07 — Inscription au cours :** L’étudiant doit être inscrit à un cours dès que ce cours est dans un cursus suivi ou dans son parcours.
- **RG-09 — Plusieurs cursus :** L’étudiant doit pouvoir suivre plusieurs cursus en même temps.
- **RG-10 — Cours commun :** QUAND un cours commun à deux cursus est validé, le système doit le compter dans les deux.
- **RG-11 — Cursus terminé :** Un cursus doit être terminé quand chacun de ses cours est validé.
- **RG-14 — Acquis n’est pas validé :** Un cours jugé acquis doit ne pas compter dans la progression.
- **EF-09 — Parcours spécialisé :** L’étudiant doit pouvoir ajouter et retirer des cours de son parcours.
- **RG-08 — Prérequis manquant :** QUAND un prérequis manque, le système doit avertir sans bloquer l’ajout.
- **RG-31 — Un seul parcours :** L’étudiant doit avoir un seul parcours, où chaque cours figure une fois.
- **RG-32 — Note gardée :** QUAND un cours validé est retiré puis remis, le système doit garder sa note.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **S1** | Un étudiant suit un cursus et voit sa progression | EF-08, EF-10, RG-07, RG-09, RG-10, RG-11, RG-14 | - | - |
| **S2** | Un étudiant compose son parcours | EF-09, RG-08, RG-31, RG-32 | - | - |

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
