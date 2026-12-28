# Fiches d’anomalies

Anomalies trouvées pendant le développement et les essais du groupe, au format du plan qualité (6.3). Aucune n’est ouverte. Chacune est couverte par un test relancé à chaque campagne (EQ-15). Pour A-08 et A-09, ce test a d’abord été lancé sans la correction, et il a échoué.

Le responsable est à compléter par le groupe : les corrections ont été écrites avec Claude Code, et personne du groupe ne les a encore relues. L’état « vérifiée » veut dire que le test passe.

| N° | Titre | Cas | Gravité | État |
|---|---|---|---|---|
| A-01 | Les créneaux sont enregistrés avec une heure de décalage | CT-88 | Majeure | Vérifiée |
| A-02 | Un refus s’affiche sans sa raison | CT-87 | Majeure | Vérifiée |
| A-03 | Un nom déjà pris dans le catalogue donne une erreur 500 | EF-04 | Majeure | Vérifiée |
| A-04 | La page tombe après une décision ou une annulation | CT-06, CT-76 | Bloquante | Vérifiée |
| A-05 | Un enseignant non accepté voit le formulaire de cours | RG-01 | Mineure | Vérifiée |
| A-06 | La page de la salle annonce deux fois la même alerte | CT-70, CT-87 | Mineure | Vérifiée |
| A-07 | Se réinscrire sur un email non confirmé garde l’ancien mot de passe | CT-03 | Majeure | Vérifiée |
| A-08 | Un rappel se répète chaque minute si une seule adresse est refusée | CT-72 | Majeure | Vérifiée |
| A-09 | L’administrateur arrive sur « Accès refusé » après sa connexion | CT-77 | Majeure | Vérifiée |

## A-01 — Les créneaux sont enregistrés avec une heure de décalage

- **Étapes :** publier une plage de 8 h à 10 h, puis lire ses créneaux.
- **Attendu :** premier créneau à 8 h. **Obtenu :** un créneau décalé d’une heure.
- **Cause :** Hibernate convertissait les heures selon le fuseau du serveur.
- **Correction :** les dates passent telles quelles au pilote PostgreSQL (`application.properties`).

## A-02 — Un refus s’affiche sans sa raison

- **Étapes :** faire une action refusée par une règle.
- **Attendu :** la cause et l’action possible. **Obtenu :** un encadré vide.
- **Correction :** le modèle `refus.html` lit la cause du refus.

## A-03 — Un nom déjà pris dans le catalogue donne une erreur 500

- **Étapes :** en administrateur, créer un domaine avec un nom qui existe.
- **Attendu :** un message qui explique le refus. **Obtenu :** la page d’erreur du serveur.
- **Correction :** le nom est vérifié avant l’enregistrement.

## A-04 — La page tombe après une décision ou une annulation

- **Étapes :** accepter une demande d’enseignant, ou annuler une séance.
- **Attendu :** la page de confirmation. **Obtenu :** une erreur, alors que l’action est enregistrée.
- **Cause :** le modèle testait une valeur absente (`emailNonParti`).
- **Correction :** la condition accepte l’absence de valeur.

## A-05 — Un enseignant non accepté voit le formulaire de cours

- **Étapes :** se connecter avec `clarisse@exemple.bj` et ouvrir « Mes cours ».
- **Attendu :** l’état de la demande. **Obtenu :** un formulaire que le serveur refuse ensuite.
- **Correction :** le formulaire n’apparaît qu’aux enseignants acceptés. Le serveur refusait déjà la publication.

## A-06 — La page de la salle annonce deux fois la même alerte

- **Étapes :** ouvrir la salle avec un lecteur d’écran quand la vidéo est en panne.
- **Attendu :** une alerte. **Obtenu :** deux éléments avec `role="alert"`.
- **Correction :** un seul élément porte ce rôle.

## A-07 — Se réinscrire sur un email non confirmé garde l’ancien mot de passe

- **Étapes :** une personne s’inscrit avec l’email d’une autre sans le confirmer ; le vrai propriétaire s’inscrit à son tour et confirme.
- **Attendu :** seul le mot de passe du propriétaire marche. **Obtenu :** celui de la première personne restait valable, qui pouvait donc entrer dans le compte.
- **Correction :** la nouvelle inscription remplace le mot de passe et annule les liens déjà envoyés.

## A-08 — Un rappel se répète chaque minute si une seule adresse est refusée

- **Étapes :** réserver une séance, faire refuser l’adresse de l’étudiant par le serveur d’email, attendre l’heure du rappel.
- **Attendu :** l’enseignant reçoit un seul rappel. **Obtenu :** le même rappel à chaque minute.
- **Cause :** l’échec du premier email annulait la trace d’envoi des deux.
- **Correction :** la trace n’est annulée que si aucun des deux emails n’est parti.
- **Reste :** la personne dont l’adresse est refusée ne reçoit pas ce rappel. Le journal du serveur le signale.

## A-09 — L’administrateur arrive sur « Accès refusé » après sa connexion

- **Étapes :** sans être connecté, ouvrir une page réservée aux étudiants, comme `/accueil`, puis se connecter avec `admin@exemple.bj`. Ou bien, déjà connecté, cliquer sur « Passer le QCM d’orientation » dans le catalogue public.
- **Attendu :** la première page du rôle, et aucun lien vers une page interdite. **Obtenu :** la page « Accès refusé ». Les enseignants étaient touchés aussi.
- **Cause :** la connexion ramenait à la page demandée avant, sans regarder le rôle. Le catalogue montrait le QCM à tout le monde.
- **Correction :** la page demandée ne s’ouvre que si le rôle y a droit (`AccueilSelonRole`). Le QCM n’est proposé qu’aux visiteurs et aux étudiants (`catalogue.html`).
