---
id: 1
type: story
title: "Un étudiant suit un cursus et voit sa progression"
parent: "epic-parcours"
covers: ["EF-08", "EF-10", "RG-07", "RG-09", "RG-10", "RG-11", "RG-14"]
okrs: []
invariants: []
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: []
refined: true
hitl: false
risk: low
---

# Un étudiant suit un cursus et voit sa progression

## Description

Un étudiant suit un cursus et voit sa progression. Un cursus ou un parcours choisi montre une progression exacte.

## Requirements

- **EF-08 — Suivre un cursus :** QUAND l’étudiant commence un cursus, le système doit l’y inscrire immédiatement.
- **EF-10 — Progression :** Le système doit afficher le nombre de cours validés sur le total du cursus.
- **RG-07 — Inscription au cours :** L’étudiant doit être inscrit à un cours dès que ce cours est dans un cursus suivi ou dans son parcours.
- **RG-09 — Plusieurs cursus :** L’étudiant doit pouvoir suivre plusieurs cursus en même temps.
- **RG-10 — Cours commun :** QUAND un cours commun à deux cursus est validé, le système doit le compter dans les deux.
- **RG-11 — Cursus terminé :** Un cursus doit être terminé quand chacun de ses cours est validé.
- **RG-14 — Acquis n’est pas validé :** Un cours jugé acquis doit ne pas compter dans la progression.

## Invariants & Boundaries

- Binding invariants: aucun
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-08 | CT-21 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| EF-10 | CT-24 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-07 | CT-21 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-09 | CT-23 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-10 | CT-23 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-11 | CT-24 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-14 | CT-41 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Commencer un cursus de cinq cours et valider un cours commun à deux cursus.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-parcours/epic-parcours.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
