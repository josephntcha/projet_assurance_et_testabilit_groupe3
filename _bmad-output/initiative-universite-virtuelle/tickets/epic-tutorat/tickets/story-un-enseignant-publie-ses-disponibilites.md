---
id: 1
type: story
title: "Un enseignant publie ses disponibilités"
parent: "epic-tutorat"
covers: ["EF-16", "RG-28"]
okrs: []
invariants: []
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: []
refined: true
hitl: false
risk: medium
---

# Un enseignant publie ses disponibilités

## Description

Un enseignant publie ses disponibilités. L’étudiant réserve en quatre clics, et deux personnes n’obtiennent jamais le même créneau.

## Requirements

- **EF-16 — Publier une plage :** L’enseignant doit pouvoir publier une plage hebdomadaire ou ponctuelle, en créneaux de 30 ou 60 minutes.
- **RG-28 — Plages sans chevauchement :** SI une plage en chevauche une autre du même enseignant, ALORS le système doit la refuser avec la raison.

## Invariants & Boundaries

- Binding invariants: aucun
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-16 | CT-42, CT-43, CT-44 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-28 | CT-45, CT-46 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Publier le mercredi de 8 h à 10 h, puis une plage qui la chevauche.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-tutorat/epic-tutorat.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
