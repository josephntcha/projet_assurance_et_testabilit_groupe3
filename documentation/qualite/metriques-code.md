# Métriques du code

Écrites par `node outils/mesures.mjs`. Lecture et justifications : [mesures.md](mesures.md).

## Services métier (ck 0.7.0)

| Service | WMC | DIT | NOC | CBO | RFC | LCOM | LCOM* |
|---|---|---|---|---|---|---|---|
| AbsenceService | 3 | 1 | 0 | 5 | 7 | 0 | 0.00 |
| AgendaService | 4 | 1 | 0 | 4 | 5 | 0 | 0.00 |
| AnnulationService | 2 | 1 | 0 | 4 | 5 | 0 | 0.00 |
| ArborescenceService | 7 | 1 | 0 | 5 | 9 | 0 | 0.21 |
| AvisSeance | 4 | 1 | 0 | 5 | 5 | 0 | 0.13 |
| CatalogueService | 5 | 1 | 0 | 5 | 4 | 0 | 0.40 |
| CompositionCursus | 4 | 1 | 0 | 4 | 5 | 0 | 0.25 |
| CompteService | 3 | 1 | 0 | 5 | 5 | 0 | 0.00 |
| ConfirmationService | 4 | 1 | 0 | 5 | 9 | 0 | 0.38 |
| ContenuCoursService | 5 | 1 | 0 | 4 | 9 | 0 | 0.13 |
| CoursPublieService | 9 | 1 | 0 | 5 | 14 | 0 | 0.14 |
| CoursService | 5 | 1 | 0 | 5 | 10 | 0 | 0.27 |
| CreneauService | 3 | 1 | 0 | 4 | 6 | 0 | 0.00 |
| CursusService | 4 | 1 | 0 | 5 | 9 | 0 | 0.25 |
| DecisionService | 3 | 1 | 0 | 5 | 7 | 0 | 0.00 |
| DemandeService | 3 | 1 | 0 | 5 | 6 | 0 | 0.11 |
| DepotDiplomes | 3 | 1 | 0 | 4 | 9 | 0 | 0.00 |
| DiplomeService | 2 | 1 | 0 | 4 | 2 | 0 | 0.00 |
| DisciplineService | 4 | 1 | 0 | 5 | 5 | 0 | 0.00 |
| DroitReserver | 3 | 1 | 0 | 4 | 6 | 0 | 0.27 |
| EnvoiRappel | 3 | 1 | 0 | 4 | 5 | 0 | 0.00 |
| EpreuveService | 2 | 1 | 0 | 4 | 2 | 0 | 0.00 |
| ExamenService | 3 | 1 | 0 | 5 | 7 | 0 | 0.11 |
| InscriptionEnseignant | 2 | 1 | 0 | 5 | 2 | 0 | 0.00 |
| InscriptionEtudiant | 2 | 1 | 0 | 4 | 2 | 0 | 0.00 |
| LignesSeances | 3 | 1 | 0 | 5 | 10 | 0 | 0.00 |
| MotDePasseService | 3 | 1 | 0 | 5 | 6 | 0 | 0.22 |
| OrientationService | 2 | 1 | 0 | 5 | 6 | 0 | 0.00 |
| OubliMotDePasse | 2 | 1 | 0 | 4 | 5 | 0 | 0.00 |
| OuvertureEnseignant | 2 | 1 | 0 | 5 | 3 | 0 | 0.00 |
| ParcoursService | 6 | 1 | 0 | 5 | 11 | 0 | 0.50 |
| PdfCoursService | 3 | 1 | 0 | 5 | 5 | 0 | 0.00 |
| PlageService | 3 | 1 | 0 | 5 | 6 | 0 | 0.00 |
| PreparationReservation | 2 | 1 | 0 | 5 | 5 | 0 | 0.00 |
| ProgressionService | 5 | 1 | 0 | 5 | 8 | 0 | 0.30 |
| QuestionService | 7 | 1 | 0 | 5 | 12 | 0 | 0.28 |
| RedactionCours | 5 | 1 | 0 | 5 | 10 | 0 | 0.00 |
| RedactionRessources | 5 | 1 | 0 | 4 | 8 | 0 | 0.00 |
| ReservationService | 2 | 1 | 0 | 5 | 4 | 0 | 0.00 |
| RessourcesCoursService | 4 | 1 | 0 | 5 | 5 | 0 | 0.25 |
| RessourceService | 4 | 1 | 0 | 5 | 6 | 0 | 0.00 |
| SalleService | 3 | 1 | 0 | 5 | 7 | 0 | 0.00 |
| SeancesEnseignant | 3 | 1 | 0 | 5 | 9 | 0 | 0.17 |
| SeancesEtudiant | 6 | 1 | 0 | 4 | 11 | 0 | 0.40 |
| TentativeService | 6 | 1 | 0 | 5 | 16 | 0 | 0.30 |

- WMC : maximum 9, 45 services sur 45 dans la cible, 0 à remanier
- DIT : maximum 1, 45 services sur 45 dans la cible, 0 à remanier
- NOC : maximum 0, 45 services sur 45 dans la cible, 0 à remanier
- CBO : maximum 5, 45 services sur 45 dans la cible, 0 à remanier
- RFC : maximum 16, 45 services sur 45 dans la cible, 0 à remanier
- LCOM : maximum 0, 45 services sur 45 dans la cible, 0 à remanier

## Couverture et complexité (JaCoCo)

- Lignes couvertes, services métier : 100.0 %
- Lignes couvertes, tout le code : 96.4 %
- McCabe le plus élevé : 10 (CatalogueController.cours), 10 (SaisieCours.de), 8 (DisponibiliteController$Saisie.horaire)
- Méthodes au-dessus de 10 : 0 sur 820
