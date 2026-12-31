# Démarrer le projet sur une machine, pas à pas

Ce guide part d’une machine où rien n’est installé. À la fin, l’application tourne sur votre poste avec des données de démonstration.

## Les dépendances du projet

### À installer vous-même

Pour démarrer l’application, il suffit de Git et de Docker. L’étape 1 montre comment les installer.

| Outil | Version | À quoi il sert |
|---|---|---|
| Git | Récente | Récupérer le code |
| Docker | Récente | Faire tourner l’application, la base et les emails |
| Docker Compose | 2.24 ou plus | Démarrer le tout avec une seule commande. Compris dans Docker Desktop |
| Docker Buildx | 0.17 ou plus | Construire l’application. Compris dans Docker Desktop |

Il faut aussi :

- Windows 10 ou 11, macOS ou Linux ;
- un navigateur récent ;
- une connexion Internet pour la première fois ;
- environ 1 Go de mémoire libre et 3 Go de disque ;
- les droits d’administrateur, pour installer Docker.

### Téléchargées toutes seules

**N’installez rien de cette liste.** Docker s’en charge à l’étape 4.

| Dépendance | Version | Rôle |
|---|---|---|
| Java (Eclipse Temurin) | 21 | Construire et exécuter l’application |
| Maven | 3.10.2 | Télécharger les bibliothèques et construire |
| Spring Boot | 4.2.1 | Base de l’application : pages web, sécurité, accès aux données, emails |
| Thymeleaf, Flyway, pilote PostgreSQL | Fixée par Spring Boot | Écrire les pages, créer les tables, parler à la base |
| PostgreSQL | 17 | Base de données |
| Mailpit | Dernière | Boîte qui reçoit les emails de démonstration |

La liste complète des bibliothèques Java est dans [pom.xml](pom.xml).

### En plus, pour modifier le code ou lancer les tests

Inutile si vous voulez seulement utiliser l’application.

| Outil | Version | Pour quoi faire |
|---|---|---|
| JDK | 21 ou plus | Lancer le code directement et passer les tests Java. Docker reste nécessaire pour la base. Maven n’est pas à installer : `./mvnw` le télécharge. Sous Windows, tapez les commandes dans Git Bash |
| Node.js, avec npm | 22.12 ou plus | Lancer les tests dans le navigateur et les mesures de qualité |
| Playwright et axe | 1.66.1 et 4.14.1 | Piloter Chrome et Firefox. S’installent avec `npm ci`, puis `npx playwright install chromium firefox` |

Les commandes sont dans le [guide du développeur](documentation/developpeur.md).

## Étape 1 : installer Git et Docker

Si vous les avez déjà, passez à l’étape 2.

### Windows

1. Installez Git : <https://git-scm.com/download/win>. Gardez les choix proposés.
2. Installez Docker Desktop : <https://docs.docker.com/desktop/setup/install/windows-install/>. Acceptez WSL 2 s’il est proposé, puis redémarrez le poste si on vous le demande.
3. Ouvrez Docker Desktop et attendez qu’il indique que le moteur tourne (« Engine running »). Il doit rester ouvert.

### macOS

1. Installez Docker Desktop : <https://docs.docker.com/desktop/setup/install/mac-install/>. Choisissez la version de votre puce, Apple ou Intel.
2. Ouvrez Docker Desktop et attendez « Engine running ».
3. Tapez `git --version` dans un terminal. Si Git manque, macOS propose de l’installer.

### Ubuntu

```
sudo apt update
sudo apt install git docker.io docker-compose-v2 docker-buildx
sudo usermod -aG docker $USER
```

Fermez ensuite votre session et rouvrez-la, sinon Docker répondra « permission denied ».

Pour une autre distribution Linux, suivez <https://docs.docker.com/engine/install/>.

## Étape 2 : vérifier l’installation

Ouvrez un terminal (PowerShell sous Windows) et tapez ces commandes une par une :

```
git --version
docker compose version
docker buildx version
docker run --rm hello-world
```

Les trois premières doivent afficher un numéro de version, 2.24 ou plus pour Compose. La dernière doit afficher « Hello from Docker! ». Sinon, voyez [Si une étape échoue](#si-une-étape-échoue).

## Étape 3 : récupérer le projet

```
git clone https://github.com/josephntcha/projet_assurance_et_testabilit_groupe3.git
cd projet_assurance_et_testabilit_groupe3
```

Vous avez reçu le projet en fichier ZIP ? Décompressez-le, puis ouvrez le terminal dans le dossier qui contient `compose.yaml`.

Toutes les commandes suivantes se tapent dans ce dossier.

## Étape 4 : construire et démarrer

```
docker compose up -d --build --wait
```

La première fois, comptez plusieurs minutes, selon votre connexion : Docker télécharge ce qu’il faut et construit l’application. C’est terminé quand le terminal vous rend la main sans erreur.

## Étape 5 : charger les données de démonstration

```
docker compose run --rm app demo
```

Cherchez « Données de démonstration chargées » dans les dernières lignes affichées. Sans cette étape, l’application est vide et aucun compte n’existe. Pour partir quand même d’une base vide, voyez [comment créer le premier administrateur](documentation/installation.md#partir-dune-base-vide).

## Étape 6 : se connecter

1. Ouvrez <http://localhost:8080> dans votre navigateur.
2. Cliquez sur « Se connecter ».
3. Entrez l’un de ces comptes. Le mot de passe est le même pour tous : `demo-ifri-2027`.

| Rôle | Email |
|---|---|
| Étudiante | `awa@exemple.bj` |
| Enseignant | `koffi@exemple.bj` |
| Administrateur | `admin@exemple.bj` |

Les emails envoyés par l’application ne partent pas sur Internet. Lisez-les sur <http://localhost:8025>.

**Le projet est démarré.** Les autres comptes sont dans le [README](README.md), et le [guide d’utilisation](documentation/guide-utilisateur.md) explique ce que chaque rôle peut faire.

## Les fois suivantes

| Je veux | Commande |
|---|---|
| Arrêter, en gardant les données | `docker compose stop` |
| Redémarrer | `docker compose up -d --wait` |
| Remettre la démonstration à neuf (**efface toutes les données**) | `docker compose run --rm app demo --effacer` |
| Prendre la dernière version du code | `git pull`, puis `docker compose up -d --build --wait` |
| Tout supprimer, **données comprises** | `docker compose down -v` |

Sous Windows et macOS, ouvrez Docker Desktop avant de redémarrer.

Avant une présentation, remettez la démonstration à neuf : les séances de tutorat sont placées autour de l’heure du chargement.

## Si une étape échoue

| Message ou problème | Que faire |
|---|---|
| « unknown command: docker compose » | Compose manque. Sous Ubuntu, refaites l’étape 1. Si Docker vient du dépôt officiel de Docker : `sudo apt install docker-compose-plugin docker-buildx-plugin` |
| « unknown command: docker buildx » | Buildx manque. Sous Ubuntu : `sudo apt install docker-buildx` |
| « Cannot connect to the Docker daemon » | Docker est arrêté. Ouvrez Docker Desktop ou, sous Linux, tapez `sudo systemctl start docker` |
| « permission denied » avec Docker, sous Linux | Fermez votre session et rouvrez-la après `usermod` (étape 1) |
| « no configuration file provided » | Vous n’êtes pas dans le dossier du projet. Refaites le `cd` de l’étape 3 |
| « port is already allocated » ou « address already in use » | Un autre programme utilise le port 8080 ou 8025. Voyez ci-dessous |
| La construction s’arrête pendant un téléchargement | Relancez la commande de l’étape 4 |
| « is unhealthy » à la fin de l’étape 4 | Le poste est lent et l’application n’est pas encore prête. Attendez une minute, puis relancez la même commande |
| « La base contient déjà des comptes » | La démonstration est déjà chargée : passez à l’étape 6 |
| Autre erreur | Lisez le journal : `docker compose logs app` |

### Changer de port

1. Créez un fichier `.env` à côté de `compose.yaml`, avec ces deux lignes :

   ```
   UV_PORT=8081
   UV_PORT_EMAIL=8026
   ```

2. Relancez la commande de l’étape 4.
3. Ouvrez <http://localhost:8081> pour l’application et <http://localhost:8026> pour les emails.

## Aller plus loin

- [Installation](documentation/installation.md) : tous les réglages et la vraie visioconférence. Par défaut, la salle de tutorat est simulée, sans son ni image.
- [Guide du développeur](documentation/developpeur.md) : modifier le code et lancer les tests.
