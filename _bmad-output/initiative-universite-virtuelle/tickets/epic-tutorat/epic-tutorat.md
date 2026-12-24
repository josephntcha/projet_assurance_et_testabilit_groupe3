---
type: epic
title: "Une séance se réserve sans conflit"
parent: "initiative-universite-virtuelle"
covers: ["CAP-5"]
okrs: ["OKR-1"]
invariants: ["INV-1", "INV-4"]
sources: ["docs/Cahier des charges - Universite virtuelle.pdf", "docs/Fiche technique - Universite virtuelle.pdf"]
companions: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: ["epic-catalogue", "epic-parcours"]
status: in-progress
refined: true
risk: high
---

# Une séance se réserve sans conflit

## Description

L’étudiant réserve en quatre clics, et deux personnes n’obtiennent jamais le même créneau. Cette épopée réalise la capacité CAP-5 de l’initiative.

## Outcome

L’étudiant réserve en quatre clics, et deux personnes n’obtiennent jamais le même créneau.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-1 | Doubles réservations sur 100 essais simultanés (EQ-21) | - | 0 | 0 | 0 | CT-49, à chaque ./mvnw verify | S2 |

## Invariants

- **INV-1 — Pas de doublon :** SI deux demandes visent le même créneau, ALORS la base doit n’en garder qu’une.
- **INV-4 — Horloge unique :** Chaque délai doit se calculer avec l’horloge du serveur, au fuseau du Bénin.

## Requirements

- **EF-16 — Publier une plage :** L’enseignant doit pouvoir publier une plage hebdomadaire ou ponctuelle, en créneaux de 30 ou 60 minutes.
- **RG-28 — Plages sans chevauchement :** SI une plage en chevauche une autre du même enseignant, ALORS le système doit la refuser avec la raison.
- **EF-17 — Réserver :** L’étudiant inscrit au cours doit pouvoir réserver un créneau libre de son enseignant.
- **EF-18 — Annuler sa séance :** L’étudiant doit pouvoir annuler jusqu’à l’heure de début.
- **RG-18 (OKR-1) — Une réservation par créneau :** SI deux étudiants demandent le même créneau, ALORS le système doit en confirmer un seul et prévenir l’autre.
- **RG-19 — Une séance à venir par cours :** SI l’étudiant a déjà une séance à venir pour ce cours, ALORS le système doit refuser la réservation.
- **RG-20 — Créneau libéré :** QUAND l’étudiant annule, le système doit rendre le créneau libre.
- **RG-38 — Cours retiré :** QUAND l’étudiant retire un cours, le système doit garder la séance déjà réservée.
- **ENF-05 — Garanties de la base :** La base de données doit garantir les règles de réservation.
- **EF-19 — Annuler un créneau :** L’enseignant doit pouvoir annuler un créneau, même réservé.
- **RG-21 — Créneau supprimé :** QUAND l’enseignant annule, le système doit prévenir l’étudiant sans lui retirer de point.
- **EF-20 — Voir le score :** L’enseignant doit voir le score de chaque étudiant dans la liste de ses séances.
- **EF-21 — Noter une absence :** QUAND la séance est terminée, l’enseignant doit pouvoir marquer l’étudiant absent.
- **RG-22 — Annulation tardive :** SI l’étudiant annule à moins de 2 heures, ALORS le système doit retirer 12 points.
- **RG-23 — Absence :** QUAND une absence est notée, le système doit retirer 18 points.
- **RG-24 — Réservation bloquée :** SI le score est sous 12, ALORS le système doit refuser la réservation, avec la raison et la date du retour à 50.
- **RG-25 — Retour à 50 :** QUAND 45 jours ont passé depuis la première pénalité, le système doit remettre le score à 50.
- **RG-34 — Jamais sous 0 :** Le score doit ne jamais descendre sous 0.
- **RG-37 — Absence annulée :** QUAND l’enseignant annule une absence, le système doit rendre les points et garder les deux actions au journal.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **S1** | Un enseignant publie ses disponibilités | EF-16, RG-28 | - | - |
| **S2** | Un étudiant réserve et annule une séance | EF-17, EF-18, RG-18, RG-19, RG-20, RG-38, ENF-05 | INV-1 | OKR-1 |
| **S3** | Un enseignant annule un créneau | EF-19, RG-21 | - | - |
| **S4** | Le score mesure le sérieux de l’étudiant | EF-20, EF-21, RG-22, RG-23, RG-24, RG-25, RG-34, RG-37 | INV-4 | - |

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
