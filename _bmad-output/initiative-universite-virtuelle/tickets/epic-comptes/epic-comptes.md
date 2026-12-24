---
type: epic
title: "Chacun a un compte et les bons droits"
parent: "initiative-universite-virtuelle"
covers: ["CAP-1"]
okrs: []
invariants: ["INV-2"]
sources: ["docs/Cahier des charges - Universite virtuelle.pdf", "docs/Fiche technique - Universite virtuelle.pdf"]
companions: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: []
status: in-progress
refined: true
risk: medium
---

# Chacun a un compte et les bons droits

## Description

Étudiants, enseignants et administrateur se connectent, et un enseignant ne publie qu’une fois accepté. Cette épopée réalise la capacité CAP-1 de l’initiative.

## Outcome

Étudiants, enseignants et administrateur se connectent, et un enseignant ne publie qu’une fois accepté.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |


## Invariants

- **INV-2 — Droit vérifié par le serveur :** Le serveur doit vérifier le rôle et le propriétaire à chaque requête.

## Requirements

- **EF-01 — Compte étudiant :** QUAND un visiteur s’inscrit avec son email et un mot de passe, le système doit envoyer un lien qui active le compte.
- **EF-23 — Mot de passe oublié :** QUAND une personne demande un nouveau mot de passe, le système doit envoyer un lien pour le changer.
- **RG-35 — Lien à usage unique :** SI le lien a plus de 30 minutes ou a déjà servi, ALORS le système doit le refuser.
- **ENF-01 — Mots de passe :** Le système doit hacher chaque mot de passe avec BCrypt.
- **EF-02 — Demande enseignant :** QUAND un enseignant s’inscrit, le système doit enregistrer sa demande avec ses diplômes en PDF.
- **EF-03 — Décision :** QUAND l’administrateur accepte ou refuse une demande, le système doit enregistrer la décision et prévenir la personne par email.
- **RG-01 — Droit de publier :** SI l’enseignant n’est pas accepté, ALORS le système doit refuser la publication de cours et de disponibilités.
- **RG-02 — Motif du refus :** SI un refus n’a pas de motif, ALORS le système doit ne pas l’enregistrer. Une nouvelle demande reste possible.
- **ENF-04 — Diplômes :** SI une autre personne que l’enseignant ou l’administrateur ouvre un diplôme, ALORS le système doit refuser.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **S1** | Un étudiant crée son compte et retrouve son mot de passe | EF-01, EF-23, RG-35, ENF-01 | - | - |
| **S2** | Un enseignant dépose sa demande et l’administrateur décide | EF-02, EF-03, RG-01, RG-02, ENF-04 | INV-2 | - |

## Done when

- Chaque exigence ci-dessus a au moins un test réussi dans documentation/qualite/table-des-resultats.md.
- La vérification de chaque story passe sur l’application démarrée avec Docker et les données de démonstration.
- Les services de l’épopée ne dépassent aucun seuil « élevé » du chapitre 5.2 du cahier des charges.

## Boundaries

- Non-goal: toute règle absente de la liste « Requirements ».

## References

- parent — _bmad-output/initiative-universite-virtuelle/initiative-universite-virtuelle.md, section Capabilities
- requirements — docs/Cahier des charges - Universite virtuelle.pdf, chapitre 3
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf, chapitre 4
