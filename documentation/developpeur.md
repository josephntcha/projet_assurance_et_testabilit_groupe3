# Guide du développeur

Une seule application Spring Boot 4.2 en Java 21, avec des pages Thymeleaf et une base PostgreSQL 17. Les choix d’architecture sont expliqués dans la fiche technique et dans l’[architecture BMAD](../_bmad-output/initiative-universite-virtuelle/arch-spine-universite-virtuelle/arch-spine-universite-virtuelle.md).

## Lancer le code sans tout reconstruire

Il faut un JDK 21 ou plus récent, et Docker pour la base et les emails.

```
docker run -d --name uv-base -p 127.0.0.1:5432:5432 -e POSTGRES_DB=uv -e POSTGRES_USER=uv -e POSTGRES_PASSWORD=uv postgres:17-alpine
docker run -d --name uv-courrier -p 127.0.0.1:1025:1025 -p 127.0.0.1:8025:8025 axllent/mailpit
./mvnw spring-boot:run -Dspring-boot.run.arguments=demo
./mvnw spring-boot:run
```

Sous Windows, tapez les commandes de ce guide dans **Git Bash**, installé avec Git : elles y marchent telles quelles. PowerShell n’accepte ni `export`, ni `<`. Flyway crée les tables au premier démarrage.

## Structure

Le code est dans `src/main/java/bj/uac/ifri/uv`, un paquet par module.

| Paquet | Contenu |
|---|---|
| `compte` | Inscription, connexion, demandes d’enseignants, diplômes |
| `catalogue` | Domaines, cursus, cours, prérequis, ressources |
| `apprentissage` | Inscriptions, parcours, progression |
| `evaluation` | Questions, examens, QCM d’orientation |
| `tutorat` | Plages, réservations, score, absences, salle, rappels |
| `video` | Port `FournisseurVideo`, avec JaaS et la salle simulée |
| `notification` | Port `Notificateur`, avec l’envoi SMTP |
| `fichier` | Contrôle et rangement des PDF |
| `commun` | Sécurité, erreurs, dates, liens signés, démonstration |

Dans chaque paquet, un contrôleur lit la requête, un service annoté `@ServiceMetier` applique les règles dans une transaction, et un `Repository` parle à la base. Le reste :

- `src/main/resources/db/migration` : le schéma, une version par fichier. Ne modifiez jamais un fichier déjà livré, ajoutez-en un.
- `src/main/resources/templates` et `static` : les pages, la feuille de style et le JavaScript.
- `outils` : les scripts de mesure.

## Règles à respecter

- **Un refus s’explique.** Lancez `RegleNonRespectee` avec la cause et l’action possible.
- **Une règle se place dans l’objet qu’elle protège,** par exemple `Reservation.annuler`. Un objet absent est signalé par son dépôt, avec `exiger(id)`.
- **Un service cite 5 types au plus** (EQ-14). Au-delà, il fait sans doute deux choses : coupez-le, et annotez chaque morceau `@ServiceMetier` pour qu’il soit mesuré.
- **L’heure vient de `Clock`,** jamais de `Instant.now()`. Les tests avancent ainsi l’horloge de 48 heures ou de 45 jours.
- **Les conflits se règlent dans la base.** L’index `un_creneau_une_reservation` interdit deux réservations du même créneau, même demandées au même instant.
- **Un email en panne ne bloque rien.** Passez par `Expedition.tenter`, après la transaction.
- **Rien de calculable n’est stocké :** ni les créneaux, ni les notes, ni les scores.
- **Une nouvelle adresse se protège.** Déclarez son rôle dans `Securite` : un test échoue si une adresse est oubliée.

## Tests

| Niveau | Commande | Besoin |
|---|---|---|
| Unitaires et intégration | `./mvnw verify` | Docker, pour Testcontainers |
| Une seule classe | `./mvnw verify -Dit.test=ReservationIT` | Docker |
| Bout en bout, Chrome et Firefox | `npm test` | L’application avec la démonstration |
| Charge | voir ci-dessous | Docker |

Le nom de chaque test commence par le cas ou la règle qu’il vérifie, par exemple « CT-49 : … ». La table des résultats s’appuie dessus.

### Bout en bout

```
npm ci
npx playwright install chromium firefox
docker compose run --rm app demo --effacer
npm test
```

Rechargez la démonstration avant chaque campagne, au début d’une demi-heure (par exemple à 14 h 02) : la séance en cours finit à la demi-heure suivante, et les deux essais de la salle échouent après. La campagne dure cinq à six minutes. Évitez entre 23 h et minuit : la salle ouverte passe alors au lendemain, et les deux essais de la salle échouent. `UV_ADRESSE` et `UV_MAILPIT` visent une autre installation que `localhost:8080` et `localhost:8025`.

### Charge et arrêt brutal

Le jeu de charge **vide la base** : utilisez une pile à part, nommée ici `uv-charge`.

```
export UV_PORT=8090 UV_PORT_EMAIL=8035
docker compose -p uv-charge up -d --build --wait
docker compose -p uv-charge exec -T base psql -q -U uv -d uv < tests/charge.sql
node outils/panne.mjs uv-charge
docker compose -p uv-charge --profile charge run --rm charge
docker compose -p uv-charge down -v
```

L’essai de charge dure 6 minutes. Pendant ce temps, `docker stats` montre la mémoire. Pour un essai rapide, ajoutez `-e MONTEE=10s -e DUREE=30s` après `--rm`.

## Mesurer la qualité

```
./mvnw verify
npm test
node outils/resultats.mjs
node outils/mesures.mjs documentation/qualite/metriques-code.md
```

`resultats.mjs` réécrit la [table des résultats](qualite/table-des-resultats.md) à partir des rapports de tests. Le résultat d’un cas manuel se saisit dans `qualite/cas.json`, champ `manuel`. `mesures.mjs` écrit les [métriques ck et JaCoCo](qualite/metriques-code.md). Leur lecture, dans [mesures.md](qualite/mesures.md), se met à jour à la main. ck s’arrête sur un `switch` écrit directement comme argument d’un appel : passez par une variable.

Pour la complexité du JavaScript, cette commande liste chaque fonction. Une valeur au-dessus de 10 est à corriger :

```
npx --yes eslint@9 --no-config-lookup --rule '{"complexity":["warn",0]}' src/main/resources/static/js
```

## Décisions prises pendant la réalisation

- **`GET /enseignant/cours` et `GET /enseignant`** s’ajoutent aux adresses de la fiche technique. La première liste les cours de l’enseignant. La seconde est son arrivée après la connexion : elle mène à ses séances, ou au dépôt des diplômes s’il n’a pas encore de demande.
- **Une plage dure un an au plus,** pour qu’une erreur de date ne crée pas des milliers de créneaux.
- **L’inscription dit quand un email est déjà pris,** comme les maquettes. La page « Mot de passe oublié », elle, donne toujours la même réponse.
- **RG-40, à valider par le groupe : un étudiant n’a pas deux séances en même temps.** Tout tient dans `ReservationRepository` : retirez `exigerEtudiantLibre` et `estOccupe` pour revenir en arrière, avec les tests RG-40 et la phrase du guide.
- **RG-41, à valider par le groupe : un enseignant confirme son email,** comme un étudiant. Pour revenir en arrière, il faut reprendre :
  - `Utilisateur` : `peutSeConnecter`, `attendConfirmation`, `reprendreInscription` et `reinitialiser` ;
  - `InscriptionCompte`, `CompteService.enseignant`, `UtilisateurRepository.inscrire` et `CompteController` (page d’arrivée) ;
  - `DemandeRepository.ouvertes` et `DemandeEnseignant.decider` ;
  - `inscription.html`, le guide d’utilisation et les tests RG-41. `V4__email_enseignant.sql` reste : une migration livrée ne se retire pas, et celle-ci ne gêne pas l’ancienne règle.
- **L’enseignant dépose ses diplômes après la confirmation, à valider par le groupe.** Il s’inscrit, confirme son email, puis envoie sa demande depuis `/enseignant/demande`. Personne ne peut donc déposer ou remplacer une demande avec l’email d’un autre. La fiche technique (5.5) enregistre le compte, la demande et les diplômes ensemble. Pour revenir en arrière : le champ des diplômes dans `inscription.html` et `uv.js`, `CompteController.inscrire`, et un service qui appelle `InscriptionCompte.enseignant` puis `DepotDiplomes.deposer` dans la même transaction.
- **Une demande déposée avant la confirmation reste protégée.** L’inscription le permettait entre `V4` et ce changement, une base peut donc en contenir. L’administrateur ne la voit pas et ne peut pas la décider. Elle disparaît, avec ses fichiers (`MenageDiplomes`), si la personne se réinscrit ou change son mot de passe avant de confirmer.
- **RG-42, à valider par le groupe : deux cours publiés n’ont pas le même titre,** majuscules ou non. Un brouillon reste libre. Dans une base qui a déjà des doublons, `V5__titre_unique.sql` garde le titre du plus ancien et ajoute leur numéro aux autres. Pour revenir en arrière : `CoursRepository.exigerTitreLibre` et ses deux appels, les tests RG-42, la phrase du guide, et une nouvelle migration avec `DROP INDEX cours_titre_publie`.
- **Le lien de confirmation demande le mot de passe.** Le lien prouve que l’adresse est à la personne, le mot de passe prouve que c’est elle qui s’est inscrite.
- **Le formulaire d’un cours s’enregistre en entier ou pas du tout** (`RedactionCours`). Deux enregistrements au même instant passent l’un après l’autre, grâce à un verrou consultatif de PostgreSQL (`CoursRepository.attendreSonTour`). Il tient aussi avec plusieurs serveurs.
- **Des prérequis ne tournent pas en rond** (`Cours.exiger`), et une question a 10 réponses au plus (`Redaction`).

## Limites connues

- Aucune limite au nombre d’essais de connexion. À ajouter avant une mise en ligne.
- Changer de mot de passe ne ferme pas les sessions déjà ouvertes sur d’autres appareils.
- Quand la messagerie est arrêtée, une réservation attend jusqu’à 6 secondes : les deux emails sont essayés avant d’afficher la page, qui peut ainsi dire qu’ils ne sont pas partis.
- Trois demandes « Commencer l’examen » envoyées au même instant par un programme ouvrent plusieurs tentatives, comme trois clics successifs. Dans la page, le bouton se bloque après le premier clic.
- Le PDF d’une ressource retirée reste sur le disque, sans être accessible.
- Tant qu’un email n’est pas confirmé, une personne qui se réinscrit avec cette adresse remplace le nom et le mot de passe, et le premier lien ne marche plus. La vraie personne s’inscrit de nouveau. Aucun diplôme n’est perdu, car il n’y en a pas encore.
- Un enseignant qui confirme son email sans déposer ses diplômes ne reçoit pas de rappel. Il retrouve cette étape à chaque connexion.
- Au-delà de 100 Mo, un envoi sans JavaScript peut afficher une coupure de connexion au lieu du message.
- L’application parle HTTP. Le HTTPS se place devant, avec un serveur mandataire.
- La salle simulée ne transmet ni son ni image. La salle JaaS n’a pas encore été essayée avec un vrai compte.
