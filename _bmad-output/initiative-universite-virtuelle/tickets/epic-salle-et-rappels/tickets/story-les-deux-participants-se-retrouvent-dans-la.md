---
id: 1
type: story
title: "Les deux participants se retrouvent dans la salle"
parent: "epic-salle-et-rappels"
covers: ["EF-22", "RG-26", "RG-27"]
okrs: []
invariants: ["INV-2", "INV-4", "INV-5"]
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: []
refined: true
hitl: true
risk: medium
---

# Les deux participants se retrouvent dans la salle

## Description

Les deux participants se retrouvent dans la salle. La salle s’ouvre aux deux participants seulement, et un rappel arrive à chacun.

## Requirements

- **EF-22 — Salle vidéo :** L’étudiant et l’enseignant doivent pouvoir se parler avec audio, vidéo, chat et partage d’écran.
- **RG-26 — Entrée réservée :** SI une autre personne ouvre la salle, ALORS le système doit refuser à chaque accès.
- **RG-27 — Heures d’ouverture :** La salle doit ouvrir 15 minutes avant le début et fermer 15 minutes après la fin.

## Invariants & Boundaries

- Binding invariants: INV-2, INV-4, INV-5
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-22 | CT-69 | Résultat attendu du plan qualité, chapitre 4 | Essai manuel, puis salle simulée |
| RG-26 | CT-68 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-27 | CT-67 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Entrer dans la salle avec Awa, puis essayer avec Didier.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-salle-et-rappels/epic-salle-et-rappels.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
