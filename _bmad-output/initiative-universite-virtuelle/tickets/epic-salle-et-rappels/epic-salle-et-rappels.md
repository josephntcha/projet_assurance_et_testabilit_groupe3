---
type: epic
title: "Chacun arrive à l’heure dans la bonne salle"
parent: "initiative-universite-virtuelle"
covers: ["CAP-6"]
okrs: []
invariants: ["INV-2", "INV-4", "INV-5"]
sources: ["docs/Cahier des charges - Universite virtuelle.pdf", "docs/Fiche technique - Universite virtuelle.pdf"]
companions: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: ["epic-tutorat"]
status: in-progress
refined: true
risk: medium
---

# Chacun arrive à l’heure dans la bonne salle

## Description

La salle s’ouvre aux deux participants seulement, et un rappel arrive à chacun. Cette épopée réalise la capacité CAP-6 de l’initiative.

## Outcome

La salle s’ouvre aux deux participants seulement, et un rappel arrive à chacun.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |


## Invariants

- **INV-2 — Droit vérifié par le serveur :** Le serveur doit vérifier le rôle et le propriétaire à chaque requête.
- **INV-4 — Horloge unique :** Chaque délai doit se calculer avec l’horloge du serveur, au fuseau du Bénin.
- **INV-5 — Vidéo interchangeable :** Seul le module video doit connaître le fournisseur.

## Requirements

- **EF-22 — Salle vidéo :** L’étudiant et l’enseignant doivent pouvoir se parler avec audio, vidéo, chat et partage d’écran.
- **RG-26 — Entrée réservée :** SI une autre personne ouvre la salle, ALORS le système doit refuser à chaque accès.
- **RG-27 — Heures d’ouverture :** La salle doit ouvrir 15 minutes avant le début et fermer 15 minutes après la fin.
- **NOTIF-01 — Emails :** Le système doit envoyer les emails du tableau 3.9, dont les rappels à 60 et 30 minutes, une seule fois chacun.
- **EQ-06 — Pannes :** SI la vidéo ou l’email est en panne, ALORS le système doit garder les réservations et afficher un message.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **S1** | Les deux participants se retrouvent dans la salle | EF-22, RG-26, RG-27 | INV-2, INV-4, INV-5 | - |
| **S2** | Les emails partent, même après une panne | NOTIF-01, EQ-06 | - | - |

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
