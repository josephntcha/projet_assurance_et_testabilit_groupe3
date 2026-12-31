## Deferred from: code review (2026-12-30) of analyse-avant-evaluation-result.md

- Email lent et délai de base de 5 s [src/main/resources/application.properties:9] — deferred: à mesurer avec k6 et un serveur d'emails muet
- File d'emails en arrière-plan sans limite, perdue au redémarrage [src/main/java/bj/uac/ifri/uv/compte/EnvoiCourrierCompte.java:43] — deferred: à mesurer sous charge
- Une requête par séance sur la page de l'enseignant [src/main/java/bj/uac/ifri/uv/tutorat/LignesSeances.java:27] — deferred: à mesurer sur /seances avec les données de charge
- Deux enseignants peuvent créer un rond de prérequis au même instant [src/main/java/bj/uac/ifri/uv/catalogue/Cours.java:104] — deferred: sans effet visible, le parcours ne boucle pas — corrigé le 2026-12-31 (A-50)
- Commandes de sauvegarde dans Git Bash [documentation/installation.md:64] — deferred: à essayer sous Windows
