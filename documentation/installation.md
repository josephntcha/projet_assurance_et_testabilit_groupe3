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

## Recommencer ou arrêter

| Besoin | Commande |
|---|---|
| Recharger la démonstration, en effaçant toutes les données | `docker compose run --rm app demo --effacer` |
| Arrêter, en gardant les données | `docker compose stop` |
| Redémarrer | `docker compose up -d` |
| Lire le journal | `docker compose logs app` |
| Tout supprimer, données comprises | `docker compose down -v` |

Les séances de démonstration sont placées autour de l’heure du chargement. Rechargez la démonstration juste avant une présentation.

## Régler

Tout est facultatif. Copiez `.env.exemple` en `.env`, retirez le `#` devant la ligne voulue, puis relancez `docker compose up -d`.

| Variable | Rôle |
|---|---|
| `UV_PORT`, `UV_PORT_EMAIL` | Changer les ports 8080 et 8025 |
| `UV_ADRESSE` | Adresse écrite dans les emails, si l’application n’est pas sur ce poste |
| `UV_BASE_MDP` | Mot de passe de la base, à choisir avant le premier démarrage |
| `UV_SECRET_JETON` | Secret des liens envoyés par email, 32 caractères au moins. Vide, il change à chaque démarrage et les anciens liens cessent de marcher |
| `UV_VIDEO` | `simulee` (par défaut) ou `jaas` |

## Activer la vraie visioconférence

Par défaut, la salle est simulée : elle s’ouvre aux bonnes heures et aux bonnes personnes, mais ne transmet ni son ni image. Pour une vraie salle :

1. Créez un compte sur <https://jaas.8x8.vc>, puis une clé d’API. Vous obtenez une clé privée.
2. Dans `.env`, remplissez `UV_VIDEO=jaas`, `UV_JAAS_APP_ID`, `UV_JAAS_KEY_ID` et `UV_JAAS_CLE`.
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
| Autre erreur | Lisez `docker compose logs app` |

Pour une mise en ligne, placez un serveur HTTPS devant l’application, choisissez `UV_BASE_MDP` et `UV_SECRET_JETON`, et réglez `UV_ADRESSE`.
