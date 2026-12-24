---
id: 1
type: story
title: "Un étudiant crée son compte et retrouve son mot de passe"
parent: "epic-comptes"
covers: ["EF-01", "EF-23", "RG-35", "ENF-01"]
okrs: []
invariants: []
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: []
refined: true
hitl: false
risk: low
---

# Un étudiant crée son compte et retrouve son mot de passe

## Description

Un étudiant crée son compte et retrouve son mot de passe. Étudiants, enseignants et administrateur se connectent, et un enseignant ne publie qu’une fois accepté.

## Requirements

- **EF-01 — Compte étudiant :** QUAND un visiteur s’inscrit avec son email et un mot de passe, le système doit envoyer un lien qui active le compte.
- **EF-23 — Mot de passe oublié :** QUAND une personne demande un nouveau mot de passe, le système doit envoyer un lien pour le changer.
- **RG-35 — Lien à usage unique :** SI le lien a plus de 30 minutes ou a déjà servi, ALORS le système doit le refuser.
- **ENF-01 — Mots de passe :** Le système doit hacher chaque mot de passe avec BCrypt.

## Invariants & Boundaries

- Binding invariants: aucun
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-01 | CT-01, CT-02, CT-03 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| EF-23 | CT-09 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-35 | CT-09, CT-10, CT-11, CT-12 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| ENF-01 | CT-04 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: S’inscrire, ouvrir le lien reçu dans Mailpit, puis changer de mot de passe.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-comptes/epic-comptes.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
