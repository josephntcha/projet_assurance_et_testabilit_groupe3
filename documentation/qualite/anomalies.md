# Fiches d’anomalies

Anomalies trouvées pendant le développement et les essais du groupe, au format du plan qualité (6.3). Les 50 sont corrigées, aucune n’est ouverte. Chacune est couverte par un test relancé à chaque campagne (EQ-15), sauf les points signalés dans les fiches A-26, A-29, A-41 et A-47, vérifiés à la main.

Les tests ont été lancés sans la correction, et ils ont échoué, comme il se doit. Pour A-01, l’heure décalée a été provoquée avec le réglage `hibernate.jdbc.time_zone=UTC` ; retirer seulement la ligne ajoutée par la correction ne décale rien aujourd’hui. A-13 à A-47 viennent de deux analyses du projet faites avant l’évaluation, et A-48 à A-50 des derniers contrôles. Pour A-31 à A-50, chaque test a été écrit avant la correction et a échoué.

Le responsable est à compléter par le groupe : les corrections ont été écrites avec Claude Code, et personne du groupe ne les a encore relues. L’état « vérifiée » veut dire que le test passe, ou que la vérification à la main décrite dans la fiche a réussi.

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
| A-10 | Un lien externe déjà encodé s’ouvre à une mauvaise adresse | CT-14 | Majeure | Vérifiée |
| A-11 | Se réinscrire avant d’avoir confirmé garde l’ancien nom | CT-03 | Mineure | Vérifiée |
| A-12 | Un cours publié peut perdre sa description | CT-13 | Majeure | Vérifiée |
| A-13 | Une séance réservée dans plus de deux semaines est invisible pour l’enseignant | EF-20 | Majeure | Vérifiée |
| A-14 | La clé JaaS créée avec ssh-keygen est refusée | EF-22, CT-69 | Bloquante | Vérifiée |
| A-15 | Un étudiant peut réserver deux séances à la même heure | RG-40 | Majeure | Vérifiée |
| A-16 | Un PDF trop lourd est refusé sans la raison | CT-87 | Mineure | Vérifiée |
| A-17 | Un compte enseignant peut s’ouvrir avec l’email d’une autre personne | RG-41 | Majeure | Vérifiée |
| A-18 | Le nom lu d’un créneau pris n’est pas celui qui est affiché | CT-86 | Mineure | Vérifiée |
| A-19 | « Enregistrer » perd un lien, un prérequis ou un PDF déjà rempli | EF-05, CT-87 | Majeure | Vérifiée |
| A-20 | Changer son mot de passe avant de confirmer son email bloque le compte | RG-35 | Majeure | Vérifiée |
| A-21 | Une annulation peut devenir payante sans prévenir | EF-18, RG-22 | Majeure | Vérifiée |
| A-22 | Une plage déjà passée peut être publiée | EF-16 | Majeure | Vérifiée |
| A-23 | Des cours peuvent se demander l’un l’autre | RG-06 | Majeure | Vérifiée |
| A-24 | Douze espaces sont acceptés comme mot de passe | ENF-01 | Majeure | Vérifiée |
| A-25 | Le QCM et l’agenda perdent un choix fait au clavier ou trop vite | CT-86, CT-47 | Mineure | Vérifiée |
| A-26 | Des messages ne disent pas ce qui se passe | CT-87, EQ-06 | Mineure | Vérifiée |
| A-27 | Des requêtes fabriquées donnent une erreur 500 | ENF-08 | Mineure | Vérifiée |
| A-28 | La durée de « Mot de passe oublié » révèle si un compte existe | CT-12 | Mineure | Vérifiée |
| A-29 | L’installation ouvre des ports au réseau et échoue sur un poste lent | EQ-17 | Majeure | Vérifiée |
| A-30 | La démonstration chargée le soir n’a pas de salle ouverte | CT-67 | Mineure | Vérifiée |
| A-31 | Un cours est publié, ou un prérequis retiré, alors que la page affiche un refus | EF-05 | Majeure | Vérifiée |
| A-32 | Ouvrir le lien de confirmation active le compte ouvert par une autre personne | EF-01, RG-41 | Majeure | Vérifiée |
| A-33 | Deux actions au même instant sur un compte se contredisent | RG-35, RG-41 | Majeure | Vérifiée |
| A-34 | Une inscription retire son rôle à un administrateur | ENF-02 | Majeure | Vérifiée |
| A-35 | « Retirer » un prérequis le remet aussitôt | EF-05 | Majeure | Vérifiée |
| A-36 | Un PDF trop lourd bloque le formulaire sans message | CT-87 | Mineure | Vérifiée |
| A-37 | Un envoi de plus de 40 Mo affiche une coupure de connexion | CT-87 | Mineure | Vérifiée |
| A-38 | Un créneau à plus d’un an est réservable, mais invisible pour l’enseignant | EF-16, EF-19 | Majeure | Vérifiée |
| A-39 | Une demande d’enseignant est traitée sans email confirmé | RG-41 | Majeure | Vérifiée |
| A-40 | Base arrêtée, la connexion annonce un mauvais mot de passe | ENF-08 | Mineure | Vérifiée |
| A-41 | Un vrai serveur d’emails peut recevoir les messages sans chiffrement | ENF-03 | Majeure | Vérifiée |
| A-42 | Des textes sans limite, et un titre vide accepté | ENF-08, EF-05 | Majeure | Vérifiée |
| A-43 | Le refus d’un prérequis en rond accuse le mauvais cours | RG-06 | Mineure | Vérifiée |
| A-44 | Les diplômes d’une demande remplacée restent sur le disque | ENF-04 | Majeure | Vérifiée |
| A-45 | Deux cours publiés peuvent porter le même titre | RG-42 | Majeure | Vérifiée |
| A-46 | Des pages perdent une saisie ou la place de la personne | EF-05, EF-19, CT-87 | Mineure | Vérifiée |
| A-47 | Une sauvegarde peut entrer dans le dépôt | EQ-17 | Mineure | Vérifiée |
| A-48 | Le catalogue décrit mal l’ouverture d’un compte enseignant | EF-02 | Mineure | Vérifiée |
| A-49 | Un titre pris au même instant fait perdre la saisie | RG-42 | Mineure | Vérifiée |
| A-50 | Deux enseignants peuvent créer un rond de prérequis au même instant | RG-06 | Mineure | Vérifiée |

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
- **Correction :** la contrainte d’unicité de la base refuse le doublon, et l’application transforme ce refus en message (`Erreurs`).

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

## A-10 : Un lien externe déjà encodé s’ouvre à une mauvaise adresse

- **Étapes :** ajouter à un cours le lien `https://fr.wikipedia.org/wiki/M%C3%A9diane_(statistiques)`, puis l’ouvrir.
- **Attendu :** la page de Wikipédia. **Obtenu :** l’adresse `M%25C3%25A9diane_(statistiques)`, qui n’existe pas.
- **Cause :** l’adresse, déjà encodée par le navigateur, était encodée une seconde fois.
- **Correction :** seuls les caractères interdits sont encodés, et ce qui l’est déjà reste tel quel. Une adresse impossible à ouvrir est refusée dès l’ajout, au lieu de donner une erreur 500 à l’ouverture.

## A-11 : Se réinscrire avant d’avoir confirmé garde l’ancien nom

- **Étapes :** s’inscrire avec une faute dans son nom, puis s’inscrire de nouveau avec le bon nom, avant d’ouvrir le lien reçu.
- **Attendu :** le bon nom. **Obtenu :** la faute, sans moyen de la corriger, car aucune page ne modifie le nom.
- **Correction :** la dernière inscription remplace aussi le prénom et le nom.

## A-12 : Un cours publié peut perdre sa description

- **Étapes :** publier un cours, vider sa description, puis enregistrer.
- **Attendu :** le même refus qu’à la publication. **Obtenu :** un cours visible au catalogue sans description.
- **Correction :** un cours publié demande une description à chaque enregistrement.

## A-13 : Une séance réservée dans plus de deux semaines est invisible pour l’enseignant

- **Étapes :** réserver une séance de Koffi un mois à l’avance, puis ouvrir « Séances » avec `koffi@exemple.bj`.
- **Attendu :** la séance, avec le score et le bouton d’annulation. **Obtenu :** rien. L’enseignant ne pouvait pas l’annuler.
- **Cause :** la page s’arrêtait à 14 jours, alors que l’étudiant réserve jusqu’à la fin de la plage.
- **Correction :** toutes les séances réservées s’affichent. « Créneaux suivants » mène aux créneaux libres des deux semaines d’après.

## A-14 : La clé JaaS créée avec ssh-keygen est refusée

- **Étapes :** créer la clé avec `ssh-keygen`, comme dans l’aide de JaaS, puis ouvrir une salle.
- **Attendu :** la salle. **Obtenu :** « La visio ne répond pas. »
- **Cause :** seul le format « PRIVATE KEY » était lu, pas « RSA PRIVATE KEY ».
- **Correction :** les deux formats sont acceptés (`VideoJaas`). L’essai avec un vrai compte JaaS reste à faire (CT-69).

## A-15 : Un étudiant peut réserver deux séances à la même heure

- **Étapes :** suivre deux cours, puis réserver le même jour à 8 h avec deux enseignants.
- **Attendu :** un refus. **Obtenu :** deux séances confirmées, et une absence presque certaine.
- **Cause :** le cahier limite les séances par cours (RG-19), et ne dit rien de l’heure.
- **Correction :** nouvelle règle RG-40, **à valider par écrit par le groupe** (chapitre 11 du cahier). Pour la retirer : [guide du développeur](../developpeur.md).

## A-16 : Un PDF trop lourd est refusé sans la raison

- **Étapes :** s’inscrire comme enseignant avec un diplôme de 11 Mo.
- **Attendu :** « 10 Mo au maximum », et le formulaire encore rempli. **Obtenu :** « Vérifiez les champs du formulaire », et tout à ressaisir.
- **Correction :** le navigateur mesure le fichier dès qu’il est choisi. Sans JavaScript, la page d’erreur donne la raison.

## A-17 : Un compte enseignant peut s’ouvrir avec l’email d’une autre personne

- **Étapes :** s’inscrire comme enseignant avec l’email de quelqu’un d’autre, puis se connecter.
- **Attendu :** un accès après confirmation de l’email. **Obtenu :** une connexion immédiate, et la vraie personne ne pouvait plus s’inscrire.
- **Cause :** EF-01 demande la confirmation à l’étudiant seulement.
- **Correction :** nouvelle règle RG-41, **à valider par écrit par le groupe** : l’enseignant confirme aussi son email, et l’administrateur ne voit la demande qu’ensuite. Les enseignants déjà inscrits gardent leur accès (`V4__email_enseignant.sql`).

## A-18 : Le nom lu d’un créneau pris n’est pas celui qui est affiché

- **Étapes :** lancer axe sur une semaine qui contient un créneau pris.
- **Attendu :** aucune erreur. **Obtenu :** `label-content-name-mismatch` : l’écran montre « 8 h 00 pris », le lecteur d’écran dit « déjà réservé ».
- **Correction :** le nom contient maintenant le texte affiché. L’essai axe ouvre une semaine qui a toujours un créneau pris.

## A-19 : « Enregistrer » perd un lien, un prérequis ou un PDF déjà rempli

- **Étapes :** modifier un cours, remplir l’adresse d’un lien, puis cliquer sur « Enregistrer » au lieu de « Ajouter ce lien ».
- **Attendu :** le lien ajouté. **Obtenu :** « Modifications enregistrées », et le lien perdu. Un lien refusé était effacé aussi.
- **Correction :** tous les boutons du formulaire gardent ce qui est rempli, et un refus laisse la saisie en place. Un navigateur ne permet pas de remettre le fichier : il faut le choisir de nouveau.

## A-20 : Changer son mot de passe avant de confirmer son email bloque le compte

- **Étapes :** s’inscrire, ne pas ouvrir le lien, demander « Mot de passe oublié » et choisir un nouveau mot de passe.
- **Attendu :** une connexion. **Obtenu :** « Email non confirmé », et le lien de l’inscription ne marchait plus.
- **Correction :** le lien du mot de passe est reçu par email : l’utiliser confirme aussi l’adresse.

## A-21 : Une annulation peut devenir payante sans prévenir

- **Étapes :** ouvrir l’annulation 2 h 01 avant la séance, puis confirmer deux minutes plus tard.
- **Attendu :** le nouveau coût, avant de confirmer. **Obtenu :** 12 points perdus, alors que la page disait « gratuite ».
- **Correction :** la page dit jusqu’à quelle heure c’est gratuit. Si le coût a augmenté, il est montré, et l’étudiant confirme de nouveau.

## A-22 : Une plage déjà passée peut être publiée

- **Étapes :** à 10 h, publier une plage pour aujourd’hui de 7 h à 9 h.
- **Attendu :** un refus. **Obtenu :** « Plage publiée », sans aucun créneau.
- **Correction :** une plage sans créneau à venir est refusée.

## A-23 : Des cours peuvent se demander l’un l’autre

- **Étapes :** ajouter à un cours son propre titre, puis faire de deux cours le prérequis l’un de l’autre.
- **Attendu :** un refus. **Obtenu :** le premier cas était ignoré avec « Modifications enregistrées », le second accepté.
- **Correction :** les deux sont refusés, même avec un cours entre les deux.

## A-24 : Douze espaces sont acceptés comme mot de passe

- **Étapes :** s’inscrire avec douze espaces, ou douze fois la même lettre.
- **Attendu :** un refus. **Obtenu :** un compte ouvert.
- **Correction :** un mot de passe fait d’un seul caractère répété est refusé.

## A-25 : Le QCM et l’agenda perdent un choix fait au clavier ou trop vite

- **Étapes :** revenir à une question déjà répondue ; ou, sur un réseau lent, choisir un créneau avant la fin du chargement.
- **Attendu :** le focus sur la réponse cochée ; le créneau choisi. **Obtenu :** le focus sur la première réponse ; aucun créneau choisi.
- **Correction :** le focus va à la réponse cochée. Un créneau cliqué avant l’arrivée du script est repris.

## A-26 : Des messages ne disent pas ce qui se passe

- **Étapes :** s’inscrire pendant une panne d’email ; ouvrir une adresse inconnue ; ouvrir une semaine ; arrêter la base.
- **Attendu :** un message juste. **Obtenu :** « Cliquez sur le lien envoyé », alors que rien n’est parti ; « pas accessible avec votre compte » pour une page qui n’existe pas ; une semaine sans année, qui s’arrête au vendredi même avec un samedi ; 30 secondes d’attente, puis « Vérifiez les champs ».
- **Correction :** chaque texte dit la vraie raison. Base arrêtée, la page répond en 5 secondes.
- **Vérification :** le texte des adresses inconnues et la base arrêtée ont été vérifiés à la main.

## A-27 : Des requêtes fabriquées donnent une erreur 500

- **Étapes :** envoyer sans passer par les pages une action inconnue, un texte de 6 000 lettres, un caractère nul ou une date hors du calendrier.
- **Attendu :** un refus clair. **Obtenu :** une erreur 500 dans neuf cas.
- **Correction :** ces requêtes reçoivent un refus. Une question a dix réponses au maximum. Des textes sans limite restaient oubliés : voir A-42.

## A-28 : La durée de « Mot de passe oublié » révèle si un compte existe

- **Étapes :** arrêter la messagerie, puis demander un lien pour un email connu et pour un inconnu.
- **Attendu :** la même réponse, dans le même temps. **Obtenu :** 3 secondes pour l’email connu, 10 ms pour l’autre. Les textes étaient déjà identiques.
- **Correction :** cet email part en arrière-plan.

## A-29 : L’installation ouvre des ports au réseau et échoue sur un poste lent

- **Étapes :** démarrer avec Docker, puis ouvrir la boîte des emails depuis un autre appareil du réseau ; ou démarrer sur un poste où l’application met trois minutes.
- **Attendu :** une démonstration visible sur ce poste seulement, et un démarrage réussi. **Obtenu :** des emails lisibles par tout le réseau, liens de mot de passe compris ; et « is unhealthy » pour une application qui démarre bien.
- **Correction :** les ports n’écoutent que `127.0.0.1`, et le délai de démarrage passe à trois minutes (`compose.yaml`).
- **Vérification :** vérifié à la main avec Docker.

## A-30 : La démonstration chargée le soir n’a pas de salle ouverte

- **Étapes :** charger la démonstration entre 20 h 30 et 23 h.
- **Attendu :** une salle ouverte tout de suite. **Obtenu :** une séance le lendemain à 9 h.
- **Correction :** la séance commence le jour même jusqu’à 23 h.
- **Vérification :** un test charge la démonstration à quatre heures différentes.

## A-31 : Un cours est publié, ou un prérequis retiré, alors que la page affiche un refus

- **Étapes :** remplir l’adresse d’un lien avec `http://`, puis cliquer sur « Publier le cours » ou sur « Retirer ».
- **Attendu :** le refus, et rien d’enregistré. **Obtenu :** le refus du lien, mais le cours publié ou le prérequis retiré.
- **Cause :** chaque partie du formulaire avait sa propre transaction.
- **Correction :** tout le formulaire s’enregistre en une fois, ou pas du tout (`RedactionCours`). La saisie reste dans la page, titre compris : le gabarit remplaçait un titre refusé par l’ancien.

## A-32 : Ouvrir le lien de confirmation active le compte ouvert par une autre personne

- **Étapes :** s’inscrire avec l’email de quelqu’un d’autre ; la vraie personne ouvre le lien qu’elle reçoit.
- **Attendu :** aucun accès pour l’inconnu. **Obtenu :** un compte confirmé, avec le mot de passe de l’inconnu.
- **Correction :** le lien ouvre une page qui demande le mot de passe choisi à l’inscription. Un mauvais mot de passe ne consomme pas le lien. L’email dit quoi faire si l’on n’a rien demandé.
- **Depuis :** l’enseignant dépose ses diplômes après la confirmation. Une personne qui se réinscrit avec son adresse ne peut donc plus remplacer sa demande.

## A-33 : Deux actions au même instant sur un compte se contredisent

- **Étapes :** pendant une nouvelle inscription, ouvrir l’ancien lien ; envoyer une inscription pendant une confirmation ; utiliser deux fois le même lien de mot de passe ; s’inscrire deux fois.
- **Attendu :** une action, puis l’autre. **Obtenu :** l’ancien mot de passe rétabli ; la confirmation effacée ; deux changements acceptés ; une erreur 500.
- **Correction :** le compte est verrouillé dans la base avant d’être lu, et le lien est contrôlé ensuite (`LiensCompte`, `UtilisateurRepository.inscrire`).

## A-34 : Une inscription retire son rôle à un administrateur

- **Étapes :** s’inscrire avec l’email d’un administrateur dont l’adresse n’est pas confirmée.
- **Attendu :** un refus. **Obtenu :** le compte devient celui d’un étudiant, avec un nouveau mot de passe.
- **Correction :** seule l’inscription d’un étudiant ou d’un enseignant peut être reprise.

## A-35 : « Retirer » un prérequis le remet aussitôt

- **Étapes :** laisser « Algèbre » dans le champ du prérequis, puis retirer « Algèbre » de la liste.
- **Attendu :** le prérequis retiré. **Obtenu :** « Modifications enregistrées », et le prérequis toujours là.
- **Correction :** le titre que l’on retire n’est plus ajouté par le même envoi. Un autre titre écrit dans le champ est gardé.

## A-36 : Un PDF trop lourd bloque le formulaire sans message

- **Étapes :** choisir un PDF de 11 Mo, puis revenir à « Étudiant » ; ou replier la section du PDF d’un cours, puis enregistrer.
- **Attendu :** l’inscription de l’étudiant ; le message sur le fichier. **Obtenu :** un bouton qui ne fait rien, sous Chrome et Firefox.
- **Correction :** une section repliée s’ouvre quand un de ses champs est refusé. Pour un étudiant, le champ des diplômes ne comptait plus ; depuis, il a quitté la page d’inscription.

## A-37 : Un envoi de plus de 40 Mo affiche une coupure de connexion

- **Étapes :** envoyer cinq diplômes de 9 Mo ; ou, sans JavaScript, un fichier de 30 Mo.
- **Attendu :** la limite dépassée. **Obtenu :** sous Firefox, une erreur de connexion ; sous Chrome, un message qui parlait d’un seul fichier.
- **Correction :** la page additionne les fichiers avant l’envoi. Sans JavaScript, le serveur lit un envoi refusé jusqu’à 100 Mo, puis donne les deux limites. Au-delà, la coupure reste possible.

## A-38 : Un créneau à plus d’un an est réservable, mais invisible pour l’enseignant

- **Étapes :** publier une plage ponctuelle dans deux ans, puis ouvrir « Séances » ; cliquer sur « Créneaux suivants » jusqu’au bout.
- **Attendu :** un refus ; un bouton qui disparaît à la dernière page. **Obtenu :** la plage acceptée et proposée aux étudiants ; un bouton qui ramène à la même page.
- **Correction :** une plage ponctuelle a lieu dans l’année. À la dernière page, « Créneaux suivants » disparaît.

## A-39 : Une demande d’enseignant est traitée sans email confirmé

- **Étapes :** accepter par une requête directe une demande que la page ne montre pas encore ; ou reprendre avec « Mot de passe oublié » un compte ouvert par quelqu’un d’autre.
- **Attendu :** un refus ; un compte sans la demande de l’inconnu. **Obtenu :** la demande acceptée ; un compte confirmé avec les diplômes de l’inconnu.
- **Correction :** la décision vérifie la confirmation (`DemandeEnseignant.decider`). « Mot de passe oublié » retire une demande déposée avant la confirmation : la personne en dépose une nouvelle.
- **Depuis :** une demande se dépose seulement après la confirmation. Ces deux contrôles restent, pour les demandes déposées avant ce changement.

## A-40 : Base arrêtée, la connexion annonce un mauvais mot de passe

- **Étapes :** arrêter la base, puis se connecter avec le bon mot de passe.
- **Attendu :** « Le service ne répond pas ». **Obtenu :** « Email ou mot de passe incorrect ».
- **Correction :** la page distingue une panne d’un refus (`Securite`).

## A-41 : Un vrai serveur d’emails peut recevoir les messages sans chiffrement

- **Étapes :** régler un serveur qui ne propose pas STARTTLS ; mettre un `$` dans le mot de passe ; garder le port 587 sans indiquer d’hôte.
- **Attendu :** aucun envoi en clair ; le mot de passe entier ; la boîte de démonstration. **Obtenu :** un envoi en clair, malgré ce que disait le guide ; un mot de passe coupé ; plus aucun email.
- **Correction :** avec un vrai serveur, STARTTLS est exigé. Les exemples mettent les mots de passe entre apostrophes. La boîte de démonstration écoute aussi sur le port 587.
- **Vérification :** le chiffrement a un test. Le mot de passe et le port ont été vérifiés à la main avec `docker compose config` et Mailpit.

## A-42 : Des textes sans limite, et un titre vide accepté

- **Étapes :** par une requête fabriquée, envoyer un énoncé de 6 000 lettres, ou un caractère nul dans un titre, une question, une recherche ou un email.
- **Attendu :** un refus clair, ou le caractère ignoré. **Obtenu :** l’énoncé enregistré ; un cours au titre vide ; « Cet enregistrement existe déjà ».
- **Correction :** l’énoncé, les réponses, le motif d’un refus et la description d’un cursus ont côté serveur la limite de leur formulaire. Le caractère nul est retiré de tous les champs (`SansCaractereNul`).

## A-43 : Le refus d’un prérequis en rond accuse le mauvais cours

- **Étapes :** Statistiques 1 demande Python, qui demande Statistiques 2 ; ajouter Statistiques 1 aux prérequis de Statistiques 2.
- **Attendu :** le cours à modifier, Python. **Obtenu :** « Retirez ce prérequis de l’autre cours », alors que Statistiques 1 ne demande pas Statistiques 2.
- **Correction :** le message nomme le cours intermédiaire et ce qu’il faut y retirer.

## A-44 : Les diplômes d’une demande remplacée restent sur le disque

- **Étapes :** s’inscrire deux fois comme enseignant avant de confirmer, puis regarder le dossier des diplômes.
- **Attendu :** les fichiers de la dernière demande. **Obtenu :** ceux des deux.
- **Correction :** quand un diplôme quitte la base, son fichier est effacé, une fois l’inscription enregistrée (`MenageDiplomes`). Un effacement impossible est noté dans le journal, et l’inscription reste valable. Les fichiers laissés avant cette correction ne sont pas effacés.
- **Depuis :** aucun diplôme n’est déposé avant la confirmation. La correction sert encore pour les demandes déposées avant ce changement.

## A-45 : Deux cours publiés peuvent porter le même titre

- **Étapes :** publier « Python » alors qu’un cours publié s’appelle déjà ainsi, puis l’ajouter comme prérequis.
- **Attendu :** un seul cours possible. **Obtenu :** deux cours impossibles à distinguer, et un lien vers le plus ancien.
- **Cause :** le cahier ne dit rien des titres identiques.
- **Correction :** nouvelle règle RG-42, **à valider par écrit par le groupe** : deux cours publiés n’ont pas le même titre, même en majuscules. La base le garantit (`V5__titre_unique.sql`). Pour la retirer : [guide du développeur](../developpeur.md).

## A-46 : Des pages perdent une saisie ou la place de la personne

- **Étapes :** annuler un créneau lointain ; enregistrer un titre de PDF sans fichier ; faire refuser un formulaire qui contient un PDF ; ouvrir une adresse inconnue.
- **Attendu :** la même page ; un message ; la section du PDF ouverte ; un titre juste. **Obtenu :** la première page ; le titre perdu sans rien dire ; la section repliée ; « Accès refusé ».
- **Correction :** chaque cas donne le résultat attendu. Pour une adresse inconnue, le titre est « Page inaccessible ».

## A-47 : Une sauvegarde peut entrer dans le dépôt

- **Étapes :** suivre le guide de sauvegarde dans le dossier du projet, puis lancer `git status`.
- **Attendu :** rien à ajouter. **Obtenu :** `uv.dump` et `fichiers.tgz`, qui contiennent les emails et les diplômes. La restauration ne disait pas de redémarrer l’application.
- **Correction :** Git ignore ces fichiers, et le guide donne le redémarrage.
- **Vérification :** vérifié à la main avec `git check-ignore`.

## A-48 : Le catalogue décrit mal l’ouverture d’un compte enseignant

- **Étapes :** ouvrir le catalogue sans être connecté, et lire « Vous enseignez ? ».
- **Attendu :** l’administrateur étudie la demande avant de laisser publier. **Obtenu :** « avant de vous ouvrir un compte », alors que le compte s’ouvre dès la confirmation de l’email.
- **Cause :** la phrase, reprise de la maquette, n’a pas suivi le nouveau parcours des enseignants (`catalogue.html`).
- **Correction :** « Créez votre compte, puis déposez vos diplômes. L’administrateur les étudie avant de vous laisser publier. » La maquette est à mettre à jour.

## A-49 : Un titre pris au même instant fait perdre la saisie

- **Étapes :** deux enseignants publient au même instant un cours du même titre.
- **Attendu :** le second lit « Un cours publié porte déjà ce titre », avec son formulaire encore rempli. **Obtenu :** « Cet enregistrement existe déjà ou est encore utilisé », sans le formulaire. Un seul cours est publié, comme prévu.
- **Cause :** la base refusait le second après le contrôle de l’application, et ce refus passait par la page générale (`Erreurs`).
- **Correction :** les formulaires de cours s’enregistrent l’un après l’autre, grâce à un verrou dans la base (`CoursRepository.attendreSonTour`). Le second voit donc le titre du premier. L’index unique reste.

## A-50 : Deux enseignants peuvent créer un rond de prérequis au même instant

- **Étapes :** au même instant, un enseignant demande le cours B avant A, et l’autre le cours A avant B.
- **Attendu :** le second est refusé, comme quand les envois se suivent (A-23). **Obtenu :** les deux sont enregistrés.
- **Cause :** chaque envoi cherchait un rond sans voir l’autre, qui n’était pas encore enregistré (`Cours.exiger`). Aucun verrou ne les faisait attendre.
- **Gravité :** mineure, à confirmer par le groupe. Le cahier n’interdit pas les ronds, c’est un choix du projet, et un prérequis ne bloque pas l’accès à un cours (RG-08).
- **Correction :** le même verrou que pour A-49. Un rond créé avant cette correction reste en place : il ne bloque aucune page.

## Essais corrigés

Deux essais échouaient sans que l’application soit en cause. Ils ne comptent donc pas parmi les anomalies.

- **CT-87** refusait la date « 1er janvier », car il attendait un nombre.
- **CT-86** au clavier choisissait un quatrième créneau, même quand les autres essais n’en laissaient que trois.
