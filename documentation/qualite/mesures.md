# Mesures de qualité

Mesures du 31 décembre 2026, version 1.0.0, après les corrections A-31 à A-47, sauf la charge (EQ-11, EQ-12) et l’arrêt brutal (EQ-07), mesurés la veille, avant ces corrections. Poste : Intel Core i7-7600U à 2,80 GHz, 4 processeurs logiques, 15,5 Go de mémoire, Linux, tout dans Docker.

**Bilan :** 16 mesures atteintes et 4 à faire par des personnes (EQ-03, EQ-08, EQ-09, EQ-17). EQ-19 est faite pour moitié : reste Windows. Sur les 89 cas, 87 sont réussis, aucun n’échoue, et 2 restent à faire à la main (CT-69 et CT-89).

## Les 21 mesures

| N° | Mesure | Seuil | Obtenu | Verdict |
|---|---|---|---|---|
| EQ-01 | Exigences EF et RG avec un test réussi | 100 % | 100 %, 62 sur 62. Les règles ajoutées RG-40, RG-41 et RG-42 ont aussi leurs tests, mais ne comptent pas dans ce total | Atteint |
| EQ-02 | Notes, scores et progressions justes | 100 % | 100 % des cas de calcul (CT-22 à CT-41, CT-57 à CT-65) | Atteint |
| EQ-03 | Salle JaaS sous Chrome et Firefox | Conforme | Pas mesuré : il faut un compte JaaS. La salle simulée passe sous les deux | À faire |
| EQ-04 | Accès interdits refusés | 100 % | 100 %, chaque adresse essayée avec chaque rôle (CT-77 à CT-82) | Atteint |
| EQ-05 | 1 − anomalies / cas exécutés | ≥ 95 % | 100 % à la campagne finale : 0 anomalie pour 87 cas exécutés | Atteint |
| EQ-06 | Continuer sans visio, puis sans email | Conforme | Réservation gardée et message affiché (CT-70, CT-76) | Atteint |
| EQ-07 | Réservations perdues après un arrêt brutal | 0 | 0 sur 20, relance en 20 s, base et application comprises (`outils/panne.mjs`) | Atteint |
| EQ-08 | Première réservation, médiane de 5 personnes | ≤ 5 min | Pas mesuré | À faire |
| EQ-09 | Tâches réussies sans documentation | ≥ 80 % | Pas mesuré | À faire |
| EQ-10 | Clics pour réserver | ≤ 4 | 4 au plus (CT-47) | Atteint |
| EQ-11 | Temps de 95 % des requêtes, 50 utilisateurs | < 2 s | 89 ms | Atteint |
| EQ-12 | Mémoire la plus haute du conteneur | ≤ 512 Mo | 344 Mo | Atteint |
| EQ-13 | McCabe par méthode | ≤ 10 | 10 au plus, sur 820 méthodes Java et 57 fonctions JavaScript | Atteint |
| EQ-14 | CBO de chaque service | ≤ 5 | 5 au plus, pour les 45 services | Atteint |
| EQ-15 | Régression après correction | 0 | 0 à la dernière campagne | Atteint |
| EQ-16 | Couverture des services métier | ≥ 80 % | 100,0 % des lignes | Atteint |
| EQ-17 | Installation par une personne extérieure | ≤ 15 min | Pas mesuré. Première construction sur ce poste : 1 min 38 s, images de base déjà téléchargées | À faire |
| EQ-18 | Modules touchés pour changer de visio | 1 | 1, vérifié par un test sur les dépendances | Atteint |
| EQ-19 | Fonctionne sous Linux et sous Windows | Conforme | Vérifié sous Linux | À finir sous Windows |
| EQ-20 | LCOM de chaque service | 0 | 0 pour les 45 services | Atteint |
| EQ-21 | Doublons sur 100 doubles réservations | 0 | 0 (CT-49) | Atteint |

### EQ-05 : quelle période est comptée

Le plan qualité (1.2) relie EQ-05 aux cas réussis au moment de livrer. Le calcul porte donc sur la campagne finale, relancée après toutes les corrections.

| Période | Anomalies | Cas exécutés | Résultat |
|---|---|---|---|
| **Campagne finale (valeur retenue)** | 0 | 87 | **100 %** |
| Tout le développement et les essais du groupe | 47, toutes corrigées | 87 | 46,0 % |

Corriger une anomalie ne l’efface pas du second calcul, qui compte les anomalies trouvées. Il est donné pour que le lecteur puisse juger. Il passe sous le seuil de 95 % : 35 des 47 anomalies viennent de deux analyses faites juste avant l’évaluation, le plus souvent sur des situations que les 89 cas du plan ne prévoyaient pas. Les 47 sont décrites dans les [fiches d’anomalies](anomalies.md).

## Double réservation, l’exemple du sujet

Deux étudiants demandent le même créneau au même instant, 100 fois de suite, sur une vraie base PostgreSQL (CT-49). À chaque fois, une réservation est confirmée et l’autre personne lit « Ce créneau vient d’être réservé ». Total : 100 réservations, 0 doublon.

La garantie vient de la base, avec un index unique sur la plage et l’heure des réservations actives. Aucun verrou en mémoire n’intervient, donc elle tiendrait aussi avec plusieurs serveurs.

## Charge

Données : 200 étudiants, 20 enseignants, 100 cours et 2 000 réservations. Montée d’une minute, puis 5 minutes avec 50 utilisateurs. k6, l’application et la base partagent le même poste, ce qui rend la mesure plus sévère qu’avec un serveur à part.

| Page | Part | 95 % des requêtes en moins de |
|---|---|---|
| Catalogue | 50 % | 41 ms |
| Accueil étudiant | 20 % | 158 ms |
| Créneaux | 15 % | 40 ms |
| Réservation | 10 % | 43 ms |
| Examen | 5 % | 28 ms |
| **Toutes** | | **89 ms** |

- 22 483 requêtes, soit 62 par seconde, et aucune erreur.
- 902 séances réservées et 690 demandes refusées par les règles, sans détail de la règle. Aucun créneau réservé deux fois à la fin.
- Cet essai ne dit rien de RG-40 : son jeu de données place déjà des étudiants dans deux séances à la même heure, environ 9 000 paires. RG-40 a ses propres tests (`ReservationIT`).
- Mémoire la plus haute de l’application : 344 Mo sur 512. Celle de la base : 109 Mo.
- L’essai a été refait après chaque remaniement : 66 ms et 348 Mo au départ, 54 ms et 367 Mo après EQ-20, 55 ms et 392 Mo après EQ-14, 89 ms et 344 Mo après A-13 à A-30. D’autres programmes tournaient pendant ce dernier essai. Avec un seul essai par version, on ne peut pas attribuer ces écarts au code.
- L’accueil est la page la plus lente, car elle calcule la progression de chaque cursus suivi.

## Métriques du code

Le détail des 45 services est dans [metriques-code.md](metriques-code.md), écrit par `node outils/mesures.mjs`. Outils : ck 0.7.0 et JaCoCo 0.8.16.

### Avant et après remaniement

La première mesure, faite une fois les fonctions terminées, plaçait 15 services sur 23 dans la zone « élevé » pour au moins une métrique. Ils ont été découpés en trois étapes : d’abord les classes « élevé », puis LCOM (EQ-20), puis CBO (EQ-14). Les 126 tests ont été relancés après chaque étape.

| Métrique | Cible / à remanier | Maximum avant | Maximum après | « Élevé » avant | « Élevé » après |
|---|---|---|---|---|---|
| WMC | ≤ 10 / > 20 | 24 | 9 | 1 | 0 |
| DIT | ≤ 2 / > 4 | 1 | 1 | 0 | 0 |
| NOC | ≤ 3 / > 6 | 0 | 0 | 0 | 0 |
| CBO | ≤ 5 / > 10 | 18 | 5 | 11 | 0 |
| RFC | ≤ 20 / > 40 | 46 | 16 | 1 | 0 |
| LCOM | 0 / > 1 | 58 | 0 | 9 | 0 |

Exemples de découpage :

- `ArborescenceService` (LCOM 58) mêlait les domaines et les cursus : `CursusService` en est sorti.
- `ReservationService` (CBO 18) réservait et annulait : `AnnulationService`, `DroitReserver`, `PreparationReservation` et `AvisSeance` portent maintenant le reste.
- `CoursService` et `SeancesEtudiant` (LCOM 1) gardaient chacun une méthode étrangère à leurs champs : l’une est passée dans `ContenuCoursService`, l’autre dans `Reservation`.
- `ExamenService` (WMC 18) corrigeait aussi : la correction est dans `TentativeService`.

### Comment le CBO est passé de 10 à 5

Une étape précédente laissait 28 services sur 31 entre 6 et 10. Trois changements les ont ramenés à 5 au plus :

- **Les règles d’un objet sont dans cet objet.** `Reservation` refuse elle-même l’annulation d’une séance commencée, et `Plage` un chevauchement. Le service ne cite plus ni les erreurs, ni les états.
- **Un objet absent est signalé par le dépôt.** `exiger(id)` rend l’objet ou répond 404. La même vérification était écrite dans presque chaque service.
- **Un service qui faisait deux choses est coupé en deux.** On passe de 31 à 42 services. Exemples : `CursusService` et `CompositionCursus`, `DemandeService` et `DepotDiplomes`.

Une partie du couplage a changé de place, et le lecteur doit le savoir :

| Mesure ck | Avant | Après |
|---|---|---|
| CBO moyen de toutes les classes | 8,3 | 7,3 |
| CBO de `Reservation` et de `Cours` | 16 | 18 |
| CBO de `CoursController`, le plus lié après | 24 | 27 |

EQ-14 porte sur les services. Les entités, les contrôleurs et les classes techniques (sécurité, emails, visio) ne sont pas dans le seuil, et beaucoup restent au-dessus de 5 : ck y compte aussi les annotations JPA et Spring, soit 13 des 18 types de `Cours`. Les 45 services portent tous l’annotation `@ServiceMetier`, y compris ceux créés par le découpage : aucun n’échappe à la mesure. `ScoreService` (calcul pur) et `RappelService` (tâche planifiée) n’ouvrent pas de transaction, donc ne la portent pas ; leur CBO est de 4.

Ces chiffres datent du remaniement. Après A-31 à A-47, `CoursController` est à 24, `Reservation` à 19 et `Cours` à 18 ; la classe la plus liée est `ParcoursController`, à 25. Trois services se sont ajoutés depuis, `OuvertureEnseignant`, `RedactionCours` et `RedactionRessources`, ce qui en fait 45.

### JavaScript des pages

Le cahier (5.2) soumet aussi ce code à McCabe. Mesure du 31 décembre avec ESLint 9, règle `complexity`, sur les trois fichiers de `static/js` : 57 fonctions, 7 au plus (la fonction principale de `uv.js`), aucune au-dessus de 10. La commande est dans le [guide du développeur](../developpeur.md).

### Formules

- ck donne un DIT de 1 à une classe sans parent, car toute classe hérite d’`Object`.
- **LCOM** compte les paires de méthodes sans champ commun, moins les paires qui en partagent un, avec un minimum de 0. C’est la valeur comparée au seuil.
- **LCOM\*** va de 0 à 1 et mesure la part des champs que chaque méthode n’utilise pas. Elle est donnée à titre indicatif.

## Complexité Big O

| Calcul | Temps | Explication |
|---|---|---|
| Recherche de créneaux | O(p × s + c log c + r + a) | p plages de s semaines donnent c créneaux, triés à la fin. Les r réservations et a annulations sont chargées dans des ensembles, où chaque test est en temps constant |
| Correction d’un QCM | O(q) | Une seule recherche en temps constant par question, pour q questions |

Une question a dix propositions au maximum (`Redaction`), leur nombre n’entre donc pas dans le calcul. La mémoire suit la même croissance : O(c + r + a) et O(q).

## Point Fonction

Comptage IFPUG non ajusté, à partir du cahier des charges et de la fiche technique. À relire par le groupe avant de le mettre dans le rapport.

| Type | Contenu | Calcul | Points |
|---|---|---|---|
| Données internes | Comptes ; demandes et diplômes ; domaines et cursus ; cours, prérequis et ressources ; questions ; inscriptions et parcours ; tentatives ; plages ; réservations, absences et rappels | 9 faibles × 7 | 63 |
| Données externes | Aucune : JaaS et la messagerie reçoivent des données, l’application n’en lit pas | - | 0 |
| Entrées | 39 actions. Moyennes : inscription d’un enseignant, décision, début d’examen, rendu d’examen, réservation | 34 × 3 + 5 × 4 | 122 |
| Sorties | Progression, QCM corrigé, créneaux libres, séances avec score (4 × 5) ; note, coût d’annulation, accès à la salle, 7 emails (10 × 4) | 20 + 40 | 60 |
| Interrogations | 16 écrans de lecture. Moyennes : catalogue, fiche de cours, fiche de cursus, séances de l’étudiant | 12 × 3 + 4 × 4 | 52 |
| **Total** | | | **297** |

Le facteur d’ajustement n’est pas appliqué : ses 14 notes demandent un avis du groupe.
