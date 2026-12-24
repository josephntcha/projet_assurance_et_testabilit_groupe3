---
id: 2
type: story
title: "L’interface convient à tous les écrans"
parent: "epic-qualite-et-livraison"
covers: ["ENF-07", "ENF-08", "ENF-09"]
okrs: []
invariants: ["INV-4"]
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: [1]
refined: true
hitl: false
risk: low
---

# L’interface convient à tous les écrans

## Description

L’interface convient à tous les écrans. L’application démarre avec Docker, et chaque exigence a une preuve.

## Requirements

- **ENF-07 — Interface :** L’interface doit être en français et s’adapter de 390 à 1280 pixels.
- **ENF-08 — Refus expliqués :** QUAND le système refuse, il doit donner la cause et l’action possible.
- **ENF-09 — Heure du Bénin :** Le système doit afficher les heures au fuseau du Bénin.

## Invariants & Boundaries

- Binding invariants: INV-4
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| ENF-07 | CT-85, CT-86 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| ENF-08 | CT-87 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| ENF-09 | CT-88 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Parcourir les écrans à 390, 768 et 1280 pixels avec axe.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-qualite-et-livraison/epic-qualite-et-livraison.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
