---
id: 2
type: story
title: "L’administrateur range les cours et le visiteur les parcourt"
parent: "epic-catalogue"
covers: ["EF-04", "EF-06", "EF-07", "RG-03", "RG-29", "RG-39"]
okrs: []
invariants: []
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: [1]
refined: true
hitl: false
risk: low
---

# L’administrateur range les cours et le visiteur les parcourt

## Description

L’administrateur range les cours et le visiteur les parcourt. Un visiteur trouve un cours publié, et seuls les inscrits ouvrent ses ressources.

## Requirements

- **EF-04 — Arborescence :** L’administrateur doit pouvoir créer, renommer et supprimer domaines, sous-filières et cursus.
- **EF-06 — Ranger les cours :** L’administrateur doit pouvoir ranger un cours dans plusieurs cursus et fixer l’ordre.
- **EF-07 — Parcourir :** Le visiteur doit pouvoir parcourir le catalogue par domaine et par sous-filière.
- **RG-03 — Un seul enseignant :** Un cours doit appartenir à un seul enseignant, même s’il figure dans plusieurs cursus.
- **RG-29 — Accès public :** SI un visiteur sans compte veut s’inscrire ou réserver, ALORS le système doit l’envoyer à la connexion.
- **RG-39 — Autres cours :** TANT QU’un cours publié n’est dans aucun cursus, le système doit l’afficher sous « Autres cours ».

## Invariants & Boundaries

- Binding invariants: aucun
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-04 | CT-16 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| EF-06 | CT-16, CT-17 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| EF-07 | CT-18 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-03 | CT-16 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-29 | CT-18 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-39 | CT-19 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Ranger un cours dans deux cursus, changer l’ordre, puis parcourir le domaine.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-catalogue/epic-catalogue.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
