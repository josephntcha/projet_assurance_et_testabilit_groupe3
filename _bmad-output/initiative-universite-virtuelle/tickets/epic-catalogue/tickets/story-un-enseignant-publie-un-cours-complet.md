---
id: 1
type: story
title: "Un enseignant publie un cours complet"
parent: "epic-catalogue"
covers: ["EF-05", "RG-04", "RG-05", "RG-06", "RG-30"]
okrs: []
invariants: ["INV-2"]
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: []
refined: true
hitl: false
risk: low
---

# Un enseignant publie un cours complet

## Description

Un enseignant publie un cours complet. Un visiteur trouve un cours publié, et seuls les inscrits ouvrent ses ressources.

## Requirements

- **EF-05 — Publier un cours :** QUAND un enseignant accepté publie un cours, le système doit enregistrer titre, description, prérequis et ressources.
- **RG-04 — Visible tout de suite :** QUAND un cours est publié, le système doit l’afficher sans validation.
- **RG-05 — Ressources :** SI une ressource n’est ni un PDF ni un lien https, ALORS le système doit la refuser.
- **RG-06 — Prérequis :** QUAND le prérequis existe sur la plateforme, le système doit afficher un lien, et un simple titre sinon.
- **RG-30 — Ressources réservées :** SI une personne n’est pas inscrite au cours, ALORS le système doit refuser l’ouverture de ses ressources.

## Invariants & Boundaries

- Binding invariants: INV-2
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-05 | CT-13 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-04 | CT-13 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-05 | CT-14 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-06 | CT-15 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-30 | CT-20 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Publier un cours avec un PDF et un lien, puis le voir sans être connecté.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-catalogue/epic-catalogue.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
