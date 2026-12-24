---
id: 2
type: story
title: "Un étudiant compose son parcours"
parent: "epic-parcours"
covers: ["EF-09", "RG-08", "RG-31", "RG-32"]
okrs: []
invariants: []
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: [1]
refined: true
hitl: false
risk: low
---

# Un étudiant compose son parcours

## Description

Un étudiant compose son parcours. Un cursus ou un parcours choisi montre une progression exacte.

## Requirements

- **EF-09 — Parcours spécialisé :** L’étudiant doit pouvoir ajouter et retirer des cours de son parcours.
- **RG-08 — Prérequis manquant :** QUAND un prérequis manque, le système doit avertir sans bloquer l’ajout.
- **RG-31 — Un seul parcours :** L’étudiant doit avoir un seul parcours, où chaque cours figure une fois.
- **RG-32 — Note gardée :** QUAND un cours validé est retiré puis remis, le système doit garder sa note.

## Invariants & Boundaries

- Binding invariants: aucun
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-09 | CT-22 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-08 | CT-22 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-31 | CT-25 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-32 | CT-26 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Ajouter un cours sans son prérequis, le retirer, puis le remettre.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-parcours/epic-parcours.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
