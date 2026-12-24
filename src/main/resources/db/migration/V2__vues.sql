-- Vues de la fiche technique, chapitre 4.6 : ce qui se calcule n'est jamais stocké.

CREATE VIEW inscription_cours AS
SELECT i.etudiant_id, cc.cours_id FROM inscription_cursus i JOIN cursus_cours cc USING (cursus_id)
UNION SELECT etudiant_id, cours_id FROM parcours_cours;

CREATE VIEW note_tentative AS
SELECT t.id AS tentative_id, t.etudiant_id, q.cours_id, t.commencee_le, t.rendue_le,
  COALESCE(sum(q.points) FILTER (WHERE p.correcte), 0) AS points_obtenus, sum(q.points) AS points_total
FROM tentative t JOIN reponse r ON r.tentative_id = t.id JOIN question q ON q.id = r.question_id
LEFT JOIN proposition p ON p.question_id = r.question_id AND p.numero = r.numero_choisi
GROUP BY t.id, q.cours_id;

CREATE VIEW cours_valide AS
SELECT etudiant_id, cours_id, max(100.0 * points_obtenus / points_total) AS meilleure_note
FROM note_tentative GROUP BY etudiant_id, cours_id HAVING bool_or(2 * points_obtenus >= points_total);

CREATE VIEW penalite AS
SELECT etudiant_id, annulee_le AS survenue_le, 12 AS points FROM reservation WHERE annulee_le > debut - interval '2 hours'
UNION ALL SELECT r.etudiant_id, a.marquee_le, 18 FROM absence a JOIN reservation r ON r.id = a.reservation_id WHERE a.annulee_le IS NULL;

CREATE VIEW journal AS
SELECT reservee_le AS le, etudiant_id AS auteur_id, 'RESERVATION' AS action, id AS objet_id FROM reservation
UNION ALL SELECT annulee_le, etudiant_id, 'ANNULATION', id FROM reservation WHERE annulee_le IS NOT NULL
UNION ALL SELECT a.marquee_le, p.enseignant_id, 'ABSENCE', r.id FROM absence a JOIN reservation r ON r.id = a.reservation_id JOIN plage p ON p.id = r.plage_id
UNION ALL SELECT a.annulee_le, p.enseignant_id, 'ABSENCE_ANNULEE', r.id FROM absence a JOIN reservation r ON r.id = a.reservation_id JOIN plage p ON p.id = r.plage_id WHERE a.annulee_le IS NOT NULL
UNION ALL SELECT c.annule_le, p.enseignant_id, 'CRENEAU_ANNULE', c.plage_id FROM creneau_annule c JOIN plage p ON p.id = c.plage_id
UNION ALL SELECT decidee_le, administrateur_id, 'DEMANDE_' || decision, id FROM demande_enseignant WHERE decision IS NOT NULL;
