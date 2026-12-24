---
id: 2
type: story
title: "Un étudiant hésitant passe le QCM d’orientation"
parent: "epic-evaluation"
covers: ["EF-11", "EF-12", "EF-13", "RG-12", "RG-13"]
okrs: []
invariants: []
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: [1]
refined: true
hitl: false
risk: low
---

# Un étudiant hésitant passe le QCM d’orientation

## Description

Un étudiant hésitant passe le QCM d’orientation. L’étudiant passe un examen corrigé tout de suite, et un QCM l’aide à choisir ses cours.

## Requirements

- **EF-11 — Questions d’orientation :** L’enseignant doit pouvoir écrire trois questions d’orientation par cours.
- **EF-12 — QCM d’un domaine :** Le système doit assembler le QCM à partir des cours publiés du domaine.
- **EF-13 — Cours proposés :** QUAND le QCM est rendu, le système doit proposer les cours non acquis.
- **RG-12 — Cours acquis :** Un cours doit être jugé acquis à partir de 2 bonnes réponses sur 3.
- **RG-13 — Cours sans question :** SI un cours n’a pas de question d’orientation, ALORS le système doit toujours le proposer.

## Invariants & Boundaries

- Binding invariants: aucun
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-11 | CT-40 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| EF-12 | CT-40 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| EF-13 | CT-39 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-12 | CT-39 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-13 | CT-40 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Répondre au QCM de Mathématiques et ajouter un cours proposé.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-evaluation/epic-evaluation.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
