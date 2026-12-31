---
title: "Architecture de l’Université virtuelle"
template: arch-spine
status: final
created: "2026-12-24"
updated: "2026-12-24"
---

# Architecture de l’Université virtuelle

## Context and inherited invariants

Ce document fixe ce que deux épopées construites séparément pourraient rendre incompatible. Il s’appuie sur l’[initiative](../initiative-universite-virtuelle.md) (OKR-1 à OKR-4, INV-1 à INV-5) et sur la fiche technique, qui reste la référence pour les tables, les vues et les routes.

## Design paradigm and boundaries

Une seule application Spring Boot, découpée en modules par métier. Chaque module contient ses contrôleurs, ses services, ses entités et ses repositories.

```mermaid
flowchart LR
  apprentissage --> evaluation --> catalogue --> compte
  apprentissage --> tutorat --> catalogue
  tutorat --> video
  tutorat --> notification
  compte --> notification
  compte --> fichier
  catalogue --> fichier
```

Le module `commun` (sécurité, dates, erreurs, jetons) sert à tous. Le catalogue a besoin de savoir qui est inscrit : il déclare l’interface `Inscriptions`, et `apprentissage` y répond. La dépendance reste donc à sens unique.

## Invariants and decisions

### AD-1 — La base garantit l’unicité d’un créneau

- **Binds:** E05
- **Prevents:** deux réservations actives du même créneau (INV-1, OKR-1).
- **Rule:** un index unique partiel porte sur la plage et le début, pour les réservations non annulées. Le code traduit la violation en « Ce créneau vient d’être réservé ».
- **Why:** un contrôle fait seulement dans le code laisse passer deux demandes simultanées.

### AD-2 — L’étudiant est verrouillé pendant qu’il agit

- **Binds:** E03, E05
- **Prevents:** deux séances du même cours créées par un double envoi. Plusieurs départs d’examen envoyés ensemble comptent, eux, comme des départs successifs.
- **Rule:** réserver, commencer et rendre un examen verrouillent d’abord la ligne de l’étudiant.

### AD-3 — Ce qui se calcule ne se stocke pas

- **Binds:** all
- **Prevents:** un score, une progression ou un état de séance différent de l’historique.
- **Rule:** score, progression, état d’un examen et état d’une séance se lisent dans l’historique, avec l’horloge du serveur (INV-4).

### AD-4 — Une horloge injectée

- **Binds:** all
- **Prevents:** des règles de 2 heures, 48 heures ou 45 jours impossibles à tester.
- **Rule:** aucun service n’appelle `Instant.now()` : il reçoit un `Clock`.

### AD-5 — Les emails partent après la validation en base

- **Binds:** E01, E05, E06
- **Prevents:** un email pour une réservation qui n’existe pas, ou une réservation perdue parce que l’email est en panne.
- **Rule:** un service publie un événement. Le module `notification` l’envoie après la transaction et signale un échec sans l’annuler.

### AD-6 — Le fournisseur vidéo est derrière une interface

- **Binds:** E06
- **Prevents:** une dépendance du tutorat à JaaS (INV-5).
- **Rule:** seul `video` connaît JaaS. `UV_VIDEO` choisit entre `jaas` et `simulee`.

### AD-7 — Toute route est refusée par défaut

- **Binds:** all
- **Prevents:** une page ajoutée sans contrôle d’accès (INV-2).
- **Rule:** la table des droits est dans `Securite`. Un test compare les routes du code à cette table.

## Consistency conventions

| Concern | Convention |
| --- | --- |
| Noms | Français, sans accent dans le code. Suffixe `Service` pour une règle métier, `Repository` pour la base |
| Service | Annotation `@ServiceMetier` : une transaction par appel. Un service par responsabilité |
| Refus | `RegleNonRespectee` (409), `AccesRefuse` (403), `Introuvable` (404), chacun avec la cause et l’aide |
| Dates | `Instant` en base et dans le code. Affichage par `Dates`, au fuseau du Bénin |
| Tests | Le nom commence par le numéro du cas ou de l’exigence |
| Réglages | Variables d’environnement `UV_*`. Aucun secret dans le dépôt |

## Stack

| Name | Version |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.2.1 |
| PostgreSQL | 17 |
| Playwright | 1.66.1 |
| axe | 4.14.1 |
| JaCoCo | 0.8.16 |
| ck | 0.7.0 |

## Structural seed and operations

Trois conteneurs Docker : l’application (512 Mo au plus), PostgreSQL et Mailpit. Deux volumes gardent la base et les fichiers PDF. Flyway crée le schéma au démarrage. La sauvegarde consiste à copier ces deux volumes.

## Capability map

| Capability | Module | Governing decisions |
| --- | --- | --- |
| CAP-1 | compte | AD-5, AD-7 |
| CAP-2 | catalogue, fichier | AD-7 |
| CAP-3 | evaluation | AD-2, AD-3, AD-4 |
| CAP-4 | apprentissage | AD-3 |
| CAP-5 | tutorat | AD-1, AD-2, AD-3, AD-4 |
| CAP-6 | tutorat, video, notification | AD-5, AD-6 |
| CAP-7 | commun | AD-7 |

## Explicitly deferred decisions

- Plusieurs serveurs d’application : hors périmètre. Le planificateur des rappels resterait correct, car la clé de `rappel_envoye` empêche un double envoi.
- HTTPS : à placer devant l’application par un serveur mandataire, dès qu’elle quitte le poste local (ENF-01).
