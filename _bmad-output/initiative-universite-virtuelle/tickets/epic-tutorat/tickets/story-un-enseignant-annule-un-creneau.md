---
id: 3
type: story
title: "Un enseignant annule un créneau"
parent: "epic-tutorat"
covers: ["EF-19", "RG-21"]
okrs: []
invariants: []
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: [2]
refined: true
hitl: false
risk: medium
---

# Un enseignant annule un créneau

## Description

Un enseignant annule un créneau. L’étudiant réserve en quatre clics, et deux personnes n’obtiennent jamais le même créneau.

## Requirements

- **EF-19 — Annuler un créneau :** L’enseignant doit pouvoir annuler un créneau, même réservé.
- **RG-21 — Créneau supprimé :** QUAND l’enseignant annule, le système doit prévenir l’étudiant sans lui retirer de point.

## Invariants & Boundaries

- Binding invariants: aucun
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-19 | CT-54, CT-55 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-21 | CT-54 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Annuler un créneau réservé et lire l’email de l’étudiant.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-tutorat/epic-tutorat.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
