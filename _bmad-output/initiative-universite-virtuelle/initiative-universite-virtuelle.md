---
type: initiative
title: "L’Université virtuelle réunit cours, parcours et tutorat"
okrs: ["OKR-1", "OKR-2", "OKR-3", "OKR-4"]
sources: ["docs/Cahier des charges - Universite virtuelle.pdf", "docs/Fiche technique - Universite virtuelle.pdf", "docs/Plan qualite et tests - Universite virtuelle.pdf", "docs/Maquettes - Universite virtuelle.pdf"]
companions: ["_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md"]
status: in-progress
risk: medium
---

# L’Université virtuelle réunit cours, parcours et tutorat

## Description

Une seule application web où les enseignants publient leurs cours, et où les étudiants suivent un cursus, passent un examen par cours et réservent un tutorat en visioconférence. Projet du cours AQL, thème C : la preuve de la qualité compte autant que les fonctions.

## Outcome

Un étudiant de l’IFRI apprend, valide ses acquis et rencontre son enseignant sans changer d’outil, avec aucune double réservation sur 100 essais.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Children |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-1 | Doubles réservations sur 100 essais simultanés (EQ-21) | - | 0 | 0 | 0 | CT-49, à chaque ./mvnw verify | E05 |
| OKR-2 | Exigences EF et RG avec un test réussi (EQ-01) | 0 % | 100 % | 100 % | 100 % | node outils/resultats.mjs | E07 |
| OKR-3 | Temps de réponse de 95 % des requêtes, 50 utilisateurs (EQ-11) | - | 2 s | 1 s | 0,5 s | npm run charge | E07 |
| OKR-4 | Couverture des services métier (EQ-16) | 0 % | 80 % | 90 % | 95 % | JaCoCo, node outils/mesures.mjs | E07 |

## Capabilities

| ID | Capability / Workstream | Owning Children | OKRs Moved |
| --- | --- | --- | --- |
| CAP-1 | Chacun a un compte et les bons droits | epic-comptes | - |
| CAP-2 | Le catalogue se lit sans compte | epic-catalogue | - |
| CAP-3 | Les acquis se mesurent | epic-evaluation | - |
| CAP-4 | L’étudiant suit son chemin | epic-parcours | - |
| CAP-5 | Une séance se réserve sans conflit | epic-tutorat | OKR-1 |
| CAP-6 | Chacun arrive à l’heure dans la bonne salle | epic-salle-et-rappels | - |
| CAP-7 | Le groupe évaluateur installe et contrôle tout | epic-qualite-et-livraison | OKR-2, OKR-3, OKR-4 |

## Invariants

- **INV-1 — Pas de doublon :** SI deux demandes visent le même créneau, ALORS la base doit n’en garder qu’une.
- **INV-2 — Droit vérifié par le serveur :** Le serveur doit vérifier le rôle et le propriétaire à chaque requête.
- **INV-3 — Correction côté serveur :** La page de l’examen doit ne jamais contenir les bonnes réponses.
- **INV-4 — Horloge unique :** Chaque délai doit se calculer avec l’horloge du serveur, au fuseau du Bénin.
- **INV-5 — Vidéo interchangeable :** Seul le module video doit connaître le fournisseur.

## Done when

- Les 48 cas de priorité 1 sont réussis, et 95 % des 89 cas au moins.
- OKR-1 à OKR-4 atteignent le seuil « Passable ».
- Une personne extérieure installe l’application en moins de 15 minutes, sous Linux et sous Windows.
- La table des résultats et les 21 mesures sont remises avec le code.

## Boundaries

- Non-goal: paiement, certificats, hébergement de vidéos, application mobile native, tutorat de groupe.
- Touch point: JaaS (8x8.vc) — salle de visioconférence ; owner: epic-salle-et-rappels.

## References

- requirements — docs/Cahier des charges - Universite virtuelle.pdf, chapitres 3 à 5
- technical — docs/Fiche technique - Universite virtuelle.pdf
- test plan — docs/Plan qualite et tests - Universite virtuelle.pdf
- design — docs/Maquettes - Universite virtuelle.pdf, docs/uv.css

## Notes

- Decision: 2026-12-24, les identifiants EF, RG et ENF du cahier des charges sont repris tels quels.
- Decision: 2026-12-24, les emails du tableau 3.9 n’ont pas d’identifiant ; ils portent ici NOTIF-01.
- Source conflict: EF-23 et RG-35 à RG-39 sont dans la fiche technique et le plan de tests, mais pas dans le cahier des charges. Ils sont réalisés ; le cahier des charges reste à compléter.
- Open question: qui dans le groupe mène les essais avec cinq personnes, l’installation sous Windows et l’essai JaaS réel ?
