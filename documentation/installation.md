# Installer l’application

## Ce qu’il faut

- Docker avec Compose v2.24 ou plus. Sous Windows : Docker Desktop, démarré. Vérifiez avec `docker compose version`.
- Une connexion Internet pour la première construction.
- Les ports 8080 et 8025 libres, et environ 1 Go de mémoire.

## Installer

1. Ouvrez un terminal dans le dossier du projet.
2. Construisez et démarrez l’application :

   ```
   docker compose up -d --build --wait
   ```

   La commande rend la main quand l’application répond.
3. Chargez les données de démonstration :

   ```
   docker compose run --rm app demo
   ```

4. Ouvrez <http://localhost:8080> et connectez-vous avec `awa@exemple.bj` et `demo-ifri-2027`. Les autres comptes sont dans le [README](../README.md).

Les emails ne partent pas vers Internet : ils arrivent tous sur <http://localhost:8025>.

L’application et la boîte des emails ne répondent que sur ce poste : un autre appareil du même réseau ne peut pas les ouvrir.

## Partir d’une base vide

Sans les données de démonstration, aucun compte n’existe. Le premier administrateur se crée ainsi, une seule fois :

1. Créez un compte étudiant depuis la page « Créer un compte », ouvrez le lien reçu par email, puis saisissez votre mot de passe.
2. Donnez-lui le rôle d’administrateur, avec votre adresse à la place de `vous@exemple.bj` :

   ```
   docker compose exec base psql -U uv -d uv -c "UPDATE utilisateur SET role = 'ADMINISTRATEUR' WHERE email = 'vous@exemple.bj'"
   ```

   La commande répond `UPDATE 1`. Avec `UPDATE 0`, l’adresse est mal écrite.
3. Cliquez sur « Quitter », puis reconnectez-vous.

Il ajoute ensuite les domaines et les cursus dans « Catalogue », et accepte les enseignants dans « Demandes ».

## Recommencer ou arrêter

| Besoin | Commande |
|---|---|
| Recharger la démonstration, en effaçant toutes les données | `docker compose run --rm app demo --effacer` |
| Arrêter, en gardant les données | `docker compose stop` |
| Redémarrer | `docker compose up -d` |
| Lire le journal | `docker compose logs app` |
| Tout supprimer, données comprises | `docker compose down -v` |

Les séances de démonstration sont placées autour de l’heure du chargement. Rechargez la démonstration juste avant une présentation.

## Sauvegarder et restaurer

Les données sont à deux endroits : la base, et les PDF (cours et diplômes). Sauvegardez les deux ensemble.

```
docker compose exec base pg_dump -U uv -d uv -Fc -f /tmp/uv.dump
docker compose cp base:/tmp/uv.dump uv.dump
docker compose exec app tar -czf /tmp/fichiers.tgz -C /donnees fichiers
docker compose cp app:/tmp/fichiers.tgz fichiers.tgz
```

La sauvegarde contient les diplômes et les emails : rangez-la dans un endroit protégé, hors du dépôt. Git ignore `uv.dump` et `fichiers.tgz`, pour qu’ils n’y entrent pas par erreur.

Pour restaurer, l’application doit tourner. **Ces commandes remplacent les données présentes.**

```
docker compose cp uv.dump base:/tmp/uv.dump
docker compose exec base pg_restore -U uv -d uv --clean --if-exists /tmp/uv.dump
docker compose cp fichiers.tgz app:/tmp/fichiers.tgz
docker compose exec app tar -xzf /tmp/fichiers.tgz -C /donnees
docker compose restart app
```

Le redémarrage met la base restaurée à jour, si la sauvegarde vient d’une version plus ancienne.

## Lire le journal des actions

Les réservations, les annulations, les absences et les décisions sur les enseignants sont dans la vue `journal` de la base (ENF-06). Les vingt dernières :

```
docker compose exec base psql -U uv -d uv -c "SELECT j.le, u.email, j.action, j.objet_id FROM journal j JOIN utilisateur u ON u.id = j.auteur_id ORDER BY j.le DESC LIMIT 20"
```

## Régler

Tout est facultatif. Copiez `.env.exemple` en `.env`, retirez le `#` devant la ligne voulue, puis relancez `docker compose up -d`.

| Variable | Rôle |
|---|---|
| `UV_PORT`, `UV_PORT_EMAIL` | Changer les ports 8080 et 8025 |
| `UV_ADRESSE` | Adresse écrite dans les emails, si l’application n’est pas sur ce poste |
| `UV_BASE_MDP` | Mot de passe de la base, à choisir avant le premier démarrage |
| `UV_SECRET_JETON` | Secret des liens envoyés par email, 32 caractères au moins. Vide, il change à chaque démarrage et les anciens liens cessent de marcher |
| `UV_EMAIL_HOTE`, `UV_EMAIL_PORT`, `UV_EMAIL_UTILISATEUR`, `UV_EMAIL_MDP`, `UV_EMAIL_EXPEDITEUR` | Un vrai serveur d’emails, voir ci-dessous |
| `UV_VIDEO` | `simulee` (par défaut) ou `jaas` |

## Envoyer de vrais emails

Par défaut, tous les emails restent dans la boîte de démonstration. Pour les envoyer, remplissez dans `.env` les réglages donnés par votre fournisseur :

```
UV_EMAIL_HOTE=smtp.exemple.bj
UV_EMAIL_PORT=587
UV_EMAIL_UTILISATEUR=universite
UV_EMAIL_MDP='le-mot-de-passe'
UV_EMAIL_EXPEDITEUR=ne-pas-repondre@exemple.bj
UV_ADRESSE=https://universite.exemple.bj
```

Relancez `docker compose up -d`, puis créez un compte pour vérifier que le lien arrive. Gardez les apostrophes autour du mot de passe : sans elles, un `$` ou un ` #` en coupe la fin. Une apostrophe dans le mot de passe s’écrit `\'`.

Le port 587 convient. Avec un vrai serveur, la connexion est toujours chiffrée avec STARTTLS : si le serveur ne le propose pas, aucun email ne part. Le port 465 n’est pas pris en charge.

## Activer la vraie visioconférence

Par défaut, la salle est simulée : elle s’ouvre aux bonnes heures et aux bonnes personnes, mais ne transmet ni son ni image. Pour une vraie salle :

1. Créez un compte sur <https://jaas.8x8.vc>, puis une clé d’API. Vous obtenez une clé privée.
2. Dans `.env`, remplissez `UV_VIDEO=jaas`, `UV_JAAS_APP_ID`, `UV_JAAS_KEY_ID` et `UV_JAAS_CLE`. Collez la clé entière **entre guillemets**, avec ses lignes BEGIN et END :

   ```
   UV_JAAS_CLE="-----BEGIN PRIVATE KEY-----
   MIIEvQIBADANBg...
   -----END PRIVATE KEY-----"
   ```

   Les clés qui commencent par `BEGIN PRIVATE KEY` et par `BEGIN RSA PRIVATE KEY` sont acceptées, si elles n’ont pas de mot de passe.
3. Relancez `docker compose up -d`, puis entrez dans une salle avec deux comptes, depuis deux navigateurs.

La clé privée ne doit jamais entrer dans le dépôt. Le fichier `.env` en est déjà exclu.

## Si quelque chose ne marche pas

| Problème | Solution |
|---|---|
| « port is already allocated » | Changez `UV_PORT` ou `UV_PORT_EMAIL` dans `.env` |
| « unknown command: docker compose » | Installez le module Compose v2 de Docker |
| La construction s’arrête pendant un téléchargement | Relancez la même commande |
| La démonstration refuse de se charger | La base contient déjà des données. Ajoutez `--effacer` si vous acceptez de les perdre |
| Le micro ou la caméra restent bloqués | Un navigateur ne les autorise que sur `localhost` ou en HTTPS |
| « is unhealthy » à la fin du démarrage | Le poste est lent et l’application n’est pas encore prête. Attendez une minute, puis relancez la même commande |
| « unexpected character » ou « key cannot contain a space » en lisant `.env` | La clé JaaS n’est pas entre guillemets |
| Autre erreur | Lisez `docker compose logs app` |

Pour une mise en ligne, placez sur le même poste un serveur HTTPS devant l’application (elle n’écoute que `127.0.0.1`), choisissez `UV_BASE_MDP` et `UV_SECRET_JETON`, et réglez `UV_ADRESSE`.
