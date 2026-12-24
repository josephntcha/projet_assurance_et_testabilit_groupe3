-- Jeu de charge du plan qualité (5.1) : 200 étudiants, 20 enseignants, 100 cours et 2 000 réservations.
-- À lancer sur une base vide. Le mot de passe de tous les comptes est « demo-ifri-2027 ».
BEGIN;
SET LOCAL TIME ZONE 'Africa/Porto-Novo';
TRUNCATE utilisateur, domaine RESTART IDENTITY CASCADE;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO utilisateur (email, mot_de_passe, prenom, nom, role, email_confirme_le)
SELECT v.email, h.hache, v.prenom, v.nom, v.role, now()
FROM (SELECT crypt('demo-ifri-2027', gen_salt('bf', 10)) AS hache) h,
  (SELECT 'admin@charge.bj' AS email, 'Admin' AS prenom, 'Charge' AS nom, 'ADMINISTRATEUR' AS role
   UNION ALL SELECT 'enseignant' || n || '@charge.bj', 'Enseignant', 'N' || n, 'ENSEIGNANT' FROM generate_series(1, 20) n
   UNION ALL SELECT 'etudiant' || n || '@charge.bj', 'Étudiant', 'N' || n, 'ETUDIANT' FROM generate_series(1, 200) n) v;
CREATE TEMP TABLE prof ON COMMIT DROP AS SELECT id, row_number() OVER (ORDER BY id) - 1 AS n FROM utilisateur WHERE role = 'ENSEIGNANT';
CREATE TEMP TABLE eleve ON COMMIT DROP AS SELECT id, row_number() OVER (ORDER BY id) - 1 AS n FROM utilisateur WHERE role = 'ETUDIANT';
INSERT INTO demande_enseignant (enseignant_id, decision, decidee_le, administrateur_id)
SELECT id, 'ACCEPTEE', now(), (SELECT id FROM utilisateur WHERE role = 'ADMINISTRATEUR') FROM prof;

INSERT INTO domaine (nom) SELECT 'Domaine ' || n FROM generate_series(1, 5) n;
INSERT INTO sous_filiere (domaine_id, nom) SELECT d.id, 'Filière ' || n FROM domaine d, generate_series(1, 2) n;
INSERT INTO cursus (sous_filiere_id, titre, description) SELECT s.id, 'Cursus ' || s.id || '.' || n, 'Un cursus de cinq cours.' FROM sous_filiere s, generate_series(1, 2) n;
INSERT INTO cours (enseignant_id, titre, description, publie_le)
SELECT p.id, 'Cours ' || lpad((p.n * 5 + k)::text, 3, '0'), repeat('Une description de cours assez longue. ', 5), now() FROM prof p, generate_series(1, 5) k ORDER BY p.n, k;
CREATE TEMP TABLE c ON COMMIT DROP AS SELECT id, enseignant_id, row_number() OVER (ORDER BY id) - 1 AS n FROM cours;
INSERT INTO cursus_cours (cursus_id, cours_id, position)
SELECT u.id, c.id, k FROM (SELECT id, row_number() OVER (ORDER BY id) - 1 AS n FROM cursus) u, generate_series(1, 5) k, c WHERE c.n = (u.n * 5 + k - 1) % 100;
INSERT INTO ressource (cours_id, titre, url) SELECT c.id, 'Ressource ' || k, 'https://exemple.bj/' || k FROM c, generate_series(1, 3) k;

INSERT INTO question (cours_id, enonce, points) SELECT c.id, 'Question ' || k, CASE WHEN k <= 5 THEN 2 END FROM c, generate_series(1, 8) k ORDER BY c.id, k;
INSERT INTO proposition (question_id, numero, texte, correcte) SELECT q.id, k, 'Réponse ' || k, k = 1 FROM question q, generate_series(1, 4) k;

INSERT INTO inscription_cursus (etudiant_id, cursus_id) SELECT e.id, u.id FROM eleve e, cursus u WHERE u.id % 20 IN (e.n % 20, (e.n + 7) % 20);
-- Chaque étudiant suit 30 cours, dont ceux de ses séances
INSERT INTO parcours_cours (etudiant_id, cours_id)
SELECT e.id, c.id FROM eleve e, c WHERE (c.n + e.n) % 5 = 0 OR (c.n * 7 + e.n) % 10 = 1;

-- Du lundi au vendredi, de 8 h à 12 h : 8 créneaux par jour, depuis 4 semaines et pour 12 semaines
INSERT INTO plage (enseignant_id, date_debut, date_fin, heure_debut, heure_fin, duree_minutes)
SELECT p.id, date_trunc('week', current_date)::date - 28 + j, current_date + 84, '08:00', '12:00', 30 FROM prof p, generate_series(0, 4) j ORDER BY p.n, j;
-- 100 réservations par enseignant : 50 passées, 50 à venir
INSERT INTO reservation (plage_id, debut, etudiant_id, cours_id, reservee_le)
SELECT g.id, d.debut, e.id, c.id, d.debut - interval '10 days'
FROM prof p CROSS JOIN generate_series(0, 99) i
JOIN eleve e ON e.n = (p.n * 100 + i) % 200
JOIN c ON c.enseignant_id = p.id AND c.n % 5 = i % 5
JOIN LATERAL (SELECT id, date_debut FROM plage WHERE enseignant_id = p.id ORDER BY date_debut OFFSET (i / 8) % 5 LIMIT 1) g ON true
CROSS JOIN LATERAL (SELECT (g.date_debut + CASE WHEN i < 50 THEN 0 ELSE 35 END + 7 * (i / 40) + time '08:00' + (i % 8) * interval '30 minutes')::timestamptz AS debut) d;
INSERT INTO parcours_cours (etudiant_id, cours_id) SELECT DISTINCT etudiant_id, cours_id FROM reservation ON CONFLICT DO NOTHING;
COMMIT;
ANALYZE;
SELECT (SELECT count(*) FROM utilisateur WHERE role = 'ETUDIANT') AS etudiants, (SELECT count(*) FROM utilisateur WHERE role = 'ENSEIGNANT') AS enseignants,
  (SELECT count(*) FROM cours) AS cours, (SELECT count(*) FROM reservation) AS reservations;
