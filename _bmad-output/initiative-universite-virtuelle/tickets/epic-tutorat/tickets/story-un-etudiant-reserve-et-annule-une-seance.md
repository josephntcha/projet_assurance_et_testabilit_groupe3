---
id: 2
type: story
title: "Un étudiant réserve et annule une séance"
parent: "epic-tutorat"
covers: ["EF-17", "EF-18", "RG-18", "RG-19", "RG-20", "RG-38", "ENF-05"]
okrs: ["OKR-1"]
invariants: ["INV-1"]
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: [1]
refined: true
hitl: false
risk: high
---

# Un étudiant réserve et annule une séance

## Description

Un étudiant réserve et annule une séance. L’étudiant réserve en quatre clics, et deux personnes n’obtiennent jamais le même créneau.

## Requirements

- **EF-17 — Réserver :** L’étudiant inscrit au cours doit pouvoir réserver un créneau libre de son enseignant.
- **EF-18 — Annuler sa séance :** L’étudiant doit pouvoir annuler jusqu’à l’heure de début.
- **RG-18 (OKR-1) — Une réservation par créneau :** SI deux étudiants demandent le même créneau, ALORS le système doit en confirmer un seul et prévenir l’autre.
- **RG-19 — Une séance à venir par cours :** SI l’étudiant a déjà une séance à venir pour ce cours, ALORS le système doit refuser la réservation.
- **RG-20 — Créneau libéré :** QUAND l’étudiant annule, le système doit rendre le créneau libre.
- **RG-38 — Cours retiré :** QUAND l’étudiant retire un cours, le système doit garder la séance déjà réservée.
- **ENF-05 — Garanties de la base :** La base de données doit garantir les règles de réservation.

## Invariants & Boundaries

- Binding invariants: INV-1
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-17 | CT-47, CT-48 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| EF-18 | CT-52, CT-53 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-18 | CT-49 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-19 | CT-50, CT-51 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-20 | CT-52 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-38 | CT-56 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| ENF-05 | CT-49 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Lancer 100 fois deux réservations du même créneau.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-tutorat/epic-tutorat.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
