---
id: 4
type: story
title: "Le score mesure le sérieux de l’étudiant"
parent: "epic-tutorat"
covers: ["EF-20", "EF-21", "RG-22", "RG-23", "RG-24", "RG-25", "RG-34", "RG-37"]
okrs: []
invariants: ["INV-4"]
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: [2]
refined: true
hitl: false
risk: medium
---

# Le score mesure le sérieux de l’étudiant

## Description

Le score mesure le sérieux de l’étudiant. L’étudiant réserve en quatre clics, et deux personnes n’obtiennent jamais le même créneau.

## Requirements

- **EF-20 — Voir le score :** L’enseignant doit voir le score de chaque étudiant dans la liste de ses séances.
- **EF-21 — Noter une absence :** QUAND la séance est terminée, l’enseignant doit pouvoir marquer l’étudiant absent.
- **RG-22 — Annulation tardive :** SI l’étudiant annule à moins de 2 heures, ALORS le système doit retirer 12 points.
- **RG-23 — Absence :** QUAND une absence est notée, le système doit retirer 18 points.
- **RG-24 — Réservation bloquée :** SI le score est sous 12, ALORS le système doit refuser la réservation, avec la raison et la date du retour à 50.
- **RG-25 — Retour à 50 :** QUAND 45 jours ont passé depuis la première pénalité, le système doit remettre le score à 50.
- **RG-34 — Jamais sous 0 :** Le score doit ne jamais descendre sous 0.
- **RG-37 — Absence annulée :** QUAND l’enseignant annule une absence, le système doit rendre les points et garder les deux actions au journal.

## Invariants & Boundaries

- Binding invariants: INV-4
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-20 | CT-66 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| EF-21 | CT-58, CT-59 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-22 | CT-57 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-23 | CT-58 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-24 | CT-62, CT-63 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-25 | CT-64 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-34 | CT-65 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-37 | CT-60, CT-61 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Noter une absence, voir 32 points, puis l’annuler.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-tutorat/epic-tutorat.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
