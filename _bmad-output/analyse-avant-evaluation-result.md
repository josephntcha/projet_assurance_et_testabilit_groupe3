---
title: "Corrections des points de l'analyse avant évaluation"
ticket: ""
source: "docs/analyse-avant-evaluation.pdf"
status: built
interactive: false
review: "low"
baseline_revision: "f1f0171fc136ff2aa1b887d1e68750384330f21e"
---

Rien n'est commité. Le détail de chaque défaut (étapes, attendu, obtenu, correction) est dans [anomalies.md](../documentation/qualite/anomalies.md).

## Verification & AC Proof

| ID | Implementation | Executed Test / Command | Observed Result |
|---|---|---|---|
| Faille 1 | `Quinzaine`, `SeancesEnseignant`, `enseignant/seances.html` | `ReservationIT.seanceLointaine`, `creneauLibreLointain` | Échec sur f1f0171, réussi ensuite |
| Faille 2 | `VideoJaas.clePrivee` | `VideoTest.cleDeSshKeygen`, clé réelle dans Docker | Salle 503 avant, 200 avec jeton ensuite. Vrai compte JaaS : NOT VERIFIED |
| Faille 3 (RG-40) | `ReservationRepository.exigerEtudiantLibre` | `ReservationIT.seancesEnMemeTemps` | Échec avant, réussi ensuite. `heureLiberee` et `seanceJusteAvant` passaient déjà : leur valeur est prouvée par mutation, plus bas |
| Faille 4 | `error.html`, `uv.js` | Deux essais CT-87 de `ecrans.spec.js` | Échec avant, réussi ensuite |
| Faille 5 (RG-41) | `OuvertureEnseignant`, `Utilisateur`, `V4__email_enseignant.sql` | `CompteIT.emailDUnAutre`, `enseignantInscritDeuxFois` | Échec avant, réussi ensuite. V4 essayée sur une base existante |
| Faille 6 | `creneaux.html` | `ReservationIT.nomDuCreneau`, essai axe CT-86 | Échec avant, réussi ensuite |
| Défauts légers | fiches A-18 à A-30 | tests cités par leur cas, essais Docker à la main pour A-29 et A-30 | Échec avant, réussi ensuite |
| Documentation | `documentation/`, `DEMARRAGE.md`, `README.md` | Sauvegarde, restauration, premier administrateur, journal, SMTP avec STARTTLS | Procédures exécutées |
| Preuves A-01 à A-07 | aucune | Correction retirée dans une copie, puis test lancé | Échec pour A-02 à A-07. A-01 : voir `anomalies.md` |
| Campagne après cette première étape | aucune | `./mvnw verify`, `npx playwright test` | 152 et 58 essais, 0 échec |
| Constats de la revue « high » | 19 points cochés plus bas, fiches A-31 à A-47 | tableau « Preuves des corrections » | Test vu en échec avant chaque changement de comportement, réussi ensuite |
| Campagne finale, 31 décembre | aucune | `./mvnw verify`, `npx playwright test` | 198 tests Java et 68 essais navigateur (34 sous Chrome, 34 sous Firefox), 0 échec. 45 services : CBO 5 au plus, LCOM 0. McCabe : 10 au plus en Java, 7 en JavaScript |

## Review

Niveau « low », deux passes par l'auteur des corrections. Corrigé pendant la revue : « Retirer » perdait encore un lien rempli, CBO de `CompteService` à 6, phrase inexacte sur la page des séances, essai CT-86 exposé à un conflit entre navigateurs. Aucun constat rejeté.

Non corrigé : trois demandes « Commencer l'examen » envoyées au même instant par un programme ouvrent plusieurs tentatives, limite écrite dans `developpeur.md`.

Non vérifié : macOS, Windows, lecteur d'écran, vrai compte JaaS, vrai fournisseur d'emails.

## Code Review

### 2026-12-30

**Code review complete.** 4 `decision-needed`, 16 `patch`, 5 `defer`, 5 rejected.
Niveau « high », modifications non commitées sur `f1f0171fc136ff2aa1b887d1e68750384330f21e`. Aucun code modifié. « Reproduit » : essai lancé dans une copie isolée.

- [x] [Review][Patch] Ouvrir le lien de confirmation active le mot de passe de la personne qui s'est inscrite en dernier — un inconnu qui s'inscrit avec l'email d'un autre obtient un compte confirmé si la vraie personne clique. S'il se réinscrit sur la demande en attente d'un enseignant, il la supprime. Options : 1. demander le mot de passe sur la page de confirmation ; 2. ajouter « Vous n'avez rien demandé ? N'ouvrez pas ce lien » et l'écrire dans les limites. Recommended: 1 — la phrase seule ne protège pas la vraie inscription. Choix (2026-12-30) : option 1, demander le mot de passe sur la page de confirmation.
- [x] [Review][Patch] Les diplômes d'une demande remplacée restent sur le disque — limite déjà écrite, mais ce sont des documents personnels. Options : 1. supprimer les fichiers après l'enregistrement ; 2. garder la limite. Recommended: 1 — ENF-04. Choix (2026-12-30) : option 1, supprimer les fichiers.
- [x] [Review][Defer] V4 confirme aussi les enseignants dont la demande est encore à l'étude — leur email n'a jamais été vérifié. Options : 1. limiter aux administrateurs et aux demandes acceptées ; 2. garder. Recommended: 2 — aucun vrai compte n'existe avant l'évaluation. Choix (2026-12-30) : option 2, garder, si aucun vrai compte n'existe.
- [x] [Review][Patch] Deux cours peuvent porter le même titre — un prérequis pointe alors vers le plus ancien. Options : 1. refuser le doublon à la publication ; 2. l'écrire dans les limites. Recommended: 2 — aucune règle du cahier ne l'interdit. Choix (2026-12-30) : option 1, refuser le doublon.
- [x] [Review][Patch] « Publier » avec un lien ou un prérequis refusé répond 409 mais publie le cours ; même ordre pour « Retirer » (reproduit) [src/main/java/bj/uac/ifri/uv/catalogue/CoursController.java:109]
- [x] [Review][Patch] Aucun verrou sur le compte : l'ancien lien ouvert pendant une réinscription rétablit l'ancien mot de passe, une confirmation peut être effacée, un lien de mot de passe sert deux fois (10 essais sur 10), deux réinscriptions ensemble donnent une erreur 500 (reproduit) [src/main/java/bj/uac/ifri/uv/compte/UtilisateurRepository.java:30]
- [x] [Review][Patch] Une réinscription retire son rôle à un administrateur dont l'email n'est pas confirmé (reproduit) [src/main/java/bj/uac/ifri/uv/compte/Utilisateur.java:103]
- [x] [Review][Patch] « Retirer » un prérequis encore présent dans le champ le remet aussitôt (reproduit) [src/main/java/bj/uac/ifri/uv/catalogue/CoursController.java:111]
- [x] [Review][Patch] Un PDF trop lourd bloque le formulaire sans message après un retour à « Étudiant », ou dans une section repliée (reproduit, Chrome et Firefox) [src/main/resources/static/js/uv.js:44]
- [x] [Review][Patch] 5 fichiers de 9 Mo, ou un fichier de 30 Mo sans JavaScript : Firefox affiche une erreur de connexion, et le message parle d'un fichier au lieu du total de 40 Mo (reproduit) [src/main/resources/application.properties:30]
- [x] [Review][Patch] Un créneau ponctuel à plus d'un an est réservable, mais l'enseignant ne le voit pas ; « Créneaux suivants » tourne sur place à la limite (reproduit) [src/main/java/bj/uac/ifri/uv/tutorat/Quinzaine.java:10]
- [x] [Review][Patch] RG-41 : la décision par requête directe ignore la confirmation, et « Mot de passe oublié » confirme le compte en gardant la demande déposée par un autre (reproduit) [src/main/java/bj/uac/ifri/uv/compte/DemandeRepository.java:25]
- [x] [Review][Patch] Base arrêtée : la connexion répond « Email ou mot de passe incorrect » (reproduit) [src/main/java/bj/uac/ifri/uv/commun/Securite.java:58]
- [x] [Review][Patch] Vrai serveur d'emails : STARTTLS n'est pas exigé alors que le guide l'affirme ; le port 587 reste actif si l'hôte est vide ; un mot de passe avec `$` ou ` #` est coupé (reproduit pour `$`) [src/main/resources/application.properties:22]
- [x] [Review][Patch] Énoncé, réponses et motif sans longueur maximale ; un caractère nul donne « existe déjà » ou un titre vide (reproduit) [src/main/java/bj/uac/ifri/uv/commun/RegleNonRespectee.java:22]
- [x] [Review][Patch] Prérequis en rond par un cours intermédiaire : le message accuse le mauvais cours (reproduit) [src/main/java/bj/uac/ifri/uv/catalogue/Cours.java:106]
- [x] [Review][Patch] Sauvegarde créée dans le dépôt sans être exclue de Git, et restauration sans redémarrage [documentation/installation.md:64]
- [x] [Review][Patch] Tests manquants : V4 et la borne « avant » de RG-40 (les deux cassées exprès, tous les tests passent), limite de 5 000 caractères, titre de lien seul, champs gardés après un refus, prérequis d'un brouillon sur lui-même, textes d'erreur 403 et 5xx, démonstration du soir, long nom de PDF [src/test/java/bj/uac/ifri/uv/tutorat/ReservationIT.java:211]
- [x] [Review][Patch] Phrases fausses ou incomplètes : chevauchements dans mesures.md:64 (9 000 paires semées par charge.sql), anomalies.md:5 et A-27, retour en arrière de RG-41 dans developpeur.md:105, EQ-01 sans RG-40 ni RG-41, commande McCabe JavaScript absente, terminal Windows de DEMARRAGE.md:47, `heureLiberee` cité comme preuve et « Commencer l'examen » non corrigé absents de ce fichier [documentation/qualite/mesures.md:64]
- [x] [Review][Patch] Petits défauts : annuler un créneau ramène à la première page, titre de PDF sans fichier perdu, section PDF refermée après un refus, titre « Accès refusé » pour une page inconnue, commentaire de VideoJaas inexact [src/main/java/bj/uac/ifri/uv/tutorat/DisponibiliteController.java:87]
- [x] [Review][Defer] Email lent et délai de base de 5 s [src/main/resources/application.properties:9] — deferred: à mesurer avec k6 et un serveur d'emails muet
- [x] [Review][Defer] File d'emails en arrière-plan sans limite, perdue au redémarrage [src/main/java/bj/uac/ifri/uv/compte/EnvoiCourrierCompte.java:43] — deferred: à mesurer sous charge
- [x] [Review][Defer] Une requête par séance sur la page de l'enseignant [src/main/java/bj/uac/ifri/uv/tutorat/LignesSeances.java:27] — deferred: à mesurer sur /seances avec les données de charge
- [x] [Review][Defer] Deux enseignants peuvent créer un rond de prérequis au même instant [src/main/java/bj/uac/ifri/uv/catalogue/Cours.java:104] — deferred: sans effet visible, le parcours ne boucle pas
- [x] [Review][Defer] Commandes de sauvegarde dans Git Bash [documentation/installation.md:64] — deferred: à essayer sous Windows

Rejected :
- RG-40 contournable par deux demandes simultanées : faux, `DroitReserver.java:27` verrouille l'étudiant avant le contrôle.
- Créneau cliqué avant le script perdu sous Safari : effet mineur, non reproductible ici.
- Condition « réservation active » répétée dans trois requêtes : style, sans effet aujourd'hui.
- Preuve de A-06 sans journal : invérifiable après coup, effet mineur.
- Fiche technique, 320 px et NVDA absents du dépôt : les PDF étaient hors du périmètre.

## Corrections de la revue « high » (31 décembre 2026)

Les 19 points `[Review][Patch]` sont corrigés. Rien n'est commité.

### Preuves des corrections

Les tests ont été écrits puis lancés sur l'application inchangée : 39 échecs sur 151 dans les tests d'intégration, 1 dans `EnvoyeurEmailTest`, et 6 essais navigateur sur 6 sous Chrome et sous Firefox. Tous réussissent après la correction. Le journal du lancement navigateur en échec n'a pas été gardé : ses messages ne sont pas cités.

| Point | Test | Échec observé avant la correction |
|---|---|---|
| Mot de passe à la confirmation (A-32) | `CompteIT.lienSeul`, `confirmationMauvaisMotDePasse`, essai EF-01 de `comptes.spec.js` | 200 attendu, 302 obtenu ; 409 attendu, 302 obtenu |
| Diplômes d'une demande remplacée (A-44) | `CompteIT.diplomesRemplaces` | « Expecting path: …/diplomes/1.pdf not to exist » |
| Deux cours au même titre (A-45, RG-42) | `CatalogueIT.titreDejaPris`, `titreDejaPrisEnsemble`, `DonneesIT.titresEnDouble` | 409 attendu, 302 obtenu ; la seconde publication n'attend aucun verrou ; doublons inchangés |
| « Publier » et « Retirer » avec un ajout refusé (A-31) | `CatalogueIT.publierToutOuRien`, `retirerToutOuRien` | « Brouillon » absent de la page ; 1 prérequis attendu, 0 obtenu |
| Verrou sur le compte (A-33) | `CompteIT.ancienLienPendantInscription`, `inscriptionPendantConfirmation`, `lienDeuxFoisEnsemble`, `deuxInscriptionsEnsemble` | `/connexion?erreur` attendu, `/seances` obtenu ; compte non confirmé ; ["200", "200"] ; ["200", "500 StaleStateException"] |
| Administrateur non confirmé (A-34) | `CompteIT.administrateurGarde` | 409 attendu, 200 obtenu |
| « Retirer » un prérequis saisi (A-35) | `CatalogueIT.retirerPrerequisSaisi` | 0 attendu, 1 obtenu |
| PDF trop lourd dans un champ caché (A-36) | Deux essais CT-87 de `ecrans.spec.js` | Échec sous les deux navigateurs |
| Envoi de plus de 40 Mo (A-37) | `SecuriteIT.envoiTropLourd`, deux essais CT-87 de `ecrans.spec.js` | « Cet envoi est trop lourd. » absent ; échec sous les deux navigateurs |
| Créneau à plus d'un an, « Créneaux suivants » (A-38) | `ReservationIT.plagePonctuelleLointaine`, `derniereQuinzaine` | 409 attendu, 302 obtenu ; lien vers le 2028-01-11 absent |
| Décision et « Mot de passe oublié » sans confirmation (A-39) | `CompteIT.decisionAvantConfirmation`, `oubliRetireLaDemande` | 409 attendu, 302 obtenu ; 0 demande attendue, 1 obtenue |
| Base arrêtée (A-40) | `CompteIT.connexionSansBase` | `/connexion?indisponible` attendu, `/connexion?erreur` obtenu |
| Vrai serveur d'emails (A-41) | `EnvoyeurEmailTest.chiffrementExige` | « Expecting code to raise a throwable » |
| Longueurs maximales (A-42) | `EvaluationIT.questionTropLongue`, `CompteIT.motifTropLong`, `CatalogueIT.limiteCursus` | 409 attendu, 302 obtenu |
| Caractère nul (A-42) | `CatalogueIT.caracteresNuls`, `EvaluationIT.questionCaractereNul`, `CompteIT.emailCaractereNul` | 409 attendu, 302 obtenu ; redirection attendue, 409 obtenu ; 200 attendu, 409 obtenu |
| Prérequis en rond (A-43) | Cas RG-06 de `CatalogueIT` | « en passant par Python » absent |
| Petits défauts (A-46) | `ReservationIT.retourApresAnnulation`, `CatalogueIT.titreDePdfSansFichier`, `sectionPdfOuverte`, `SecuriteIT.pageInaccessible` | Champ `depuis` absent ; 409 attendu, 302 obtenu ; section fermée ; « Page inaccessible » absent |

Six de ces 39 échecs viennent de tests plus anciens, adaptés parce que la confirmation demande maintenant le mot de passe. Deux tests nouveaux, `effacementImpossible` et `oubliApresConfirmation`, échouaient seulement parce que cette page n'existait pas encore : c'est la mutation qui prouve leur valeur.

Sans test automatique, vérifié à la main :

| Point | Vérification |
|---|---|
| Port 587 et mots de passe avec `$`, ` #` ou `\'` (A-41) | `docker compose config` avec l'hôte vide, puis rempli : les valeurs sortent intactes, STARTTLS n'est exigé que si un hôte est donné |
| Sauvegarde hors de Git, redémarrage après restauration (A-47) | `git check-ignore uv.dump fichiers.tgz` ; le redémarrage est une étape du guide, relue |
| Mise à jour d'une base existante | Base de démonstration restée à V4 : V5 s'applique et l'application démarre |
| `tests/charge.sql` avec RG-42 | Chargé sur le schéma V5 : 100 cours, 100 titres différents, aucune erreur |
| Caractère nul dans un vrai formulaire | Inscription envoyée au vrai serveur : le prénom « Nu\0l » est enregistré « Nul », un prénom qui ne contient que ce caractère est refusé (409) |
| Phrases fausses, commentaire de `VideoJaas` | Relecture |

### Contrôle par mutation

Chaque ligne casse exprès le code dans une copie, puis lance les tests. Sur 32 mutations, 31 ont été détectées du premier coup. La dernière a montré un test trop faible : il a été renforcé, puis la mutation a été détectée. Les deux mutations qui survivaient pendant la revue (`r.debut < :fin` retiré, `role <> 'ETUDIANT'` inversé) sont maintenant détectées : première et troisième lignes.

| Code cassé | Tests lancés | Résultat |
|---|---|---|
| RG-40 : borne « avant » retirée (r.debut < :fin) | `ReservationIT` | 1 échec sur 23 |
| RG-40 : borne « après » retirée | `ReservationIT` | 3 échecs sur 23 |
| V4 : rôle inversé | `DonneesIT` | 1 échec sur 6 |
| RG-40 : séances annulées comptées | `ReservationIT` | 1 échec sur 23 |
| V5 : doublons existants non renommés | `DonneesIT` | 1 échec sur 6 |
| V5 : index sensible aux majuscules | `DonneesIT,CatalogueIT` | 2 échecs sur 39 |
| Verrou du lien retiré | `CompteIT` | 2 échecs sur 39 |
| Verrou de l’inscription retiré | `CompteIT` | 2 échecs sur 39 |
| Fichier effacé avant la validation | `CompteIT` | 1 échec sur 39 |
| Échec d’effacement non rattrapé | `CompteIT` | Survivante, puis 1 échec sur 39 avec le test renforcé (`effacementImpossible` lit aussi le journal) |
| Administrateur non protégé | `CompteIT` | 1 échec sur 39 |
| Mot de passe non vérifié à la confirmation | `CompteIT` | 1 échec sur 39 |
| Demandes effacées même après confirmation | `CompteIT` | 1 échec sur 39 |
| Formulaire de cours sans transaction commune | `CatalogueIT` | 2 échecs sur 33 |
| Description : 6 000 caractères | `CatalogueIT` | 1 échec sur 33 |
| Retour à la ligne compté pour deux | `CatalogueIT` | 1 échec sur 33 |
| Titre de lien seul ignoré | `CatalogueIT` | 1 échec sur 33 |
| Prérequis non réaffiché après un refus | `CatalogueIT` | 2 échecs sur 33 |
| Section du lien repliée après un refus | `CatalogueIT` | 1 échec sur 33 |
| Brouillon accepté comme son propre prérequis | `CatalogueIT` | 1 échec sur 33 |
| Page d’erreur : cas 5xx retiré | `SecuriteIT` | 1 échec sur 13 |
| Démonstration : fin de plage après minuit | `DonneesIT` | 1 échec sur 6 |
| Page d’erreur : cas 403 retiré | `SecuriteIT` | 1 échec sur 13 |
| Démonstration : lendemain dès 20 h 30 | `DonneesIT` | 2 échecs sur 6 |
| Chiffrement exigé en démonstration | `EnvoyeurEmailTest` | 1 échec sur 2 |
| Long nom de PDF non coupé | `CompteIT` | 1 échec sur 39 |
| Coût augmenté non signalé (A-21) | `ReservationIT` | 1 échec sur 23 |
| Plage passée acceptée (A-22) | `ReservationIT` | 1 échec sur 23 |
| Clé ssh-keygen refusée (A-14) | `VideoTest` | 1 échec sur 4 |
| Demande visible avant confirmation (A-17) | `CompteIT` | 2 échecs sur 39 |
| Email d’oubli envoyé pendant la page (A-28) | `CompteIT` | 1 échec sur 39 |
| Mot de passe d’un seul caractère (A-24) | `CompteIT` | 1 échec sur 39 |

### Décisions prises

- Ruling: RG-42 ne vise que les cours publiés - un brouillon n'est vu que par son auteur - deux brouillons peuvent porter le même titre, le refus arrive à la publication.
- Ruling: V5 renomme les doublons déjà publiés, « titre (numéro) » - sans cela l'application ne démarrerait plus - un cours peut changer de nom sans que son auteur l'ait demandé.
- Ruling: « Mot de passe oublié » avant la confirmation supprime la demande d'enseignant - elle a pu être déposée par une autre personne - les diplômes sont à envoyer de nouveau.
- Ruling: un créneau ponctuel est limité à un an, comme les plages répétées - l'enseignant ne voyait pas les suivants - aucune séance au-delà d'un an.
- Ruling: STARTTLS est exigé dès qu'un serveur d'emails est configuré - le guide l'affirmait - un serveur sans STARTTLS ne convient pas.
- Ruling: jusqu'à 100 Mo, un envoi trop lourd est lu pour afficher un message - au-delà, la connexion peut être coupée - un très gros envoi peut encore finir sans message.

### À valider par écrit par le groupe

- **RG-40, RG-41 et RG-42** ne sont pas dans le cahier. La façon de retirer chacune est dans `developpeur.md`.
- **La confirmation demande le mot de passe.** Le cahier dit « confirme son compte par un lien » (EF-01) : c'est un écart de forme.

### Limite de l'option 1

Le lien seul n'active plus rien. En revanche, tant qu'un enseignant n'a pas confirmé son email, un inconnu qui s'inscrit avec la même adresse remplace encore sa demande et ses diplômes. C'est impossible une fois l'email confirmé. Suite proposée, non faite : garder chaque inscription à part jusqu'à sa confirmation.

### Autres limites

- Deux publications du même titre au même instant : une seule réussit, l'autre personne voit une page d'erreur générale et perd sa saisie.
- Les fichiers de diplômes devenus inutiles avant cette correction ne sont pas effacés.
- La charge, la mémoire et l'arrêt brutal n'ont pas été mesurés de nouveau.

### Relecture des corrections

Niveau « low », deux passes par l'auteur des corrections : le code, puis les règles du projet et les documents. Corrigé pendant cette relecture : titre saisi perdu après un refus, CBO de `ConfirmationService` et de `RedactionCours` au-dessus de 5, test d'effacement impossible trop faible (mutation survivante). Aucun constat rejeté.
