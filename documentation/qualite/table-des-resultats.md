# Table des résultats

Générée par `node outils/resultats.mjs`, version 1.0.0. 266 essais automatisés lancés, 0 en échec. Navigateurs : chrome, firefox.

## Bilan par priorité

| Priorité | Cas | Réussi | Échoué | Bloqué | Non exécuté |
|---|---|---|---|---|---|
| 1 | 48 | 46 | 0 | 0 | 2 |
| 2 | 37 | 37 | 0 | 0 | 0 |
| 3 | 4 | 4 | 0 | 0 | 0 |
| **Total** | **89** | **87** | **0** | **0** | **2** |

## Exigences couvertes (EQ-01)

62 exigences EF et RG sur 62 ont au moins un test réussi.

Ce total ne contient pas les règles ajoutées RG-40, RG-41, RG-42, à valider par le groupe. 3 sur 3 ont au moins un test réussi.

## Les 89 cas

| Cas | P. | Exigence | Niv. | Date | Résultat obtenu | Verdict | Preuve |
|---|---|---|---|---|---|---|---|
| CT-01 | 1 | EF-01 | B | 31/12/2026 | le lien reçu active le compte, ouvre la session et ne sert qu’une fois ; une inscription confirmée par email mène à l’accueil | Réussi | CompteIT, comptes.spec.js (chrome), comptes.spec.js (firefox) |
| CT-02 | 1 | EF-01 | I | 31/12/2026 | sans email confirmé, la connexion est refusée avec la marche à suivre | Réussi | CompteIT |
| CT-03 | 2 | EF-01 | I | 31/12/2026 | un email déjà utilisé, même en majuscules, ne crée pas de second compte ; s’inscrire de nouveau avant d’avoir confirmé corrige aussi le prénom et le nom | Réussi | CompteIT |
| CT-04 | 1 | ENF-01 | I | 31/12/2026 | le mot de passe est haché avec BCrypt | Réussi | CompteIT |
| CT-05 | 1 | EF-02, RG-01 | I | 31/12/2026 | Clarisse, en attente, ne crée ni cours ni plage par une requête directe | Réussi | CompteIT |
| CT-06 | 1 | EF-03 | B | 31/12/2026 | acceptée, Clarisse reçoit un email et publie un cours ; acceptée, une enseignante reçoit l’email de validation et publie un cours | Réussi | CompteIT, comptes.spec.js (chrome), comptes.spec.js (firefox) |
| CT-07 | 2 | RG-02 | I | 31/12/2026 | un refus sans motif n’est pas enregistré | Réussi | CompteIT |
| CT-08 | 2 | RG-02 | B | 31/12/2026 | l’email de refus contient le motif, et la nouvelle demande laisse l’ancienne en base ; le motif du refus arrive par email, et une nouvelle demande est possible | Réussi | CompteIT, comptes.spec.js (chrome), comptes.spec.js (firefox) |
| CT-09 | 1 | EF-23, RG-35 | B | 31/12/2026 | le nouveau mot de passe remplace l’ancien, et le lien ne sert qu’une fois ; le mot de passe oublié se change par email, l’ancien ne marche plus | Réussi | CompteIT, comptes.spec.js (chrome), comptes.spec.js (firefox) |
| CT-10 | 1 | RG-35 | I | 31/12/2026 | le nouveau mot de passe remplace l’ancien, et le lien ne sert qu’une fois | Réussi | CompteIT |
| CT-11 | 2 | RG-35 | U | 31/12/2026 | un lien de 30 minutes marche à 29 min 59 s, plus à 30 min 01 s | Réussi | JetonsTest |
| CT-12 | 2 | RG-35 | I | 31/12/2026 | l’email du mot de passe oublié part en arrière-plan, pour que la durée ne trahisse pas un compte ; même message pour un email inconnu, et aucun email ne part | Réussi | CompteIT |
| CT-13 | 1 | EF-05, RG-04 | B | 31/12/2026 | un brouillon est invisible, puis le cours publié apparaît tout de suite au catalogue ; un cours publié garde toujours une description ; un cours publié est visible tout de suite par un visiteur | Réussi | CatalogueIT, parcours.spec.js (chrome), parcours.spec.js (firefox) |
| CT-14 | 2 | RG-05 | I | 31/12/2026 | un lien s’ouvre à l’adresse exacte qui a été collée, et une adresse impossible à ouvrir est refusée ; un PDF et un lien https sont acceptés, un .exe renommé en .pdf est refusé | Réussi | CatalogueIT |
| CT-15 | 3 | RG-06 | I | 31/12/2026 | un prérequis de la plateforme est un lien, un autre est un simple titre | Réussi | CatalogueIT |
| CT-16 | 2 | EF-04, EF-06, RG-03 | I | 31/12/2026 | un même cours rangé dans deux cursus garde un seul enseignant | Réussi | CatalogueIT |
| CT-17 | 3 | EF-06 | I | 31/12/2026 | le cours 2 descendu d’une place donne l’ordre 1, 3, 2 sans position en double | Réussi | CatalogueIT |
| CT-18 | 2 | EF-07, RG-29 | B | 31/12/2026 | un visiteur lit le catalogue, puis « Réserver » l’envoie à la connexion | Réussi | parcours.spec.js (chrome), parcours.spec.js (firefox) |
| CT-19 | 2 | RG-39 | I | 31/12/2026 | un cours pas encore rangé est sous « Autres cours », puis il n’y est plus | Réussi | CatalogueIT |
| CT-20 | 1 | RG-30 | I | 31/12/2026 | non inscrite, Mariam n’ouvre pas une ressource et lit comment s’inscrire | Réussi | CatalogueIT |
| CT-21 | 1 | EF-08, RG-07 | B | 31/12/2026 | commencer un cursus inscrit à tous ses cours et ouvre leurs ressources ; commencer un cursus de 5 cours ouvre leurs ressources | Réussi | CatalogueIT, parcours.spec.js (chrome), parcours.spec.js (firefox) |
| CT-22 | 2 | EF-09, RG-08 | I | 31/12/2026 | un prérequis manquant est nommé, et l’ajout reste possible | Réussi | CatalogueIT |
| CT-23 | 2 | RG-09, RG-10 | I | 31/12/2026 | Python réussi fait avancer les deux cursus qui le contiennent | Réussi | CatalogueIT |
| CT-24 | 1 | EF-10, RG-11 | U | 31/12/2026 | 4 cours validés sur 5, puis cursus terminé | Réussi | ProgressionTest |
| CT-25 | 3 | RG-31 | I | 31/12/2026 | un cours ajouté deux fois ne figure qu’une fois | Réussi | CatalogueIT |
| CT-26 | 2 | RG-32 | I | 31/12/2026 | retirer puis remettre Python garde la note de 85 % | Réussi | CatalogueIT |
| CT-27 | 1 | RG-15 | U | 31/12/2026 | 49 % échoue, 50 % réussit "49" points sur "100" : réussi = "false", affiché "49" % ; 49 % échoue, 50 % réussit "50" points sur "100" : réussi = "true", affiché "50" % ; 49 % échoue, 50 % réussit "1" points sur "2" : réussi = "true", affiché "50" % ; 49 % échoue, 50 % réussit "5" points sur "11" : réussi = "false", affiché "45" % ; 49 % échoue, 50 % réussit "0" points sur "10" : réussi = "false", affiché "0" % ; 49 % échoue, 50 % réussit "999" points sur "2000" : réussi = "false", affiché "49" % | Réussi | ExamenTest |
| CT-28 | 1 | EF-14, EF-15 | B | 31/12/2026 | 8 points sur 10 donnent 80 % et valident le cours ; l’examen écrit par Koffi donne 80 % pour 8 points sur 10 | Réussi | EvaluationIT, parcours.spec.js (chrome), parcours.spec.js (firefox) |
| CT-29 | 2 | EF-14 | I | 31/12/2026 | une question sans bonne réponse, puis avec deux, est refusée | Réussi | EvaluationIT |
| CT-30 | 1 | EF-15 | I | 31/12/2026 | la page de l’examen ne contient pas les bonnes réponses | Réussi | EvaluationIT |
| CT-31 | 1 | RG-16 | U | 31/12/2026 | après trois échecs, l’examen est fermé à 47 h 59 et ouvert à 48 h ; après trois échecs, le refus donne la date de réouverture, puis l’examen rouvre | Réussi | ExamenTest, EvaluationIT |
| CT-32 | 1 | RG-17, RG-33 | U | 31/12/2026 | 40 %, 60 % puis 55 % gardent 60 %, et l’examen reste fermé après 48 heures ; cours validé et 3 tentatives utilisées : l’examen reste fermé après 48 heures | Réussi | ExamenTest, EvaluationIT |
| CT-33 | 1 | RG-33 | U | 31/12/2026 | après une réussite au premier essai, il reste 2 tentatives | Réussi | ExamenTest |
| CT-34 | 1 | RG-36 | I | 31/12/2026 | quitter puis recommencer : la première tentative vaut 0, et l’on est à la tentative 2 | Réussi | EvaluationIT |
| CT-35 | 1 | RG-36 | I | 31/12/2026 | recharger la page garde la tentative 1 | Réussi | EvaluationIT |
| CT-36 | 2 | RG-16, RG-36 | U | 31/12/2026 | une troisième tentative abandonnée rouvre l’examen 48 heures après son début | Réussi | ExamenTest |
| CT-37 | 1 | RG-36 | I | 31/12/2026 | une ancienne tentative ne peut plus être rendue, et sa note reste à 0 | Réussi | EvaluationIT |
| CT-38 | 2 | RG-17 | I | 31/12/2026 | retirer ou modifier une question après le passage ne change pas la note | Réussi | EvaluationIT |
| CT-39 | 1 | EF-13, RG-12 | U | 31/12/2026 | 2 bonnes réponses sur 3, le cours est acquis ; 1 sur 3, il est proposé | Réussi | ExamenTest |
| CT-40 | 2 | EF-11, EF-12, RG-13 | I | 31/12/2026 | le QCM pose 3 questions ; le cours sans question est proposé, le brouillon n’apparaît pas | Réussi | EvaluationIT |
| CT-41 | 2 | RG-14 | I | 31/12/2026 | un cours jugé acquis par le QCM n’est pas validé | Réussi | EvaluationIT |
| CT-42 | 1 | EF-16 | U | 31/12/2026 | de 8 h à 10 h, 4 créneaux de 30 minutes ou 2 d’une heure | Réussi | PlageTest |
| CT-43 | 2 | EF-16 | U | 31/12/2026 | de 8 h à 9 h 45, 3 créneaux de 30 minutes | Réussi | PlageTest |
| CT-44 | 2 | EF-16 | U | 31/12/2026 | du 13 au 27 janvier, 3 dates ; pour le seul 13 janvier, une date | Réussi | PlageTest |
| CT-45 | 1 | RG-28 | U | 31/12/2026 | 9 h à 11 h chevauche 8 h à 10 h, mais 10 h à 11 h est accepté ; la plage qui en chevauche une autre est refusée avec la raison | Réussi | PlageTest, ReservationIT |
| CT-46 | 2 | RG-28 | U | 31/12/2026 | une plage ponctuelle est refusée le mercredi et acceptée le jeudi ; la plage qui en chevauche une autre est refusée avec la raison | Réussi | PlageTest, ReservationIT |
| CT-47 | 1 | EF-17 | B | 31/12/2026 | la séance est confirmée, et chaque participant reçoit un email ; un créneau cliqué avant l’arrivée du script est quand même choisi ; réserver demande 4 clics au plus, et chacun reçoit un email | Réussi | ReservationIT, ecrans.spec.js (chrome), ecrans.spec.js (firefox), parcours.spec.js (chrome), parcours.spec.js (firefox) |
| CT-48 | 1 | EF-17 | I | 31/12/2026 | non inscrite, Mariam ne réserve pas par une requête directe | Réussi | ReservationIT |
| CT-49 | 1 | RG-18, ENF-05 | C | 31/12/2026 | 100 fois de suite, deux demandes du même créneau donnent une réservation et un refus clair | Réussi | ConcurrenceIT |
| CT-50 | 1 | RG-19 | C | 31/12/2026 | deux créneaux du même cours demandés ensemble par Awa : une seule réservation | Réussi | ConcurrenceIT |
| CT-51 | 2 | RG-19 | I | 31/12/2026 | une seconde séance du même cours est refusée avant la première, acceptée après | Réussi | ReservationIT |
| CT-52 | 1 | EF-18, RG-20 | I | 31/12/2026 | un créneau annulé par Awa est repris par Didier | Réussi | ReservationIT |
| CT-53 | 2 | EF-18 | I | 31/12/2026 | une séance commencée depuis une minute ne s’annule plus | Réussi | ReservationIT |
| CT-54 | 1 | EF-19, RG-21 | I | 31/12/2026 | Koffi annule 30 minutes avant : Awa est prévenue, sans perdre de point, et le créneau disparaît | Réussi | ReservationIT |
| CT-55 | 2 | EF-19 | C | 31/12/2026 | Koffi annule pendant qu’Awa réserve : refus, ou email d’annulation, jamais de séance fantôme | Réussi | ConcurrenceIT |
| CT-56 | 2 | RG-38 | I | 31/12/2026 | retirer le cours garde la séance, qu’Awa peut rejoindre ou annuler | Réussi | ReservationIT |
| CT-57 | 1 | RG-22 | U | 31/12/2026 | annuler 2 h avant ne coûte rien, 1 h 59 avant coûte 12 points ; la page d’annulation annonce le coût, et l’annulation tardive retire 12 points | Réussi | PlageTest, ReservationIT |
| CT-58 | 1 | EF-21, RG-23 | I | 31/12/2026 | une absence notée après la séance fait passer le score de 50 à 32 | Réussi | DisciplineIT |
| CT-59 | 2 | EF-21 | I | 31/12/2026 | une absence ne se note pas avant la fin de la séance | Réussi | DisciplineIT |
| CT-60 | 1 | RG-37 | I | 31/12/2026 | l’absence annulée rend les points, et le journal garde les deux actions | Réussi | DisciplineIT |
| CT-61 | 2 | RG-37 | U | 31/12/2026 | une absence annulée ne compte plus, et la période part de l’annulation tardive du 10 | Réussi | ScoreServiceTest |
| CT-62 | 1 | RG-24 | U | 31/12/2026 | à 12 points on réserve, à 11 points on ne réserve plus | Réussi | ScoreServiceTest |
| CT-63 | 1 | RG-24 | I | 31/12/2026 | après quatre annulations tardives, le refus donne le score et la date du retour à 50 | Réussi | DisciplineIT |
| CT-64 | 1 | RG-25 | U | 31/12/2026 | le score revient à 50 exactement 45 jours après la première pénalité | Réussi | ScoreServiceTest |
| CT-65 | 2 | RG-34 | U | 31/12/2026 | à 14 points, une absence donne 0 et jamais une valeur négative | Réussi | ScoreServiceTest |
| CT-66 | 2 | EF-20 | B | 31/12/2026 | la liste des séances de l’enseignant affiche le score de chaque étudiant ; la liste des séances de Koffi affiche le score des étudiants | Réussi | DisciplineIT, parcours.spec.js (chrome), parcours.spec.js (firefox) |
| CT-67 | 1 | RG-27 | U | 31/12/2026 | la salle ouvre 15 minutes avant et ferme 15 minutes après, bornes comprises ; la page de la salle suit les heures d’ouverture | Réussi | PlageTest, SalleEtRappelIT |
| CT-68 | 1 | RG-26 | I | 31/12/2026 | Didier n’entre pas dans la salle d’Awa | Réussi | SalleEtRappelIT |
| CT-69 | 1 | EF-22 | M |  | À faire avec un compte JaaS. La salle simulée passe les tests B (EF-22). | Non exécuté |  |
| CT-70 | 1 | EQ-06 | I | 31/12/2026 | visio en panne : le message s’affiche, la réservation reste, le reste fonctionne | Réussi | SalleEtRappelIT |
| CT-71 | 1 | Tableau 3.9 | I | 31/12/2026 | un rappel part à 60 puis à 30 minutes, à chacun, et une seule fois | Réussi | SalleEtRappelIT |
| CT-72 | 2 | Tableau 3.9 | I | 31/12/2026 | un rappel part à 60 puis à 30 minutes, à chacun, et une seule fois ; une adresse refusée ne fait pas répéter le rappel de l’autre participant | Réussi | SalleEtRappelIT |
| CT-73 | 2 | Tableau 3.9 | I | 31/12/2026 | une séance réservée 45 minutes avant ne reçoit que le rappel de 30 minutes | Réussi | SalleEtRappelIT |
| CT-74 | 2 | Tableau 3.9 | I | 31/12/2026 | une séance annulée ne reçoit aucun rappel | Réussi | SalleEtRappelIT |
| CT-75 | 3 | Tableau 3.9 | I | 31/12/2026 | un rappel manqué pendant une panne d’email repart ensuite | Réussi | SalleEtRappelIT |
| CT-76 | 2 | EQ-06 | I | 31/12/2026 | email en panne : la réservation est enregistrée et un avis le signale | Réussi | SalleEtRappelIT |
| CT-77 | 1 | ENF-02 | I | 31/12/2026 | toute route du code est dans la table des droits, et une adresse inconnue est refusée ; le catalogue ne propose le QCM d’orientation qu’aux visiteurs et aux étudiants ; les adresses d’un autre rôle répondent toutes par un refus, et un visiteur va à la connexion ; après la connexion, une page demandée avant ne s’ouvre que si le rôle y a droit | Réussi | SecuriteIT |
| CT-78 | 1 | ENF-02 | I | 31/12/2026 | Rachelle ne modifie ni le cours, ni les questions, ni les créneaux, ni les absences de Koffi | Réussi | SecuriteIT |
| CT-79 | 1 | ENF-02 | I | 31/12/2026 | Didier n’annule pas la séance d’Awa et n’ouvre pas sa tentative | Réussi | SecuriteIT |
| CT-80 | 1 | ENF-04 | I | 31/12/2026 | le diplôme de Koffi ne s’ouvre que pour Koffi et l’administrateur | Réussi | SecuriteIT |
| CT-81 | 1 | ENF-03 | I | 31/12/2026 | un formulaire sans jeton CSRF est refusé | Réussi | SecuriteIT |
| CT-82 | 1 | ENF-03 | B | 31/12/2026 | une balise script dans un titre s’affiche comme du texte, et la page interdit les scripts en ligne ; une balise script dans un titre s’affiche comme du texte | Réussi | SecuriteIT, parcours.spec.js (chrome), parcours.spec.js (firefox) |
| CT-83 | 1 | ENF-03 | I | 31/12/2026 | une tentative d’injection dans la recherche ne donne ni résultat ni erreur | Réussi | CatalogueIT |
| CT-84 | 2 | ENF-06 | I | 31/12/2026 | le journal donne chaque action avec son auteur et sa date | Réussi | DisciplineIT |
| CT-85 | 2 | ENF-07 | B | 31/12/2026 | écrans de visiteur sans défilement horizontal, en français, sans erreur axe ; écrans de awa sans défilement horizontal, en français, sans erreur axe ; écrans de koffi sans défilement horizontal, en français, sans erreur axe ; écrans de boniface sans défilement horizontal, en français, sans erreur axe ; écrans de admin sans défilement horizontal, en français, sans erreur axe | Réussi | ecrans.spec.js (chrome), ecrans.spec.js (firefox) |
| CT-86 | 2 | ENF-07 | B | 31/12/2026 | le nom d’un créneau pris contient le texte affiché, et la semaine va jusqu’au dernier jour montré ; écrans de visiteur sans défilement horizontal, en français, sans erreur axe ; écrans de awa sans défilement horizontal, en français, sans erreur axe ; écrans de koffi sans défilement horizontal, en français, sans erreur axe ; écrans de boniface sans défilement horizontal, en français, sans erreur axe ; écrans de admin sans défilement horizontal, en français, sans erreur axe ; une semaine avec un créneau pris est sans erreur axe ; revenir à une question déjà répondue place le focus sur la réponse cochée ; la réservation aboutit au clavier seul | Réussi | ReservationIT, ecrans.spec.js (chrome), ecrans.spec.js (firefox), parcours.spec.js (chrome), parcours.spec.js (firefox) |
| CT-87 | 2 | ENF-08 | B | 31/12/2026 | chaque refus d’accès donne sa cause et l’action possible ; une plage qui en chevauche une autre est refusée, et la saisie reste ; un score trop bas bloque la réservation avec la date du retour à 50 ; créneau déjà pris, seconde séance, salle fermée et cours retiré ; la visio qui ne répond pas laisse la réservation intacte ; un PDF de plus de 10 Mo est refusé avant l’envoi, et la saisie reste ; sans JavaScript, le serveur dit aussi que le fichier est trop lourd ; un PDF trop lourd ne bloque plus l’inscription après un retour à « Étudiant » ; un PDF trop lourd dans une section repliée la rouvre pour montrer le message ; plus de 40 Mo ensemble est refusé avant l’envoi ; sans JavaScript, un envoi de 45 Mo reçoit une page claire et pas une coupure | Réussi | ecrans.spec.js (chrome), ecrans.spec.js (firefox) |
| CT-88 | 2 | ENF-09 | I | 31/12/2026 | l’heure affichée reste celle du Bénin, quel que soit le fuseau du poste | Réussi | SalleEtRappelIT |
| CT-89 | 1 | ENF-10 | M |  | À faire par une personne qui n’a pas écrit la documentation, sur un poste neuf. | Non exécuté |  |
