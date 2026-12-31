-- Données de démonstration. Toutes les dates se calculent depuis le jour du chargement.
-- :MDP est remplacé par le mot de passe haché, le même pour tous les comptes.
SET LOCAL TIME ZONE 'Africa/Porto-Novo';

CREATE FUNCTION pg_temp.qui(p text) RETURNS bigint LANGUAGE sql AS $$ SELECT id FROM utilisateur WHERE email = p || '@exemple.bj' $$;
CREATE FUNCTION pg_temp.le_cours(t text) RETURNS bigint LANGUAGE sql AS $$ SELECT id FROM cours WHERE titre = t $$;
CREATE FUNCTION pg_temp.le_cursus(t text) RETURNS bigint LANGUAGE sql AS $$ SELECT id FROM cursus WHERE titre = t $$;
-- Le dernier jour j (1 = lundi) strictement avant aujourd'hui, puis n semaines plus tôt
CREATE FUNCTION pg_temp.passe(j int, n int) RETURNS date LANGUAGE sql AS $$
  SELECT current_date - ((extract(isodow FROM current_date)::int - j + 6) % 7 + 1) - 7 * n $$;

INSERT INTO utilisateur (email, mot_de_passe, prenom, nom, role, email_confirme_le, cree_le)
SELECT v.nom_court || '@exemple.bj', ':MDP', v.prenom, v.nom, v.role, now() - interval '40 days', now() - interval '40 days'
FROM (VALUES
  ('admin', 'Inès', 'Akpo', 'ADMINISTRATEUR'),
  ('koffi', 'Koffi', 'Dossou', 'ENSEIGNANT'), ('rachelle', 'Rachelle', 'Agbo', 'ENSEIGNANT'),
  ('clarisse', 'Clarisse', 'Tossou', 'ENSEIGNANT'), ('boniface', 'Boniface', 'Ahouan', 'ENSEIGNANT'), ('felicite', 'Félicité', 'Zinsou', 'ENSEIGNANT'),
  ('awa', 'Awa', 'Kora', 'ETUDIANT'), ('didier', 'Didier', 'Hounkpè', 'ETUDIANT'), ('mariam', 'Mariam', 'Sanni', 'ETUDIANT'),
  ('boris', 'Boris', 'Gbaguidi', 'ETUDIANT'), ('sena', 'Sèna', 'Adjovi', 'ETUDIANT')) AS v (nom_court, prenom, nom, role);

INSERT INTO demande_enseignant (enseignant_id, deposee_le, decision, motif, decidee_le, administrateur_id) VALUES
  (pg_temp.qui('koffi'), now() - interval '39 days', 'ACCEPTEE', NULL, now() - interval '38 days', pg_temp.qui('admin')),
  (pg_temp.qui('rachelle'), now() - interval '39 days', 'ACCEPTEE', NULL, now() - interval '38 days', pg_temp.qui('admin')),
  (pg_temp.qui('boniface'), now() - interval '20 days', 'REFUSEE', 'Le diplôme joint est illisible. Envoyez un scan plus net.', now() - interval '18 days', pg_temp.qui('admin')),
  (pg_temp.qui('felicite'), now() - interval '12 days', 'REFUSEE', 'Il manque le diplôme de master cité dans votre demande.', now() - interval '10 days', pg_temp.qui('admin')),
  (pg_temp.qui('clarisse'), now() - interval '3 days', NULL, NULL, NULL, NULL),
  (pg_temp.qui('boniface'), now() - interval '1 day', NULL, NULL, NULL, NULL);
INSERT INTO document (demande_id, nom_fichier)
SELECT d.id, f.nom FROM demande_enseignant d CROSS JOIN (VALUES ('Diplôme de master.pdf'), ('Attestation d’enseignement.pdf')) AS f (nom) ORDER BY d.id, f.nom DESC;

INSERT INTO domaine (nom) VALUES ('Mathématiques'), ('Informatique');
INSERT INTO sous_filiere (domaine_id, nom)
SELECT d.id, v.nom FROM (VALUES ('Mathématiques', 'Statistiques'), ('Mathématiques', 'Algèbre'), ('Informatique', 'Programmation')) AS v (domaine, nom) JOIN domaine d ON d.nom = v.domaine;
INSERT INTO cursus (sous_filiere_id, titre, description)
SELECT s.id, v.titre, v.description FROM (VALUES
  ('Statistiques', 'Analyse de données', 'De la moyenne au rapport final : collecter, calculer, tester et montrer des données avec Python.'),
  ('Algèbre', 'Algèbre linéaire', 'Résoudre des systèmes, calculer avec des matrices et raisonner dans un espace vectoriel.'),
  ('Programmation', 'Développement web', 'Construire un site relié à une base de données, de la page HTML au serveur.')) AS v (sous_filiere, titre, description)
JOIN sous_filiere s ON s.nom = v.sous_filiere;

INSERT INTO cours (enseignant_id, titre, description, publie_le)
SELECT pg_temp.qui(v.enseignant), v.titre, v.description, CASE WHEN v.publie THEN now() - interval '35 days' END
FROM (VALUES
  ('koffi', 'Statistiques 1', 'Décrire une série de données : moyenne, médiane, quartiles, écart type et premiers graphiques.', true),
  ('rachelle', 'Python', 'Écrire ses premiers programmes : variables, conditions, boucles, listes et fonctions.', true),
  ('koffi', 'Statistiques 2', 'Passer de l’échantillon à la population : estimation, intervalle de confiance et tests d’hypothèse.', true),
  ('koffi', 'Visualisation', 'Choisir le bon graphique, le rendre lisible et éviter les représentations trompeuses.', true),
  ('rachelle', 'Projet d’analyse', 'Mener une étude complète sur un jeu de données réel, de la question au rapport.', true),
  ('koffi', 'Calcul matriciel', 'Additionner, multiplier et inverser des matrices, puis résoudre un système linéaire.', true),
  ('koffi', 'Espaces vectoriels', 'Familles libres, bases, dimension et applications linéaires.', true),
  ('rachelle', 'HTML et CSS', 'Structurer une page, la mettre en forme et la rendre accessible sur tous les écrans.', true),
  ('rachelle', 'Bases de données', 'Modéliser des données, écrire des requêtes SQL et garantir leur cohérence.', true),
  ('koffi', 'Histoire des mathématiques', 'Des tablettes babyloniennes à l’algèbre moderne, les idées qui ont fait les mathématiques.', true),
  ('koffi', 'Statistiques 3', 'Régression linéaire et analyse de la variance. Cours en préparation.', false)) AS v (enseignant, titre, description, publie);

INSERT INTO cursus_cours (cursus_id, cours_id, position)
SELECT pg_temp.le_cursus(v.cursus), pg_temp.le_cours(v.cours), v.position FROM (VALUES
  ('Analyse de données', 'Statistiques 1', 1), ('Analyse de données', 'Python', 2), ('Analyse de données', 'Statistiques 2', 3),
  ('Analyse de données', 'Visualisation', 4), ('Analyse de données', 'Projet d’analyse', 5),
  ('Algèbre linéaire', 'Calcul matriciel', 1), ('Algèbre linéaire', 'Espaces vectoriels', 2),
  ('Développement web', 'HTML et CSS', 1), ('Développement web', 'Python', 2), ('Développement web', 'Bases de données', 3)) AS v (cursus, cours, position);

INSERT INTO prerequis_cours (cours_id, requis_id)
SELECT pg_temp.le_cours(v.cours), pg_temp.le_cours(v.requis) FROM (VALUES
  ('Statistiques 2', 'Statistiques 1'), ('Visualisation', 'Statistiques 1'), ('Projet d’analyse', 'Python'), ('Projet d’analyse', 'Statistiques 2'),
  ('Espaces vectoriels', 'Calcul matriciel'), ('Bases de données', 'Python'), ('Statistiques 3', 'Statistiques 2')) AS v (cours, requis);
INSERT INTO prerequis_externe (cours_id, titre) VALUES (pg_temp.le_cours('Statistiques 2'), 'Probabilités de base'), (pg_temp.le_cours('Calcul matriciel'), 'Mathématiques de terminale');

INSERT INTO ressource (cours_id, titre, url)
SELECT c.id, 'Support de cours, ' || c.titre, NULL FROM cours c WHERE c.publie_le IS NOT NULL
UNION ALL SELECT c.id, 'Exercices corrigés, ' || c.titre, NULL FROM cours c WHERE c.titre IN ('Statistiques 1', 'Statistiques 2', 'Python')
UNION ALL SELECT pg_temp.le_cours(v.cours), v.titre, v.url FROM (VALUES
  ('Python', 'Tutoriel officiel de Python', 'https://docs.python.org/fr/3/tutorial/'),
  ('HTML et CSS', 'Apprendre le HTML, par MDN', 'https://developer.mozilla.org/fr/docs/Learn_web_development'),
  ('Bases de données', 'Documentation de PostgreSQL', 'https://docs.postgresql.fr/'),
  ('Statistiques 2', 'Test statistique, sur Wikipédia', 'https://fr.wikipedia.org/wiki/Test_statistique')) AS v (cours, titre, url);

-- Questions : la bonne réponse est toujours écrite en premier ici, puis déplacée selon le rang de la question.
CREATE TEMP TABLE redaction (rang serial, cours text, points smallint, enonce text, reponses text[]) ON COMMIT DROP;
INSERT INTO redaction (cours, points, enonce, reponses) VALUES
('Statistiques 1', 2, 'Quelle est la moyenne de 4, 8 et 12 ?', '{8,6,12,24}'),
('Statistiques 1', 2, 'Quelle est la médiane de 3, 5, 7, 9 et 41 ?', '{7,13,5,41}'),
('Statistiques 1', 3, 'Une valeur très grande s’ajoute à une série. Quel indicateur change le moins ?', '{La médiane,La moyenne,L’étendue,L’écart type}'),
('Statistiques 1', 3, 'Que mesure l’écart type ?', '{La dispersion autour de la moyenne,La valeur la plus fréquente,Le milieu de la série,Le nombre de valeurs}'),
('Statistiques 1', NULL, 'Quelle est la moyenne de 10, 12 et 14 ?', '{12,10,14,36}'),
('Statistiques 1', NULL, 'Dans une série rangée, que partage la médiane ?', '{La série en deux moitiés,La série en quatre parts,La moyenne en deux,Le total en deux}'),
('Statistiques 1', NULL, 'Quel graphique montre les effectifs d’une variable découpée en classes ?', '{Un histogramme,Un nuage de points,Une carte,Un organigramme}'),
('Python', 2, 'Que vaut len([4, 8, 15]) ?', '{3,2,15,27}'),
('Python', 2, 'Quel mot-clé définit une fonction ?', '{def,func,function,lambda()}'),
('Python', 3, 'Que vaut [n * 2 for n in range(3)] ?', '{"[0, 2, 4]","[2, 4, 6]","[0, 1, 2]","[1, 2, 3]"}'),
('Python', 3, 'Quelle erreur provoque la lecture d’une clé absente d’un dictionnaire avec d[cle] ?', '{KeyError,IndexError,ValueError,TypeError}'),
('Python', NULL, 'Que vaut 7 // 2 en Python ?', '{3,3.5,4,1}'),
('Python', NULL, 'Quelle structure répète une action pour chaque élément d’une liste ?', '{for,if,def,import}'),
('Python', NULL, 'Quel est l’indice du premier élément d’une liste ?', '{0,1,-1,Cela dépend de la liste}'),
('Statistiques 2', 2, 'Que contient un échantillon ?', '{Une partie de la population,Toute la population,Seulement des valeurs extrêmes,Uniquement des moyennes}'),
('Statistiques 2', 2, 'Quand la taille de l’échantillon augmente, que devient l’intervalle de confiance ?', '{Il se resserre,Il s’élargit,Il ne change pas,Il disparaît}'),
('Statistiques 2', 3, 'Le seuil est de 5 % et la valeur p vaut 0,02. Que conclure ?', '{On rejette l’hypothèse nulle,On accepte l’hypothèse nulle,Le test est invalide,Il faut doubler l’échantillon}'),
('Statistiques 2', 3, 'Qu’est-ce qu’une erreur de première espèce ?', '{Rejeter une hypothèse nulle vraie,Garder une hypothèse nulle fausse,Se tromper de population,Oublier une valeur}'),
('Statistiques 2', NULL, 'À quoi sert un test d’hypothèse ?', '{À décider à partir d’un échantillon,À ranger des données,À dessiner un graphique,À corriger des fautes de saisie}'),
('Statistiques 2', NULL, 'Que donne une estimation ponctuelle ?', '{Une seule valeur,Un intervalle,Une probabilité nulle,Un graphique}'),
('Statistiques 2', NULL, 'Quel niveau de confiance est le plus courant ?', '{95 %,5 %,50 %,100 %}'),
('Visualisation', 2, 'Quel graphique montre une évolution dans le temps ?', '{Une courbe,Un diagramme circulaire,Un histogramme,Un tableau croisé}'),
('Visualisation', 2, 'Que montre un nuage de points ?', '{Le lien entre deux variables,Une répartition en parts,Une hiérarchie,Un calendrier}'),
('Visualisation', 3, 'Pourquoi un axe vertical qui ne part pas de zéro peut-il tromper avec des barres ?', '{Il exagère les écarts,Il cache les couleurs,Il inverse les valeurs,Il supprime la légende}'),
('Visualisation', 3, 'Comment garder un graphique lisible sans la couleur ?', '{Ajouter des étiquettes ou des motifs,Réduire la taille du texte,Retirer les axes,Superposer les séries}'),
('Visualisation', NULL, 'Quel élément explique le sens des couleurs d’un graphique ?', '{La légende,Le titre,La grille,La marge}'),
('Visualisation', NULL, 'Quel graphique compare le mieux six catégories ?', '{Des barres,Un diagramme circulaire,Une courbe,Un nuage de points}'),
('Projet d’analyse', 2, 'Par quoi commence une étude de données ?', '{Une question précise,Un graphique,Une conclusion,Un choix de police}'),
('Projet d’analyse', 2, 'Que faire d’une valeur manquante ?', '{La signaler et justifier son traitement,La remplacer par zéro sans le dire,Supprimer le fichier,L’inventer}'),
('Projet d’analyse', 3, 'Qu’est-ce qui rend une analyse reproductible ?', '{Les données et le code fournis ensemble,Une belle mise en page,Un rapport très long,Un seul auteur}'),
('Projet d’analyse', 3, 'Deux variables sont corrélées. Que peut-on affirmer ?', '{Elles varient ensemble,L’une cause l’autre,Elles sont égales,Elles sont indépendantes}'),
('Projet d’analyse', NULL, 'Que met-on en premier dans un rapport destiné à un décideur ?', '{La conclusion,La liste des fichiers,Le code complet,Les annexes}'),
('Projet d’analyse', NULL, 'Quel fichier range des données en colonnes de texte ?', '{CSV,PNG,MP3,EXE}'),
('Projet d’analyse', NULL, 'Que vérifie-t-on avant tout calcul ?', '{La qualité des données,La couleur des graphiques,La longueur du rapport,Le nom du fichier}'),
('Calcul matriciel', 2, 'Quelle taille a le produit d’une matrice 2 × 3 par une matrice 3 × 4 ?', '{2 × 4,3 × 3,4 × 2,Il n’existe pas}'),
('Calcul matriciel', 2, 'Que vaut le produit d’une matrice carrée A par la matrice identité ?', '{A,L’identité,La matrice nulle,L’inverse de A}'),
('Calcul matriciel', 3, 'Quand une matrice carrée est-elle inversible ?', '{Quand son déterminant n’est pas nul,Quand elle est symétrique,Quand elle contient un zéro,Toujours}'),
('Calcul matriciel', 3, 'Que vaut le déterminant de la matrice de lignes (1, 2) et (3, 4) ?', '{-2,2,10,-10}'),
('Calcul matriciel', NULL, 'Combien de lignes a une matrice 5 × 2 ?', '{5,2,10,7}'),
('Calcul matriciel', NULL, 'Le produit de deux matrices est-il toujours commutatif ?', '{Non,Oui,Seulement s’il est nul,Seulement pour les matrices 3 × 3}'),
('Calcul matriciel', NULL, 'Quelle méthode résout un système linéaire par éliminations successives ?', '{Le pivot de Gauss,La méthode des trapèzes,La dichotomie,Le tri fusion}'),
('Espaces vectoriels', 5, 'Quelle est la dimension de l’espace des triplets de réels ?', '{3,1,2,Elle est infinie}'),
('Espaces vectoriels', 5, 'Qu’est-ce qu’une base ?', '{Une famille libre et génératrice,Une famille liée,Un vecteur nul,Un sous-espace vide}'),
('HTML et CSS', 2, 'Quelle balise porte le titre principal d’une page ?', '{h1,title1,header,strong}'),
('HTML et CSS', 2, 'À quoi sert l’attribut alt d’une image ?', '{À la décrire pour qui ne la voit pas,À la redimensionner,À la mettre en gras,À la télécharger}'),
('HTML et CSS', 3, 'Quelle règle CSS place des éléments en ligne qui passent à la ligne si besoin ?', '{flex-wrap: wrap,position: fixed,display: none,float: none}'),
('HTML et CSS', 3, 'Quel contraste minimal le niveau AA demande-t-il pour un texte courant ?', '{"4,5 pour 1","2 pour 1","10 pour 1",Aucun}'),
('HTML et CSS', NULL, 'Que signifie CSS ?', '{Feuilles de style en cascade,Code source sécurisé,Contenu serveur simple,Compilation sans serveur}'),
('HTML et CSS', NULL, 'Quelle balise crée un lien ?', '{a,link,href,url}'),
('HTML et CSS', NULL, 'Quel élément associe un texte à un champ de formulaire ?', '{label,span,caption,legend}'),
('Bases de données', 2, 'Quelle commande SQL lit des données ?', '{SELECT,INSERT,UPDATE,CREATE}'),
('Bases de données', 2, 'Que garantit une clé primaire ?', '{Chaque ligne est unique,Les données sont chiffrées,La table est triée,Les accès sont rapides}'),
('Bases de données', 3, 'Que signifie le A de ACID ?', '{Atomicité,Accessibilité,Archivage,Authentification}'),
('Bases de données', 3, 'Quelle contrainte relie deux tables ?', '{La clé étrangère,La valeur par défaut,Le type texte,Le tri}'),
('Bases de données', NULL, 'Quel mot-clé filtre les lignes d’une requête ?', '{WHERE,ORDER,FROM,JOIN}'),
('Bases de données', NULL, 'Que représente une ligne d’une table ?', '{Un enregistrement,Un type,Une contrainte,Une requête}'),
('Bases de données', NULL, 'Quelle jointure garde les lignes sans correspondance à gauche ?', '{LEFT JOIN,INNER JOIN,CROSS JOIN,SELF JOIN}'),
('Histoire des mathématiques', 5, 'Dans quel ouvrage Euclide rassemble-t-il la géométrie de son temps ?', '{Les Éléments,Le Discours de la méthode,L’Almageste,Les Principia}'),
('Histoire des mathématiques', 5, 'De quel savant vient le mot « algorithme » ?', '{Al-Khwarizmi,Pythagore,Fibonacci,Descartes}');
INSERT INTO question (cours_id, enonce, points) SELECT pg_temp.le_cours(cours), enonce, points FROM redaction ORDER BY rang;
INSERT INTO proposition (question_id, numero, texte, correcte)
SELECT q.id, (r.n - 1 + v.rang) % cardinality(v.reponses) + 1, v.reponses[r.n], r.n = 1
FROM redaction v JOIN question q ON q.enonce = v.enonce AND q.cours_id = pg_temp.le_cours(v.cours)
CROSS JOIN LATERAL generate_series(1, cardinality(v.reponses)) AS r (n);

INSERT INTO inscription_cursus (etudiant_id, cursus_id, inscrit_le) VALUES
  (pg_temp.qui('awa'), pg_temp.le_cursus('Analyse de données'), now() - interval '30 days'),
  (pg_temp.qui('boris'), pg_temp.le_cursus('Analyse de données'), now() - interval '34 days'),
  (pg_temp.qui('boris'), pg_temp.le_cursus('Développement web'), now() - interval '5 days');
INSERT INTO parcours_cours (etudiant_id, cours_id, ajoute_le)
SELECT pg_temp.qui(v.etudiant), pg_temp.le_cours(v.cours), now() - interval '25 days' FROM (VALUES
  ('awa', 'Histoire des mathématiques'), ('awa', 'Python'), ('didier', 'Statistiques 1'), ('didier', 'Statistiques 2'),
  ('sena', 'Statistiques 1'), ('sena', 'HTML et CSS')) AS v (etudiant, cours);

-- Une tentative rendue : les questions citées sont justes, les autres fausses
CREATE FUNCTION pg_temp.passer(etudiant text, cours text, quand timestamptz, justes int[]) RETURNS void LANGUAGE plpgsql AS $$
DECLARE t bigint;
BEGIN
  INSERT INTO tentative (etudiant_id, commencee_le, rendue_le) VALUES (pg_temp.qui(etudiant), quand, quand + interval '12 minutes') RETURNING id INTO t;
  INSERT INTO reponse (tentative_id, question_id, numero_choisi)
  SELECT t, q.id, (SELECT min(p.numero) FROM proposition p WHERE p.question_id = q.id AND p.correcte = (q.rang = ANY (justes)))
  FROM (SELECT id, row_number() OVER (ORDER BY id) AS rang FROM question WHERE cours_id = pg_temp.le_cours(cours) AND points IS NOT NULL) q;
END $$;
SELECT pg_temp.passer('awa', 'Statistiques 1', now() - interval '22 days', '{1,3,4}');
SELECT pg_temp.passer('awa', 'Python', now() - interval '12 days', '{1,2}');
SELECT pg_temp.passer('awa', 'Python', now() - interval '9 days', '{3,4}');
SELECT pg_temp.passer('didier', 'Statistiques 1', now() - interval '3 days', '{1}');
SELECT pg_temp.passer('didier', 'Statistiques 1', now() - interval '2 days', '{1,2}');
SELECT pg_temp.passer('didier', 'Statistiques 1', now() - interval '4 hours', '{2}');
SELECT pg_temp.passer('boris', c, now() - n * interval '5 days', j) FROM (VALUES
  ('Statistiques 1', 6, '{1,2,3,4}'::int[]), ('Python', 5, '{1,3,4}'), ('Statistiques 2', 4, '{2,3,4}'), ('Visualisation', 3, '{1,2,3}'), ('Projet d’analyse', 2, '{1,2,3,4}')) AS v (c, n, j);

-- Koffi : mercredi 8 h à 10 h et jeudi 14 h à 15 h 30 par créneaux de 30 minutes, lundi 17 h à 19 h par créneaux d'une heure
INSERT INTO plage (enseignant_id, date_debut, date_fin, heure_debut, heure_fin, duree_minutes) VALUES
  (pg_temp.qui('koffi'), pg_temp.passe(3, 4), current_date + 84, '08:00', '10:00', 30),
  (pg_temp.qui('koffi'), pg_temp.passe(4, 4), current_date + 84, '14:00', '15:30', 30),
  (pg_temp.qui('koffi'), pg_temp.passe(1, 1), current_date + 84, '17:00', '19:00', 60),
  -- Rachelle : mardi et vendredi, à partir de la semaine prochaine
  (pg_temp.qui('rachelle'), pg_temp.passe(2, 0) + 14, current_date + 84, '09:00', '11:00', 30),
  (pg_temp.qui('rachelle'), pg_temp.passe(5, 0) + 14, current_date + 84, '16:00', '18:00', 30);

INSERT INTO reservation (plage_id, debut, etudiant_id, cours_id, reservee_le, annulee_le)
SELECT p.id, d.debut, pg_temp.qui(v.etudiant), pg_temp.le_cours('Statistiques 2'), d.debut - interval '3 days', d.debut - v.avant
FROM (VALUES
  ('didier', pg_temp.passe(3, 2) + time '08:00', NULL::interval), ('didier', pg_temp.passe(3, 1) + time '08:30', NULL),
  ('sena', pg_temp.passe(3, 3) + time '09:00', NULL), ('sena', pg_temp.passe(3, 2) + time '09:00', NULL), ('sena', pg_temp.passe(3, 1) + time '09:30', interval '40 minutes'),
  ('boris', pg_temp.passe(3, 1) + time '08:00', interval '1 hour'), ('boris', pg_temp.passe(3, 2) + time '08:30', NULL),
  ('awa', pg_temp.passe(3, 0) + time '08:00', NULL), ('awa', pg_temp.passe(3, 1) + time '09:00', interval '26 hours')) AS v (etudiant, debut_local, avant)
CROSS JOIN LATERAL (SELECT v.debut_local::timestamptz AS debut) AS d
JOIN plage p ON p.enseignant_id = pg_temp.qui('koffi') AND extract(isodow FROM p.date_debut) = 3;
INSERT INTO absence (reservation_id, marquee_le)
SELECT id, debut + interval '35 minutes' FROM reservation WHERE annulee_le IS NULL AND etudiant_id IN (pg_temp.qui('didier'), pg_temp.qui('sena'));

-- Une plage de Rachelle qui commence maintenant : une salle est ouverte dès le chargement. Trop tard le soir, elle passe au lendemain.
INSERT INTO plage (enseignant_id, date_debut, date_fin, heure_debut, heure_fin, duree_minutes)
SELECT pg_temp.qui('rachelle'), j.jour, j.jour, j.heure, LEAST(j.heure, time '20:30') + interval '3 hours', 30
FROM (SELECT CASE WHEN localtime < '23:00' THEN current_date ELSE current_date + 1 END AS jour,
  CASE WHEN localtime < '23:00' THEN date_bin('30 minutes', localtimestamp, current_date::timestamp)::time ELSE time '09:00' END AS heure) AS j;
INSERT INTO reservation (plage_id, debut, etudiant_id, cours_id, reservee_le)
SELECT p.id, (p.date_debut + p.heure_debut)::timestamptz + v.rang * interval '30 minutes', pg_temp.qui(v.etudiant), pg_temp.le_cours('Python'), now() - interval '2 days'
FROM (SELECT * FROM plage ORDER BY id DESC LIMIT 1) p CROSS JOIN (VALUES ('boris', 0), ('awa', 1)) AS v (etudiant, rang);
