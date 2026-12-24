---
id: 1
type: story
title: "Un étudiant passe l’examen final"
parent: "epic-evaluation"
covers: ["EF-14", "EF-15", "RG-15", "RG-16", "RG-17", "RG-33", "RG-36"]
okrs: []
invariants: ["INV-3", "INV-4"]
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: []
refined: true
hitl: false
risk: low
---

# Un étudiant passe l’examen final

## Description

Un étudiant passe l’examen final. L’étudiant passe un examen corrigé tout de suite, et un QCM l’aide à choisir ses cours.

## Requirements

- **EF-14 — Écrire l’examen :** L’enseignant doit pouvoir écrire un examen en QCM et donner des points à chaque question.
- **EF-15 — Passer l’examen :** QUAND l’étudiant rend l’examen, le système doit le corriger et afficher la note aussitôt.
- **RG-15 — Seuil de 50 % :** Un cours doit être validé à partir de 50 % des points.
- **RG-16 — Trois tentatives :** SI les trois tentatives d’une série échouent, ALORS le système doit fermer l’examen pendant 48 heures.
- **RG-17 — Meilleure note :** Le système doit garder la meilleure note.
- **RG-33 — Après une réussite :** QUAND la série est épuisée après une réussite, le système doit fermer l’examen.
- **RG-36 — Tentative commencée :** Une tentative doit compter dès qu’elle commence. Seule la dernière peut être rendue.

## Invariants & Boundaries

- Binding invariants: INV-3, INV-4
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-14 | CT-28, CT-29 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| EF-15 | CT-28, CT-30 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-15 | CT-27 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-16 | CT-31, CT-36 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-17 | CT-32, CT-38 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-33 | CT-32, CT-33 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-36 | CT-34, CT-35, CT-36, CT-37 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Écrire quatre questions, passer l’examen avec 8 points sur 10 et lire 80 %.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-evaluation/epic-evaluation.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
