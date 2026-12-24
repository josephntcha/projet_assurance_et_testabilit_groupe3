---
id: 2
type: story
title: "Les emails partent, même après une panne"
parent: "epic-salle-et-rappels"
covers: ["NOTIF-01", "EQ-06"]
okrs: []
invariants: []
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: [1]
refined: true
hitl: false
risk: medium
---

# Les emails partent, même après une panne

## Description

Les emails partent, même après une panne. La salle s’ouvre aux deux participants seulement, et un rappel arrive à chacun.

## Requirements

- **NOTIF-01 — Emails :** Le système doit envoyer les emails du tableau 3.9, dont les rappels à 60 et 30 minutes, une seule fois chacun.
- **EQ-06 — Pannes :** SI la vidéo ou l’email est en panne, ALORS le système doit garder les réservations et afficher un message.

## Invariants & Boundaries

- Binding invariants: aucun
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| NOTIF-01 | CT-71, CT-72, CT-73, CT-74, CT-75 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| EQ-06 | CT-70, CT-76 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Arrêter Mailpit, réserver, relancer Mailpit et recevoir le rappel.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-salle-et-rappels/epic-salle-et-rappels.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
