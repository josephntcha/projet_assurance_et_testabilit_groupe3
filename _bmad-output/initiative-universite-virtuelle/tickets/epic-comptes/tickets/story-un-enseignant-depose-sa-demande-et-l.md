---
id: 2
type: story
title: "Un enseignant dépose sa demande et l’administrateur décide"
parent: "epic-comptes"
covers: ["EF-02", "EF-03", "RG-01", "RG-02", "ENF-04"]
okrs: []
invariants: ["INV-2"]
context: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: [1]
refined: true
hitl: false
risk: low
---

# Un enseignant dépose sa demande et l’administrateur décide

## Description

Un enseignant dépose sa demande et l’administrateur décide. Étudiants, enseignants et administrateur se connectent, et un enseignant ne publie qu’une fois accepté.

## Requirements

- **EF-02 — Demande enseignant :** QUAND un enseignant s’inscrit, le système doit enregistrer sa demande avec ses diplômes en PDF.
- **EF-03 — Décision :** QUAND l’administrateur accepte ou refuse une demande, le système doit enregistrer la décision et prévenir la personne par email.
- **RG-01 — Droit de publier :** SI l’enseignant n’est pas accepté, ALORS le système doit refuser la publication de cours et de disponibilités.
- **RG-02 — Motif du refus :** SI un refus n’a pas de motif, ALORS le système doit ne pas l’enregistrer. Une nouvelle demande reste possible.
- **ENF-04 — Diplômes :** SI une autre personne que l’enseignant ou l’administrateur ouvre un diplôme, ALORS le système doit refuser.

## Invariants & Boundaries

- Binding invariants: INV-2
- Must not change: les adresses de la fiche technique, chapitre 6.1.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| EF-02 | CT-05 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| EF-03 | CT-06 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-01 | CT-05 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| RG-02 | CT-07, CT-08 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |
| ENF-04 | CT-80 | Résultat attendu du plan qualité, chapitre 4 | Test automatisé |

Verify: Refuser puis accepter Clarisse, et lire les deux emails.

## References

- parent — _bmad-output/initiative-universite-virtuelle/tickets/epic-comptes/epic-comptes.md, section Requirements
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
- architecture — _bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md
