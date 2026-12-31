# Université virtuelle

Des cours en ligne rangés en cursus, un examen final par cours, et du tutorat individuel en visioconférence. Projet AQL, Master 2 Génie Logiciel, IFRI.

## Démarrer

Il faut Docker avec Compose v2, et rien d’autre.

```
docker compose up -d --build --wait
docker compose run --rm app demo
```

La première commande construit et démarre l’application ; comptez plusieurs minutes la première fois. La seconde charge les données de démonstration. Ouvrez ensuite :

- <http://localhost:8080> : l’application ;
- <http://localhost:8025> : la boîte qui reçoit tous les emails de démonstration.

Docker n’est pas installé, ou une commande échoue ? Suivez le [guide de démarrage pas à pas](DEMARRAGE.md).

## Comptes de démonstration

Le mot de passe de tous les comptes est `demo-ifri-2027`.

| Email | Rôle | Situation |
|---|---|---|
| `admin@exemple.bj` | Administrateur | Des demandes d’enseignants à traiter |
| `koffi@exemple.bj` | Enseignant accepté | Cours de mathématiques, disponibilités, séances |
| `rachelle@exemple.bj` | Enseignante acceptée | Autres cours et disponibilités |
| `clarisse@exemple.bj` | Enseignante | Demande en attente |
| `boniface@exemple.bj` | Enseignant | Refusé une fois, nouvelle demande en attente |
| `felicite@exemple.bj` | Enseignante | Demande refusée |
| `awa@exemple.bj` | Étudiante | 50 points, 2 cours validés sur 5, une séance bientôt |
| `didier@exemple.bj` | Étudiant | 14 points, trois tentatives d’examen échouées |
| `mariam@exemple.bj` | Étudiante | Compte neuf |
| `boris@exemple.bj` | Étudiant | Cursus terminé, salle ouverte juste après le chargement (jusqu’à 23 h) |
| `sena@exemple.bj` | Étudiante | 2 points, réservation bloquée |

## Documentation

- [Démarrage pas à pas](DEMARRAGE.md) : partir d’une machine où rien n’est installé.
- [Installation](documentation/installation.md) : réglages, vraie visio, pannes courantes.
- [Guide d’utilisation](documentation/guide-utilisateur.md) : un chapitre par rôle.
- [Guide du développeur](documentation/developpeur.md) : structure du code, tests, limites connues.
- [Mesures de qualité](documentation/qualite/mesures.md), [table des résultats](documentation/qualite/table-des-resultats.md) et [anomalies](documentation/qualite/anomalies.md).
- Spécifications : dossier [docs](docs). Découpage BMAD du travail : dossier [_bmad-output](_bmad-output).
