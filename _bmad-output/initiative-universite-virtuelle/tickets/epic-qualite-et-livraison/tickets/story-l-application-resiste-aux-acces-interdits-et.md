---
id: 1
type: story
title: "L’application résiste aux accès interdits et aux attaques"
parent: "epic-qualite-et-livraison"
covers: ["ENF-02", "ENF-03", "ENF-06"]
okrs: ["OKR-2", "OKR-4"]
invariants: ["INV-2"]
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: []
refined: true
hitl: false
risk: low
---

# L’application résiste aux accès interdits et aux attaques

## Description

L’application résiste aux accès interdits et aux attaques. L’application démarre avec Docker, et chaque exigence a une preuve.

## Requirements

- **ENF-02 (OKR-2) (OKR-4) — Droits :** SI une personne appelle une adresse sans en avoir le droit, ALORS le serveur doit refuser.
- **ENF-03 — Attaques web :** Le système doit bloquer les injections SQL, le XSS et le CSRF.
- **ENF-06 — Journal :** QUAND une action sensible a lieu, le système doit garder son auteur et sa date.

## Invariants & Boundaries

- Binding invariants: INV-2
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| ENF-02 | CT-77, CT-78, CT-79 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| ENF-03 | CT-81, CT-82, CT-83 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| ENF-06 | CT-84 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Appeler chaque adresse avec chaque rôle.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-qualite-et-livraison/epic-qualite-et-livraison.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
