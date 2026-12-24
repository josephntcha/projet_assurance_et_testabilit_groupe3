---
type: epic
title: "Le catalogue se lit sans compte"
parent: "initiative-universite-virtuelle"
covers: ["CAP-2"]
okrs: []
invariants: ["INV-2"]
sources: ["docs/Cahier des charges - Universite virtuelle.pdf", "docs/Fiche technique - Universite virtuelle.pdf"]
companions: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
after: ["epic-comptes"]
status: in-progress
refined: true
risk: medium
---

# Le catalogue se lit sans compte

## Description

Un visiteur trouve un cours publié, et seuls les inscrits ouvrent ses ressources. Cette épopée réalise la capacité CAP-2 de l’initiative.

## Outcome

Un visiteur trouve un cours publié, et seuls les inscrits ouvrent ses ressources.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |


## Invariants

- **INV-2 — Droit vérifié par le serveur :** Le serveur doit vérifier le rôle et le propriétaire à chaque requête.

## Requirements

- **EF-05 — Publier un cours :** QUAND un enseignant accepté publie un cours, le système doit enregistrer titre, description, prérequis et ressources.
- **RG-04 — Visible tout de suite :** QUAND un cours est publié, le système doit l’afficher sans validation.
- **RG-05 — Ressources :** SI une ressource n’est ni un PDF ni un lien https, ALORS le système doit la refuser.
- **RG-06 — Prérequis :** QUAND le prérequis existe sur la plateforme, le système doit afficher un lien, et un simple titre sinon.
- **RG-30 — Ressources réservées :** SI une personne n’est pas inscrite au cours, ALORS le système doit refuser l’ouverture de ses ressources.
- **EF-04 — Arborescence :** L’administrateur doit pouvoir créer, renommer et supprimer domaines, sous-filières et cursus.
- **EF-06 — Ranger les cours :** L’administrateur doit pouvoir ranger un cours dans plusieurs cursus et fixer l’ordre.
- **EF-07 — Parcourir :** Le visiteur doit pouvoir parcourir le catalogue par domaine et par sous-filière.
- **RG-03 — Un seul enseignant :** Un cours doit appartenir à un seul enseignant, même s’il figure dans plusieurs cursus.
- **RG-29 — Accès public :** SI un visiteur sans compte veut s’inscrire ou réserver, ALORS le système doit l’envoyer à la connexion.
- **RG-39 — Autres cours :** TANT QU’un cours publié n’est dans aucun cursus, le système doit l’afficher sous « Autres cours ».

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **S1** | Un enseignant publie un cours complet | EF-05, RG-04, RG-05, RG-06, RG-30 | INV-2 | - |
| **S2** | L’administrateur range les cours et le visiteur les parcourt | EF-04, EF-06, EF-07, RG-03, RG-29, RG-39 | - | - |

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
