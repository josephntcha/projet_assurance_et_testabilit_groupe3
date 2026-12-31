# Mesures de qualité

Mesures du 31 décembre 2026, version 1.0.0, après les corrections A-31 à A-50 et le dépôt des diplômes après la confirmation. La charge (EQ-11, EQ-12) et l’arrêt brutal (EQ-07) ont été mesurés le même jour, juste avant A-48 à A-50, qui ne touchent aucune page de l’essai de charge, sauf une phrase du catalogue. Poste : Intel Core i7-7600U à 2,80 GHz, 4 processeurs logiques, 15,5 Go de mémoire, Linux, tout dans Docker.

**Bilan :** 15 mesures atteintes, 1 non atteinte à ce jour (EQ-05, expliquée plus bas) et 4 à faire par des personnes (EQ-03, EQ-08, EQ-09, EQ-17). EQ-19 est faite pour moitié : reste Windows. Sur les 89 cas, 87 sont réussis, aucun n’échoue, et 2 restent à faire à la main (CT-69 et CT-89).

## Les 21 mesures

| N° | Mesure | Seuil | Obtenu | Verdict |
|---|---|---|---|---|
| EQ-01 | Exigences EF et RG avec un test réussi | 100 % | 100 %, 62 sur 62. Les règles ajoutées RG-40, RG-41 et RG-42 ont aussi leurs tests, mais ne comptent pas dans ce total | Atteint |
| EQ-02 | Notes, scores et progressions justes | 100 % | 100 % des cas de calcul (CT-22 à CT-41, CT-57 à CT-65) | Atteint |
| EQ-03 | Salle JaaS sous Chrome et Firefox | Conforme | Pas mesuré : il faut un compte JaaS. La salle simulée passe sous les deux | À faire |
| EQ-04 | Accès interdits refusés | 100 % | 100 %, chaque adresse essayée avec chaque rôle (CT-77 à CT-82) | Atteint |
| EQ-05 | 1 − anomalies / cas exécutés | ≥ 95 % | 42,5 % constaté à ce jour : 50 anomalies trouvées, toutes corrigées, pour 87 cas exécutés | Non atteint à ce jour |
| EQ-06 | Continuer sans visio, puis sans email | Conforme | Réservation gardée et message affiché (CT-70, CT-76) | Atteint |
| EQ-07 | Réservations perdues après un arrêt brutal | 0 | 0 sur 20, relance en 20 s, base et application comprises (`outils/panne.mjs`) | Atteint |
| EQ-08 | Première réservation, médiane de 5 personnes | ≤ 5 min | Pas mesuré | À faire |
| EQ-09 | Tâches réussies sans documentation | ≥ 80 % | Pas mesuré | À faire |
| EQ-10 | Clics pour réserver | ≤ 4 | 4 au plus (CT-47) | Atteint |
| EQ-11 | Temps de 95 % des requêtes, 50 utilisateurs | < 2 s | 64 ms | Atteint |
| EQ-12 | Mémoire la plus haute du conteneur | ≤ 512 Mo | 349 Mo | Atteint |
| EQ-13 | McCabe par méthode | ≤ 10 | 10 au plus, sur 818 méthodes Java et 57 fonctions JavaScript | Atteint |
| EQ-14 | CBO de chaque service | ≤ 5 | 5 au plus, pour les 43 services | Atteint |
| EQ-15 | Régression après correction | 0 | 0 à la dernière campagne | Atteint |
| EQ-16 | Couverture des services métier | ≥ 80 % | 100,0 % des lignes | Atteint |
| EQ-17 | Installation par une personne extérieure | ≤ 15 min | Pas mesuré. Première construction sur ce poste : 1 min 38 s, images de base déjà téléchargées | À faire |
| EQ-18 | Modules touchés pour changer de visio | 1 | 1, vérifié par un test sur les dépendances | Atteint |
| EQ-19 | Fonctionne sous Linux et sous Windows | Conforme | Vérifié sous Linux | À finir sous Windows |
| EQ-20 | LCOM de chaque service | 0 | 0 pour les 43 services | Atteint |
| EQ-21 | Doublons sur 100 doubles réservations | 0 | 0 (CT-49) | Atteint |

### EQ-05 : ce qui est constaté à ce jour

L’application n’est pas encore livrée. La valeur retenue compte donc **toutes les anomalies trouvées depuis le début**, corrigées ou non : c’est la formule du cahier (5.1) et du plan qualité (chapitre 2). Elle vaut **42,5 %, sous le seuil de 95 %**.

**Comparaison par étape.** À chaque étape, 87 cas du plan sur 89 étaient exécutés.

| Étape | Date | Anomalies nouvelles | EQ-05 de l’étape seule | Total trouvé | EQ-05 depuis le début |
|---|---|---|---|---|---|
| Premier développement (A-01 à A-08) | 24 décembre | 8 | 90,8 % | 8 | 90,8 % |
| Essais du groupe (A-09) | 28 décembre | 1 | 98,9 % | 9 | 89,7 % |
| Corrections du groupe (A-10 à A-12) | 28 décembre | 3 | 96,6 % | 12 | 86,2 % |
| Analyse avant évaluation (A-13 à A-30) | 30 décembre | 18 | 79,3 % | 30 | 65,5 % |
| Revue de code (A-31 à A-47) | 31 décembre | 17 | 80,5 % | 47 | 46,0 % |
| Derniers contrôles (A-48 à A-50) | 31 décembre | 3 | 96,6 % | 50 | 42,5 % |

**Comparaison des façons de compter, au 31 décembre 2026.**

| Ce que l’on compte | Calcul | Résultat | Seuil de 95 % |
|---|---|---|---|
| **Toutes les anomalies trouvées (valeur retenue)** | 1 − 50 / 87 | **42,5 %** | Non atteint |
| Les anomalies encore ouvertes, avant A-48 à A-50 | 1 − 3 / 87 | 96,6 % | Atteint |
| Les anomalies encore ouvertes, après ces corrections | 1 − 0 / 87 | 100 % | Atteint |
| Les cas du plan réussis (plan 1.2) | 87 / 89 | 97,8 % | Atteint |

Ce que montre la comparaison :

- **La baisse vient de la recherche, pas d’une application devenue moins bonne.** Les étapes n’ont pas cherché de la même façon : l’analyse et la revue ont trouvé 35 des 50 anomalies en deux jours. Les étapes ne se comparent donc pas comme des campagnes identiques.
- **Le plan de test était trop étroit.** Les 87 cas ont réussi à chaque étape. Parmi ces 35 anomalies, une seule fait échouer un cas exécuté tel que le plan l’écrit (A-18, CT-86) et une autre concerne un cas jamais lancé (A-14, CT-69). Les 33 autres viennent de situations que le plan ne prévoyait pas ; des essais ont été ajoutés pour elles.
- **Corriger ne fait pas remonter la valeur retenue,** car elle compte les anomalies trouvées, et les 50 sont corrigées. Les 100 % de la dernière ligne sont donc attendus : ils disent qu’aucun défaut connu ne reste, pas qu’il n’y en a plus.
- **Le total mélange deux échelles :** les anomalies de tout le développement, et les cas d’une seule campagne.

**Mesure de livraison, à faire les 5 et 6 janvier** (plan 6.1) : compter les anomalies trouvées au premier passage de la campagne, avec CT-69 et CT-89, sans la relancer après correction. Avec 89 cas exécutés, 4 anomalies au plus laissent EQ-05 au-dessus de 95 %. Les fiches sont dans [anomalies.md](anomalies.md).

## Double réservation, l’exemple du sujet

Deux étudiants demandent le même créneau au même instant, 100 fois de suite, sur une vraie base PostgreSQL (CT-49). À chaque fois, une réservation est confirmée et l’autre personne lit « Ce créneau vient d’être réservé ». Total : 100 réservations, 0 doublon.

La garantie vient de la base, avec un index unique sur la plage et l’heure des réservations actives. Aucun verrou en mémoire n’intervient, donc elle tiendrait aussi avec plusieurs serveurs.

## Charge

Données : 200 étudiants, 20 enseignants, 100 cours et 2 000 réservations. Montée d’une minute, puis 5 minutes avec 50 utilisateurs. k6, l’application et la base partagent le même poste, ce qui rend la mesure plus sévère qu’avec un serveur à part.

| Page | Part | 95 % des requêtes en moins de |
|---|---|---|
| Catalogue | 50 % | 27 ms |
| Accueil étudiant | 20 % | 128 ms |
| Créneaux | 15 % | 25 ms |
| Réservation | 10 % | 26 ms |
| Examen | 5 % | 17 ms |
| **Toutes** | | **64 ms** |

- 23 013 requêtes, soit 64 par seconde, et aucune erreur, ni dans les réponses ni dans le journal du serveur. La réponse la plus lente a pris 0,8 s.
- 953 séances réservées et 734 demandes refusées par les règles, sans détail de la règle. Aucun créneau réservé deux fois à la fin.
- Aucune des 953 séances réservées pendant l’essai n’en chevauche une autre du même étudiant (RG-40). Le jeu de données, lui, en place déjà à la même heure, environ 9 000 paires : il ne passe pas par les règles de l’application. RG-40 a ses propres tests (`ReservationIT`).
- Mémoire la plus haute de l’application : 349 Mo sur 512, lue toutes les quelques secondes avec `docker stats`. Le pic noté par le noyau, cache de fichiers compris, est de 355 Mo. Celle de la base : 119 Mo avec `docker stats`.
- L’essai a été refait après chaque remaniement : 66 ms et 348 Mo au départ, 54 ms et 367 Mo après EQ-20, 55 ms et 392 Mo après EQ-14, 89 ms et 344 Mo après A-13 à A-30, 64 ms et 349 Mo après A-31 à A-47. D’autres programmes tournaient sur le poste. Avec un seul essai par version, on ne peut pas attribuer ces écarts au code.
- L’accueil est la page la plus lente, car elle calcule la progression de chaque cursus suivi.

## Métriques du code

Le détail des 43 services est dans [metriques-code.md](metriques-code.md), écrit par `node outils/mesures.mjs`. Outils : ck 0.7.0 et JaCoCo 0.8.16.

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

EQ-14 porte sur les services. Les entités, les contrôleurs et les classes techniques (sécurité, emails, visio) ne sont pas dans le seuil, et beaucoup restent au-dessus de 5 : ck y compte aussi les annotations JPA et Spring, soit 13 des 18 types de `Cours`. Les 43 services portent tous l’annotation `@ServiceMetier`, y compris ceux créés par le découpage : aucun n’échappe à la mesure. `ScoreService` (calcul pur) et `RappelService` (tâche planifiée) n’ouvrent pas de transaction, donc ne la portent pas ; leur CBO est de 4.

Ces chiffres datent du remaniement. Après A-31 à A-47, `CoursController` est à 24, `Reservation` à 19 et `Cours` à 18 ; la classe la plus liée est `ParcoursController`, à 25. Depuis, `RedactionCours` et `RedactionRessources` se sont ajoutés, et `InscriptionCompte` remplace les deux services d’inscription : on en compte 43.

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
| Entrées | 39 actions. Moyennes : dépôt des diplômes d’un enseignant, décision, début d’examen, rendu d’examen, réservation | 34 × 3 + 5 × 4 | 122 |
| Sorties | Progression, QCM corrigé, créneaux libres, séances avec score (4 × 5) ; note, coût d’annulation, accès à la salle, 7 emails (10 × 4) | 20 + 40 | 60 |
| Interrogations | 16 écrans de lecture. Moyennes : catalogue, fiche de cours, fiche de cursus, séances de l’étudiant | 12 × 3 + 4 × 4 | 52 |
| **Total** | | | **297** |

Le facteur d’ajustement n’est pas appliqué : ses 14 notes demandent un avis du groupe.
