---
id: 3
type: story
title: "Le groupe évaluateur installe l’application"
parent: "epic-qualite-et-livraison"
covers: ["ENF-10"]
okrs: ["OKR-3"]
invariants: []
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: [1, 2]
refined: true
hitl: true
risk: low
---

# Le groupe évaluateur installe l’application

## Description

Le groupe évaluateur installe l’application. L’application démarre avec Docker, et chaque exigence a une preuve.

## Requirements

- **ENF-10 (OKR-3) — Docker :** Une commande doit démarrer l’application, une autre doit charger la démonstration.

## Invariants & Boundaries

- Binding invariants: aucun
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| ENF-10 | CT-89 | Résultat attendu du plan qualité, chapitre 4 | Essai manuel |

Verify: Suivre documentation/installation.md sur un poste neuf.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-qualite-et-livraison/epic-qualite-et-livraison.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
